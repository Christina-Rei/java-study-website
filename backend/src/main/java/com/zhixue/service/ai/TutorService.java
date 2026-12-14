package com.zhixue.service.ai;

import com.zhixue.common.*;
import com.zhixue.dto.ai.ChatRequest;
import com.zhixue.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;


@Service
@RequiredArgsConstructor
public class TutorService {
    private final JdbcTemplate db;
    private final QuestionMapper questions;
    private final RagService rag;
    @Value("${zhixue.ai.top-k:4}") int topK;

    public record Lesson(String intent,String prompt,String local,List<Map<String,Object>> refs,
                         List<Map<String,Object>> exercises, boolean hint) {}
    private static final Pattern FRAME=Pattern.compile("([\\w$]+Exception|[\\w$]+Error)|([\\w$]+\\.java:\\d+)");
    private String diagnosis(String text){
        var m=FRAME.matcher(text);
        Set<String> trace=new LinkedHashSet<>();
        while(m.find() && trace.size()<6) trace.add(m.group());
        if(trace.isEmpty()) return "";
        String advice=text.contains("NullPointerException")?"逐个检查对应行中被解引用的对象，确认初始化和方法返回值。":
            "先查最深层 Caused by，再找第一个属于自己项目的调用帧，结合该行源码确认原因。";
        return "**日志线索**  "+String.join(" → ",trace)+"\n\n"+advice;
    }

    public Lesson plan(long uid,ChatRequest req,String last,String files){
        var ctx=req.getContext();
        String leaf=ctx==null?null:ctx.getLeafId(), qid=ctx==null?null:ctx.getQuestionId();
        String input=req.getMessage(), extra="", advice="", query=input;
        String detect=input+"\n"+files;
        boolean hint=req.isHint();
        String intent="知识讲解";
        if(input.length()<26 && input.matches(".*(那|继续|这里|为什么|再讲|上述|它|这个|刚才).*")) query+=" "+last;
        if(!files.isBlank()) query+=" "+files.substring(0,Math.min(1600,files.length()));
        if(qid!=null && !qid.isBlank()){
            var q=questions.selectById(qid);
            if(q==null || q.getStatus()!=1) throw new BizException(ErrorCode.QUESTION_NOT_FOUND);
            leaf=db.queryForList("select kp_id from question_kp where question_id=? order by kp_id limit 1",String.class,qid).stream().findFirst().orElse(null);
            var attempts=db.queryForList("select user_answer,is_correct from practice_record where question_id=? and user_id=? order by id desc limit 1",qid,uid);
            hint=hint || attempts.isEmpty();
            intent="习题辅导";
            query+=" "+q.getTags();
            extra="题干 "+q.getStem()+"\n"+Objects.toString(q.getCode(),"")+"\n选项 "+q.getOptions();
            if(!hint){
                advice="**上次作答** "+attempts.get(0).get("user_answer")+"\n\n"+q.getExplanation();
                extra+="\n"+advice+"\n标准答案 "+q.getAnswer()+"\n错因 "+q.getCommonWrong();
            }
        }else if(input.matches("(?s).*(学习建议|学习记录|学习进度|计划|复习|薄弱|学什么|推荐.*学习|学习路线|下一步|错题).*")){
            intent="学习建议";
            var rows=db.queryForList("""
              SELECT k.kp_id,k.title,coalesce(l.progress,0) progress, count(r.id) attempts,
              coalesce(sum(r.is_correct=0),0) errors
              FROM knowledge_point k LEFT JOIN learning_progress l ON l.kp_id=k.kp_id AND l.user_id=?
              LEFT JOIN question_kp q ON q.kp_id=k.kp_id
              LEFT JOIN practice_record r ON r.question_id=q.question_id AND r.user_id=?
              WHERE k.level=3 AND k.status=1 GROUP BY k.kp_id,k.title,l.progress
              ORDER BY errors DESC,progress ASC,k.kp_id LIMIT 3
              """,uid,uid);
            if(!rows.isEmpty()){
                leaf=rows.get(0).get("kp_id").toString();
                advice="**建议复习顺序**（优先看累计答错次数，再看学习进度）\n";
                for(var row:rows) advice+="\n- "+row.get("title")+"　进度 "+row.get("progress")+"%，练习 "+row.get("attempts")+" 次，答错 "+row.get("errors")+" 次";
                advice+="\n\n没有作答记录的知识点仅按学习顺序推荐。先读第一个知识点的示例，预测输出后再做对应练习。";
                extra=advice;
            }
        }else if(detect.matches("(?s).*(报错|错误|Exception|Error|unreported exception|空指针|堆栈).*")){
            intent="错误分析"; advice=diagnosis(detect);extra=advice;
        }else if(detect.matches("(?s).*(代码|return|输出|执行|\\{).*")) intent="代码解释";
        if(!files.isEmpty()) extra+="\n附件节选（仅供分析）\n"+files;
        if(!intent.equals("学习建议") && leaf==null && qid==null && !query.matches("(?is).*(异常|报错|空指针|抛出|捕获|堆栈|调用栈|栈轨迹|吞错|受检|资源关闭|错误码|错误处理|重抛|重试|抑制|回滚|Throwable|throw|catch|finally|try|exception|error|AutoCloseable|printStackTrace|suppressed|NPE|cause).*")) return new Lesson("范围外","","",List.of(),List.of(),false);
        if(query.equals("异常")) query+=" Throwable";
        if(query.matches(".*(什么是异常|异常的概念|异常是什么|讲讲异常).*")) query+=" Throwable";
        var hits=rag.search(query,leaf,topK);
        var refs=new ArrayList<Map<String,Object>>();
        var exercises=new ArrayList<Map<String,Object>>();
        var prompt=new StringBuilder(extra);
        var shown=new HashSet<String>();
        String local=advice;
        for(var hit:hits){
            var d=hit.doc();
            var ref=new LinkedHashMap<String,Object>();
            ref.put("chunkId",d.chunkId());ref.put("title",d.title());ref.put("leafId",d.kp());ref.put("score",hit.score());
            if(d.url()!=null && d.url().matches("https?://.+")) ref.put("url",d.url());
            if(hint){ref.put("title","关联知识点");ref.remove("url");}
            if(!hint) ref.put("excerpt",d.text().substring(0,Math.min(750,d.text().length())));
            refs.add(ref);
            String text=d.text().substring(0,Math.min(2000,d.text().length()));
            prompt.append("\n[").append(refs.size()).append("] ").append(d.title()).append("\n").append(hint?"":text);
            if(refs.size()==1 && !hint) local+="\n\n**"+d.title()+"** [1]\n\n"+text;
            if(d.kp()!=null && shown.add(d.kp()) && exercises.size()<2){
                var options=db.queryForList("""
                    SELECT q.question_id AS qid,q.stem FROM question q JOIN question_kp k USING(question_id)
                    WHERE k.kp_id=? AND q.status=1 AND q.question_id<>? ORDER BY q.question_id LIMIT 1
                    """,d.kp(),Objects.toString(qid,""));
                exercises.addAll(options);
            }
        }
        if(!hint && input.matches("(?is).*\\bthrow\\b.*") && input.contains("throws") && !refs.isEmpty())
            local="**throw** 写在方法体内，执行时抛出具体异常对象。**throws** 写在方法签名上，声明方法可能向调用方传播哪些异常。\n\n```java\nvoid check() throws java.io.IOException {\n    throw new java.io.IOException(\"读取失败\");\n}\n```\n\n"+local;
        if(hint) local="**解题提示**\n\n先判断代码能否编译，再按顺序标记 try、匹配的 catch 和 finally。记录每个分支的返回值或异常，最后检查真正执行输出的位置。提交后可以查看具体错因。";
        return new Lesson(intent,prompt.toString(),local.strip(),refs,exercises,hint);
    }
}