import requests,json,random
import os
url=os.getenv('QA_URL','http://127.0.0.1:18191/api')
def call(method,path,token=None,**kw):
 r=requests.request(method,url+path,headers={'Authorization':'Bearer '+(token or auth['token'])},timeout=20,**kw)
 if 'event-stream' in r.headers.get('content-type',''):
  events=[json.loads(line[5:]) for line in r.content.decode().splitlines() if line.startswith('data:')]
  assert events[-1]['type']=='finish',str(events[-1])[:260]
  return events[-1]['data']
 j=r.json()
 if j['code']!=0:raise ValueError(str(j)[:190])
 return j.get('data')
def register():
 return call('POST','/auth/register','new',json={'username':'qa'+str(random.randrange(10**8)),'password':'QaTest8191','nickname':'测试同学'})
auth=register()
def new():
 return call('POST','/ai/conversations',json={})['conversationId']
def ask(text,cid=None,**kw):
 return call('POST','/ai/chat/stream',json=dict(conversationId=cid or new(),requestId=str(random.random()),message=text,**kw))
from pathlib import Path
import io,docx,pymupdf
tests=[]
def check(name,expect,actual,passed):
 tests.append([name,str(expect),str(actual)[:150],'通过' if passed else '未通过'])
 print(tests[-1][-1],name,tests[-1][2][:65])
cases=Path(__file__).with_name('retrieval_test.jsonl')
for row in cases.read_text(encoding='utf8').splitlines():
 r=json.loads(row)
 a=ask(r['query'])
 ids=[d['chunkId'] for d in a['refs'][:3]]
 check(r['case_id']+' '+r['query'],r['expected_chunk_ids'] or '拒答',ids or a['content'],set(r['expected_chunk_ids'])<=set(ids) if not r.get('expect_refusal') else not ids)
cid=new()
check('新对话','返回 ID',cid,cid>0)
text='NullPointerException at com.example.Test.main(Test.java:18)'
a=ask(text,cid)
mid=a['id']
check('异常定位','文件名和行号',a['content'],'Test.java:18' in a['content'])
check('异常意图','错误分析',a['metadata']['intent'],a['metadata']['intent']=='错误分析')
path='/ai/conversations/'+str(cid)
def rows():return call('GET',path+'/messages')
check('消息持久化','一问一答',len(rows()),len(rows())==2)
check('历史来源','引用一致',len(rows()[1]['refs']),rows()[1]['refs']==a['refs'])
call('PATCH',path,json={'title':'测试历史','pinned':True})
t=call('GET','/ai/conversations')[0]
check('重命名','测试历史',t['title'],t['title']=='测试历史')
check('置顶','首项',t['conversationId'],t['conversationId']==cid)
s=call('GET','/ai/conversations?search=Test.java')
check('搜索消息','找到该会话',len(s),any(x['conversationId']==cid for x in s))
for v in (1,-1,0):
 call('POST',f'/ai/messages/{mid}/feedback?value={v}')
 actual=rows()[-1]['metadata']['feedback']
 check('反馈 '+str(v),v,actual,v==actual)
a=ask('这道题为什么？',context={'questionId':'EX-Q-0002'})
check('未答题提示','不返回答案及解析',a['content'],a['metadata']['hint'] and '返回 2' not in a['content'] and all('excerpt' not in r for r in a['refs']))
call('POST','/questions/EX-Q-0002/submit',json={'answer':['A'],'elapsedMs':2500})
a=ask('这道题为什么？',context={'questionId':'EX-Q-0002'})
check('错因辅导','含作答及正确解析',a['content'],'A' in a['content'] and '返回 2' in a['content'])
a=ask('请根据学习记录推荐复习计划')
check('学习建议','实际答错一次',a['content'],'答错 1 次' in a['content'])
a=ask('这里是什么意思',context={'leafId':'EX-02-02-02'})
check('上下文','EX-02-02-02',a['refs'][0]['leafId'],a['refs'][0]['leafId']=='EX-02-02-02')
check('推荐题','EX-Q-0002',a['metadata']['exercises'],any(x['qid']=='EX-Q-0002' for x in a['metadata']['exercises']))
d=docx.Document();d.add_paragraph(text);b=io.BytesIO();d.save(b)
pdf=pymupdf.open();pdf.new_page().insert_text((40,40),text)
for ext in ('txt','java','md','log','pdf','docx'):
 c=new()
 data={'pdf':pdf.tobytes(),'docx':b.getvalue()}.get(ext,text.encode())
 f=call('POST',f'/ai/attachments?cid={c}',files={'file':('trace.'+ext,data)})
 a=ask('定位报错',c,files=[f['id']])
 check('解析 '+ext,'Test.java:18',a['content'],'Test.java:18' in a['content'])
other=register()['token']
for case,method,endpoint,opts in [
 ('隔离读取','GET',path+'/messages',{}),('隔离重命名','PATCH',path,{'json':{'title':'x'}}),
 ('隔离删除会话','DELETE',path,{}),('隔离删除消息','DELETE',f'/ai/messages/{mid}',{}),
 ('隔离反馈','POST',f'/ai/messages/{mid}/feedback?value=1',{}),
 ('隔离上传','POST',f'/ai/attachments?cid={cid}',{'files':{'file':('a.txt',b'a')}}),
 ('隔离附件删除','DELETE',f'/ai/attachments/{f["id"]}?cid={c}',{}),
 ('拒绝不支持文件','POST',f'/ai/attachments?cid={cid}',{'files':{'file':('a.bin',b'a')}}),
 ('拒绝空文件','POST',f'/ai/attachments?cid={cid}',{'files':{'file':('a.txt',b'')}}),
 ('拒绝空提问','POST','/ai/chat/stream',{'json':{'message':''}}),
 ('未登录','GET','/ai/conversations',{})]:
 token=other if case.startswith('隔离') else 'guest' if case=='未登录' else auth['token']
 r=requests.request(method,url+endpoint,headers={'Authorization':'Bearer '+token},timeout=15,**opts)
 code=r.json()['code']
 check(case,'拒绝访问或错误输入',code,code in (1001,1002,1004))
call('DELETE',f'/ai/messages/{mid}')
check('删除单条','保留问题',len(rows()),len(rows())==1)
call('DELETE',path)
check('删除对话','从列表移除','已查询',all(x['conversationId']!=cid for x in call('GET','/ai/conversations')))
for topic in ('finally','throw 和 throws','自定义异常','异常传播','异常链','空 catch','try-with-resources','受检异常','异常体系','Java 异常处理的基本语法是什么？'):
 a=ask(topic)
 check('检索 '+topic,'至少一项资料',a['refs'][0]['title'] if a['refs'] else '空',bool(a['refs']))
Path('results.json').write_text(json.dumps(tests,ensure_ascii=False,indent=2),encoding='utf8')
assert all(t[-1]=='通过' for t in tests)
