import { getAuth, http } from './request'
import { reactive,watch } from 'vue'
import { store } from '../store'
import { ElMessage } from 'element-plus'

const initial=()=>({id:null,list:[],messages:[],drafts:{},uploads:{},context:null,hint:false,
  busy:false,thinking:false,web:false,usage:null,online:null,request:null,loading:false,search:''})
export const chat=reactive(initial())
const base='/ai/conversations'
let version=0,controller
watch(()=>store.token,()=>{controller?.abort();version++;Object.assign(chat,initial())},{flush:'sync'})
export async function refresh(){
  if(!store.token) return
  const seq=version, term=chat.search
  const [list,mode]=await Promise.all([http.get(base+'?search='+encodeURIComponent(term)),http.get('/ai/status')])
  if(seq===version && term===chat.search){chat.list=list;chat.online=mode.online;chat.usage=mode;if(!mode.online||!mode.webEnabled)chat.web=false}
}
export async function select(id=null,context=null){
  if(chat.busy||chat.loading) return
  const seq=++version
  chat.loading=true
  try{
    const rows=id?await http.get(base+'/'+id+'/messages'):[]
    if(version!==seq)return
    chat.id=id;chat.messages=rows
    const meta=rows.filter(m=>m.role==='user').at(-1)?.metadata
    chat.context=meta?.context??context;chat.hint=!!meta?.hint;chat.web=!!meta?.webSearch
    if(!id){chat.drafts.new='';chat.uploads.new=[]}
    await refresh()
  }finally{if(seq===version)chat.loading=false}
}
async function ensure(){
  if(chat.id)return
  const seq=version
  const c=await http.post(base,{context:chat.context})
  if(seq!==version)throw Error('登录状态已改变')
  chat.id=c.conversationId
  chat.drafts[chat.id]=chat.drafts.new||''
  chat.drafts.new=''
  await refresh()
}
const headers=()=>({Authorization:'Bearer '+getAuth().token})
export async function upload(files){
  if(chat.busy||chat.loading||!files.length)return
  chat.loading=true
  const seq=version
  try{
    await ensure()
    const group=chat.uploads[chat.id]??=[]
    for(const file of files){
      if(group.length>=5||file.size>10485760)throw Error('每次最多 5 个文件，单个不超过 10 MB')
      const data=new FormData();data.append('file',file)
      const res=await fetch('/api/ai/attachments?cid='+chat.id,{method:'POST',headers:headers(),body:data})
      const r=await res.json()
      if(seq!==version)return
      if(r.code!==0)throw Error(r.message)
      group.push(r.data)
      chat.uploads[chat.id]=[...group]
    }
  }catch(e){ElMessage.error(e.message)}finally{chat.loading=false}
}
export async function stop(){
  if(!chat.request)return
  try{await http.post('/ai/chat/'+chat.request+'/stop')}finally{controller?.abort()}
}
export async function send(message,parentId){
  if(chat.loading||chat.busy||!message.trim())return
  chat.busy=true
  const seq=version
  const requestId=Date.now()+'-'+Math.random().toString(36).slice(2)
  let row,done=false
  try{
    await ensure()
    controller=new AbortController()
    chat.request=requestId
    const res=await fetch('/api/ai/chat/stream',{method:'POST',headers:{...headers(),'Content-Type':'application/json'},
      body:JSON.stringify({conversationId:chat.id,requestId,message,context:chat.context,thinking:chat.thinking,
        webSearch:chat.web,hint:chat.hint,parentId,files:(chat.uploads[chat.id]||[]).map(f=>f.id)}),signal:controller.signal})
    if(!res.headers.get('content-type')?.includes('text/event-stream'))throw Error((await res.json()).message||'请求失败')
    const reader=res.body.getReader(), decoder=new TextDecoder()
    let pending=''
    while(true){
      const chunk=await reader.read()
      if(seq!==version)return
      if(chunk.done)break
      pending+=decoder.decode(chunk.value,{stream:true})
      const lines=pending.split('\n')
      pending=lines.pop()
      for(const line of lines){
        if(!line.startsWith('data:'))continue
        const {type,data}=JSON.parse(line.slice(5))
        if(type==='fail')throw Error(data)
        if(type==='question'){
          chat.drafts[chat.id]='';chat.uploads[chat.id]=[]
          chat.messages.push(data,{role:'assistant',content:'',thought:''})
          row=chat.messages.at(-1)
        }
        if(type==='search')row.searching=true
        if(type==='refs')row.refs=data
        if(type==='thought')row.thought+=data
        if(type==='delta')row.content+=data
        if(type==='finish'){Object.assign(row,data);done=true}
      }
    }
    if(!done)throw Error('连接已中断')
  }catch(e){
    if(seq!==version)return
    if(e.name!=='AbortError')ElMessage.error(e.message)
    if(row)row.metadata={status:e.name==='AbortError'?'stopped':'failed'}
  }finally{
    if(seq===version){
      chat.busy=false;chat.request=null;controller=null
      if(!done && row){
        const cid=chat.id
        setTimeout(async()=>{
          if(cid===chat.id&&!chat.busy&&seq===version)await select(cid)
        },500)
      }
      await refresh()
    }
  }
}