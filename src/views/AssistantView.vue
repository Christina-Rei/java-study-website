<script setup>
import {ref, computed,watch,onMounted,onUnmounted,nextTick} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {ElMessage,ElMessageBox} from 'element-plus'
import {PanelLeft,SquarePen,Search,Ellipsis,Maximize2,X,Paperclip,Brain,ArrowUp,Square,LibraryBig,
 BookOpen,CodeXml,Route,ScanSearch,RefreshCw,Copy,Pencil,Trash2,ThumbsUp,ThumbsDown,Download,Globe,Wallet,Sparkles,ArrowUpRight} from 'lucide-vue-next'
import {chat as c,select,refresh,send,stop,upload} from '../api/tutor'
import {http} from '../api/request'
import {store} from '../store'
import {kb} from '../api/kbStore'
import TutorMarkdown from '../components/TutorMarkdown.vue'
import '../styles/assistant.css'

const props=defineProps({compact:Boolean})
const emit=defineEmits(['close'])
const router=useRouter(),route=useRoute()
const webStates={completed:'已联网检索',unused:'本轮未触发搜索',skipped:'本轮未联网',failed:'联网搜索失败',interrupted:'搜索未完成'}
const usageVisible=ref(false)
const input=ref(),picker=ref(),scroll=ref(),show=ref(innerWidth>1050),page=ref(0),editId=ref()
const draft=computed({get:()=>c.drafts[c.id||'new']||'',set:v=>c.drafts[c.id||'new']=v})
const files=computed(()=>c.uploads[c.id]||[])
const locked=computed(()=>c.busy||c.loading)
const title=computed(()=>c.list.find(t=>t.conversationId===c.id)?.title||'智学助手')
const cards=[
 ['知识讲解',BookOpen,'Java 异常处理的基本语法是什么？','受检异常和非受检异常怎么区分？','throw 和 throws 有什么区别？'],
 ['代码解释',CodeXml,'try 和 finally 都有 return，会返回哪个值？','多个 catch 如何匹配异常？','try-with-resources 如何关闭资源？'],
 ['错误分析',ScanSearch,'如何定位 NullPointerException？','unreported exception 是什么意思？','如何阅读 Java 异常堆栈？'],
 ['学习建议',Route,'根据我的学习记录，下一步学什么？','帮我制定异常处理复习计划','我目前有哪些薄弱知识点？']
]
const groups=computed(()=>{
 const now=new Date();now.setHours(0,0,0,0)
 const result=['置顶','今天','昨天','最近七天','更早'].map(name=>({name,items:[]}))
 for(const t of c.list){
   const days=(now-new Date(t.updatedAt))/86400000
   result[Number(t.pinned)?0:days<=0?1:days<=1?2:days<7?3:4].items.push(t)
 }
 return result.filter(g=>g.items.length)
})
onMounted(async()=>{
 if(props.compact){refresh();return}
 const {qid,leaf,hint}=route.query
 if(qid||leaf){
   await select(null,{leafId:leaf,questionId:qid,title:qid?'题目 '+qid:kb.leafById[leaf]?.title||leaf})
   c.hint=hint==='1'
   draft.value=qid?(c.hint?'这道题该从哪里入手？请只给提示。':'请结合我的选项讲解这道题。'):'请讲解这个知识点并给出 Java 示例。'
 }else refresh()
 bottom()
})
const fold=()=>{if(innerWidth<=1050)show.value=false}
onMounted(()=>window.addEventListener('resize',fold))
onUnmounted(()=>window.removeEventListener('resize',fold))
let timer
watch(()=>c.search,()=>{clearTimeout(timer);timer=setTimeout(refresh,280)})
watch(draft,async()=>{await nextTick();if(input.value){input.value.style.height='auto';input.value.style.height=Math.min(input.value.scrollHeight,180)+'px'}})
function bottom(){
 nextTick(()=>{if(scroll.value)scroll.value.scrollTop=scroll.value.scrollHeight})
}
watch(()=>[c.messages.length,c.messages.at(-1)?.content,c.messages.at(-1)?.thought],(v,w)=>{
 const el=scroll.value
 if(el&&(v[0]!==w[0]||el.scrollHeight-el.scrollTop-el.clientHeight<110))bottom()
})
function login(){
 if(store.token)return true
 emit('close');router.push({name:'login',query:{redirect:route.fullPath}});return false
}
async function choose(id){
 if(locked.value)return
 editId.value=null
 await select(id)
 if(innerWidth<=1050)show.value=false
 bottom();input.value?.focus()
}
function full(){emit('close');router.push({name:'assistant'})}
function ask(text=draft.value,parent=editId.value){
 if(!text.trim()||locked.value||!login())return
 editId.value=null;send(text.trim(),parent);bottom()
}
function suggest(text){draft.value=text;input.value?.focus()}
async function copy(text){await navigator.clipboard.writeText(text);ElMessage.success('已复制')}
async function action(t,key){
 const url='/ai/conversations/'+t.conversationId
 if(key==='remove'){
   if(!await ElMessageBox.confirm('对话和附件将一并删除，无法恢复。','删除对话').catch(()=>false))return
   await http.del(url)
   if(c.id===t.conversationId)await choose(null)
 }else if(key==='rename'){
   const r=await ElMessageBox.prompt('输入新标题','重命名',{inputValue:t.title,inputPattern:/^.{1,100}$/}).catch(()=>null)
   if(!r?.value.trim())return
   await http.patch(url,{title:r.value})
 }else await http.patch(url,{pinned:!Number(t.pinned)})
 refresh()
}
function exportText(){
 const text=c.messages.map(m=>'## '+(m.role==='user'?'我':'智学助手')+'\n\n'+m.content+'\n\n'+(m.refs||[]).map((r,i)=>'['+(i+1)+'] '+r.title+' '+(r.url||r.leafId||'')).join('\n')+'\n'+(m.metadata?.sources||[]).map(r=>(r.cited?'网页引用':'搜索结果')+' '+r.title+' '+r.url).join('\n')).join('\n\n')
 const a=document.createElement('a')
 a.href=URL.createObjectURL(new Blob([text],{type:'text/markdown'}));a.download=title.value+'.md'
 a.click();setTimeout(()=>URL.revokeObjectURL(a.href),500)
}
async function remove(m){
 if(!await ElMessageBox.confirm('只删除这条消息及其附件？','删除消息').catch(()=>false))return
 await http.del('/ai/messages/'+m.id);c.messages.splice(c.messages.indexOf(m),1)
}
async function rate(m,n){
 n=m.metadata?.feedback===n?0:n
 await http.post('/ai/messages/'+m.id+'/feedback?value='+n);m.metadata={...m.metadata,feedback:n}
}
function retry(m,i){
 const q=c.messages.find(x=>x.id===m.metadata?.parentId)||c.messages[i-1]
 if(q?.role!=='user')return ElMessage.info('找不到原问题')
 c.context=q.metadata?.context;c.hint=!!q.metadata?.hint;c.web=!!(c.online&&c.usage?.webEnabled&&q.metadata?.webSearch);ask(q.content,q.id)
}
async function drop(files){if(login())await upload([...files])}
async function detach(f){await http.del('/ai/attachments/'+f.id+'?cid='+c.id);files.value.splice(files.value.indexOf(f),1)}
</script>
<template>
<div class="tutor" :class="{compact}" @dragover.prevent @drop.prevent="drop($event.dataTransfer.files)">
 <div class="shade" v-if="show&&!compact" @click="show=false"></div>
 <aside v-if="show&&!compact">
   <router-link class="mobile-home" to="/">返回学习首页</router-link>
   <button class="new" :disabled="locked" @click="choose(null)"><SquarePen/>新建对话</button>
   <label class="find"><Search/><input v-model="c.search" placeholder="搜索对话"/></label>
   <div class="threads">
    <div v-for="g in groups" :key="g.name"><small>{{g.name}}</small>
     <div class="thread" v-for="t in g.items" :key="t.conversationId" :class="{active:t.conversationId===c.id}">
      <button :disabled="locked" @click="choose(t.conversationId)" :title="t.title">{{t.title}}</button>
      <el-dropdown trigger="click" @command="action(t,$event)" :disabled="locked">
       <button title="管理对话"><Ellipsis/></button>
       <template #dropdown><el-dropdown-menu>
         <el-dropdown-item command="pin">{{Number(t.pinned)?'取消置顶':'置顶'}}</el-dropdown-item>
         <el-dropdown-item command="rename">重命名</el-dropdown-item>
         <el-dropdown-item command="remove" divided>删除对话</el-dropdown-item>
       </el-dropdown-menu></template>
      </el-dropdown>
     </div>
    </div>
    <p v-if="!groups.length">{{!store.token?'登录后可查看历史对话':c.search?'未找到匹配对话':'暂无历史对话'}}</p>
   </div>
 </aside>
 <section class="work">
  <header class="bar">
   <button v-if="!compact" title="切换历史对话" @click="show=!show"><PanelLeft/></button>
   <b>{{title}}</b>
   <span v-if="c.online!==null" class="mode">{{c.online?'DeepSeek':'本地检索'}}</span>
   <i></i>
   <button v-if="c.usage" title="今日用量" class="meter" @click="usageVisible=true;refresh()"><Wallet/><span>{{c.usage.calls}} / {{c.usage.dailyLimit}}</span></button>
   <el-dialog v-model="usageVisible" title="今日 API 用量" width="min(420px,94vw)" append-to-body>
    <div v-if="c.usage" class="usage-card">
      <strong>已调用 {{c.usage.calls}} / {{c.usage.dailyLimit}} 次</strong>
      <el-progress :percentage="Math.min(100,Math.round(100*c.usage.calls/(c.usage.dailyLimit||1)))" :show-text="false"/>
      <p>每分钟最多 {{c.usage.perMinute}} 次，北京时间零点重置每日额度。</p>
      <dl><dt>输入 / 输出 tokens</dt><dd>{{c.usage.inputTokens}} / {{c.usage.outputTokens}}</dd>
       <dt>已确认搜索</dt><dd>{{c.usage.searches}} 次</dd>
       <dt>预计占用预算</dt><dd>¥ {{Number(c.usage.cost).toFixed(6)}}</dd></dl>
      <small>按站点配置的单价估算，含 {{c.usage.pending}} 笔未收到用量的预留。实际扣款以 DeepSeek 账单为准。仅检索站内资料不消耗 API 额度。</small>
    </div>
   </el-dialog>
   <button v-if="c.messages.length" title="导出 Markdown" @click="exportText"><Download/></button>
   <button v-if="compact||!show" title="新建对话" :disabled="locked" @click="choose(null)"><SquarePen/></button>
   <button v-if="compact" title="进入完整对话" @click="full"><Maximize2/></button>
   <button v-if="compact" title="关闭" @click="emit('close')"><X/></button>
  </header>
  <div class="feed" ref="scroll">
   <section class="greeting" v-if="!c.messages.length">
    <div class="mark"><Sparkles/></div>
    <h1>有什么能帮你解答的吗？</h1>
    <p>我是智学助手，陪你学懂 Java 异常处理。</p>
    <div class="ideas">
      <button v-for="card in cards" :key="card[0]" @click="suggest(card[2+page])">
        <span><component :is="card[1]"/>{{card[0]}}<ArrowUpRight/></span>{{card[2+page]}}
      </button>
    </div>
    <button class="swap" @click="page=(page+1)%3"><RefreshCw/>换一换</button>
   </section>
   <article v-for="(m,i) in c.messages" :key="m.id||'typing'" :class="m.role">
    <template v-if="m.role==='user'">
     <div class="bubble"><div v-for="file in m.metadata?.files" :key="file">📎 {{file}}</div>{{m.content}}</div>
    </template>
    <template v-else>
     <div class="identity"><Sparkles/>智学助手 <small>{{m.metadata?.mode}}　{{m.metadata?.intent}}</small></div>
     <details v-if="m.thought"><summary>{{m.id?'已完成思考':'思考中'}} {{m.metadata?.thinkingMs?Math.ceil(m.metadata.thinkingMs/1000)+' 秒':''}}</summary><div class="reason">{{m.thought}}</div></details>
     <span v-if="!m.content&&!m.metadata" class="pending">{{m.searching?'正在检索网络资料…':m.refs?'正在组织回答…':'正在检索异常处理知识库…'}}</span>
     <TutorMarkdown :content="m.content"/>
     <small v-if="m.metadata?.notice" class="usage-note">{{m.metadata.notice}}，已切换至站内资料。</small>
     <details v-if="m.metadata?.sources?.length" class="webrefs">
      <summary>联网资料 · {{m.metadata.sources.length}} 条</summary>
      <a v-for="s in m.metadata.sources.filter(x=>/^https:\/\//i.test(x.url))" :key="s.url" :href="s.url" target="_blank" rel="noopener noreferrer">
       <span>{{s.title}} ↗</span>
       <small>{{s.cited?'回答引用':'搜索结果'}}　{{s.official?'Java 官方 · ':''}}{{s.host}}</small>
      </a>
     </details>
     <small v-else-if="m.metadata?.webState" class="webstatus"><Globe/>{{webStates[m.metadata.webState]}}</small>
     <small v-if="m.metadata?.status==='failed'">模型调用失败，已保留可用内容。可重试。</small>
     <small v-if="m.metadata?.status==='stopped'">已停止生成</small>
     <details v-if="m.refs?.length"><summary>参考资料 · {{m.refs.length}} 条</summary>
      <div class="ref" v-for="(r,j) in m.refs" :key="r.chunkId">
       [{{j+1}}] {{r.title}} <a v-if="/^https?:\/\//i.test(r.url)" :href="r.url" target="_blank" rel="noopener noreferrer">原文 ↗</a>
       <p>{{r.excerpt}}</p>
      </div>
     </details>
     <div class="links" v-if="m.id">
      <router-link v-if="m.refs?.[0]?.leafId" :to="{name:'knowledge',query:{leaf:m.refs[0].leafId}}" @click="emit('close')">查看知识点 ↗</router-link>
      <router-link v-for="q in m.metadata?.exercises" :key="q.qid" :title="q.stem" :to="{name:'question',params:{qid:q.qid}}" @click="emit('close')">相关练习 {{q.qid.slice(-2)}} ↗</router-link>
      <button v-if="['length','stopped'].includes(m.metadata?.status)" @click="ask('请继续上一次讲解')">继续生成</button>
     </div>
    </template>
    <div v-if="m.id" class="tools">
     <button title="复制" @click="copy(m.content)"><Copy/></button>
     <button v-if="m.role==='user'" title="编辑为新版本" :disabled="locked" @click="editId=m.id;suggest(m.content);c.context=m.metadata?.context;c.hint=!!m.metadata?.hint"><Pencil/></button>
     <template v-else>
      <button title="重新生成" :disabled="locked" @click="retry(m,i)"><RefreshCw/></button>
      <button title="有帮助" @click="rate(m,1)" :class="{on:m.metadata?.feedback===1}"><ThumbsUp/></button>
      <button title="没帮助" @click="rate(m,-1)" :class="{on:m.metadata?.feedback===-1}"><ThumbsDown/></button>
     </template>
     <button title="删除消息" :disabled="locked" @click="remove(m)"><Trash2/></button>
    </div>
   </article>
  </div>
  <footer>
   <div class="compose">
    <div class="chips">
     <button v-if="editId" @click="editId=null">保留原文并重发 <X/></button>
     <button v-if="c.context" @click="c.context=null;c.hint=false">{{c.context.title||c.context.questionId||c.context.leafId}}<X/></button>
     <button v-if="c.context?.questionId" :class="{on:c.hint}" @click="c.hint=!c.hint">只给提示</button>
     <button v-for="f in files" :key="f.id" :disabled="locked" @click="detach(f)">{{f.name}}<X/></button>
    </div>
    <textarea aria-label="输入问题" rows="2" maxlength="12000" ref="input" v-model="draft" placeholder="输入问题、粘贴 Java 代码或拖入异常日志…" @keydown.enter.exact="!$event.isComposing&&($event.preventDefault(),ask())"></textarea>
    <div class="sendbar">
     <input type="file" hidden ref="picker" multiple accept=".java,.log,.txt,.md,.pdf,.docx" @change="drop($event.target.files);$event.target.value=''"/>
     <button title="上传 Java、日志、文本、Markdown、PDF 或 Word（每个最多 10 MB）" :disabled="locked" @click="picker.click()"><Paperclip/></button>
     <button :class="{on:c.thinking}" :disabled="c.online===false||locked" @click="c.thinking=!c.thinking"><Brain/>深度思考</button>
     <button :class="{on:c.web}" title="允许 DeepSeek 按需联网，优先检索 Java 官方资料" :aria-pressed="c.web" :disabled="!c.online||!c.usage?.webEnabled||locked" @click="c.web=!c.web"><Globe/>联网搜索</button>
     <span title="回答依据当前课程资料"><LibraryBig/>知识库增强</span><i></i>
     <button v-if="c.busy" class="submit" title="停止生成" @click="stop"><Square fill="currentColor"/></button>
     <button v-else class="submit" title="发送" :disabled="!draft.trim()||locked" @click="ask()"><ArrowUp/></button>
    </div>
   </div>
   <small>{{files.length?'相关文件内容可能发送至 DeepSeek，请勿上传敏感信息。':c.web?'模型按需联网，优先查询 Java 官方资料。请勿输入敏感信息。':c.online===false?'当前使用站内资料检索，配置 DeepSeek 后可生成回答。':'AI 回答仅供学习参考，请结合课程资料核对。'}}</small>
  </footer>
 </section>
</div>
</template>