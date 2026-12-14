package com.zhixue.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhixue.common.*;
import com.zhixue.dto.ai.ChatRequest;
import com.zhixue.entity.AiMessage;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ChatStream {
    private final ChatStore store;
    private final DeepSeekClient model;
    private final ObjectMapper json;
    private final TutorService tutor;
    private final ConcurrentMap<String,DeepSeekClient.Job> jobs=new ConcurrentHashMap<>();
    private final ExecutorService pool=Executors.newFixedThreadPool(8);
    private final UsageService usage;
    @PreDestroy void close(){jobs.values().forEach(DeepSeekClient.Job::stop);pool.shutdownNow();}
    public Map<String,Object> status(long uid){return usage.status(uid,model.ready());}
    public void stop(long uid,String request){
        var job=jobs.get(uid+":"+request);
        if(job!=null) job.stop();
    }
    public SseEmitter start(long uid, ChatRequest req){
        if(req.getRequestId()==null || req.getRequestId().length()>80 || req.getConversationId()==null || req.getFiles()==null)
            throw new BizException(ErrorCode.PARAM_INVALID);
        long cid=req.getConversationId();
        store.own(uid,cid);

        var job=new DeepSeekClient.Job();
        job.web=req.isWebSearch();
        job.reserve=bytes->usage.reserve(uid,req.getRequestId(),job.web,bytes);
        String key=uid+":"+req.getRequestId();
        if(jobs.size()>=32 || jobs.putIfAbsent(key,job)!=null) throw new BizException(ErrorCode.TOO_MANY_REQUESTS);
        var sse=new SseEmitter(150000L);
        sse.onTimeout(job::stop);sse.onError(e->job.stop());sse.onCompletion(job::stop);
        pool.submit(()->{
            try{run(uid,req,sse,job);}
            catch(Exception e){
                try{emit(sse,"fail",e instanceof BizException?e.getMessage():"本次回答未完成，请重试");}catch(Exception ignored){}
            }finally{jobs.remove(key);sse.complete();}
        });
        return sse;
    }
    private void emit(SseEmitter sse,String type,Object data){
        try{sse.send(SseEmitter.event().data(Map.of("type",type,"data",data)));}
        catch(IOException e){throw new java.io.UncheckedIOException(e);}
    }
    private void run(long uid,ChatRequest req,SseEmitter sse,DeepSeekClient.Job job) throws Exception{
        long cid=req.getConversationId(), start=System.currentTimeMillis();
        List<Map<String,String>> history=new ArrayList<>();
        String last="";
        var old=store.all(uid,cid);
        if(req.getParentId()!=null && old.stream().noneMatch(m->m.getId().equals(req.getParentId()))) throw new BizException(ErrorCode.NOT_FOUND);
        for(var m:old){
            if(m.getId().equals(req.getParentId())) break;
            if(m.getMetadata()!=null && Set.of("failed","stopped").contains(m.getMetadata().getOrDefault("status","done"))) continue;
            String content=m.getContent().substring(0,Math.min(2000,m.getContent().length()));
            if("user".equals(m.getRole())) last=content;
            history.add(Map.of("role",m.getRole(),"content",content));
        }
        if(history.size()>20) history=history.subList(history.size()-20,history.size());
        Map<String,Object> meta=new LinkedHashMap<>();
        meta.put("context",req.getContext());meta.put("parentId",req.getParentId());meta.put("hint",req.isHint());meta.put("webSearch",req.isWebSearch());
        var question=store.saveQuestion(uid,cid,req.getMessage(),req.getFiles(),meta);
        emit(sse,"question",question);
        var lesson=tutor.plan(uid,req,last,store.excerpts(cid,req.getMessage()));
        long retrieval=System.currentTimeMillis()-start;
        emit(sse,"refs",lesson.refs());
        StringBuilder answer=new StringBuilder();
        String status="done",mode="知识库";
        long[] thought={0};
        String notice="";
        boolean refused=lesson.intent().equals("范围外") || (lesson.refs().isEmpty() && !lesson.intent().equals("学习建议")
            && !(job.web && model.ready()));
        if(refused){
            answer.append("当前知识库没有足够的相关资料。可以补充异常类名、错误堆栈或相关 Java 代码，我会结合异常处理专题继续分析。");
        }else if(!model.ready()) answer.append(lesson.local());
        else{
            mode=model.model;
            long t=System.currentTimeMillis();
            try{
                status=model.stream(job,lesson,history,req.getMessage(),req.isThinking(),(type,part)->{
                    if(job.stopped) throw new CancellationException();
                    if(type.equals("delta")) answer.append(part);
                    else if(type.equals("thought")) thought[0]=System.currentTimeMillis()-t;
                    emit(sse,type,part);
                });
                if(answer.isEmpty()) throw new IOException();
            }catch(BizException e){
                status="limited";mode="知识库";notice=e.getMessage();answer.append(lesson.local());
            }catch(Exception e){
                if(!job.stopped){
                    status="failed";
                    if(answer.isEmpty()){mode="知识库";answer.append(lesson.local());}
                }
            }finally{
                if(job.reserved) usage.settle(uid,req.getRequestId(),job.usage);
            }
        }
        if(answer.isEmpty() && !job.stopped) answer.append("本站暂无匹配资料，请补充相关异常类名或堆栈。");
        if(job.stopped) status="stopped";
        var result=new AiMessage();result.setConversationId(cid);result.setRole("assistant");result.setRefs(lesson.refs());
        String clean=Pattern.compile("\\[(\\d+)\\]").matcher(answer).replaceAll(m->{
            try{int i=Integer.parseInt(m.group(1));return i>=1 && i<=lesson.refs().size()?m.group():"";}catch(Exception e){return "";}
        });
        result.setContent(clean);
        var details=new LinkedHashMap<String,Object>(Map.of("parentId",question.getId(),"status",status,"mode",mode,"intent",lesson.intent(),
            "exercises",lesson.exercises(),"thinkingMs",thought[0],"hint",lesson.hint()));
        details.put("notice",notice);
        if(job.web){
            details.put("webState",job.reserved?job.results.state():"skipped");
            details.put("sources",job.results.list());
        }
        result.setMetadata(details);
        store.saveAnswer(result,lesson.intent(),json.writeValueAsString(lesson.refs().stream().map(r->Map.of("id",r.get("chunkId"),"score",r.get("score"))).toList()),retrieval,System.currentTimeMillis()-start);
        emit(sse,"finish",result);
    }
}