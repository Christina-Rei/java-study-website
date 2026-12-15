package com.zhixue.service.ai;

import com.zhixue.common.*;
import com.zhixue.entity.*;
import com.zhixue.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.sql.Statement;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatStore {
    private final JdbcTemplate db;
    private final AiConversationMapper conversations;
    private final AiMessageMapper messages;

    public AiConversation own(long uid,long id){
        var c=conversations.selectById(id);
        if(c==null || !Objects.equals(c.getUserId(),uid)) throw new BizException(ErrorCode.NOT_FOUND);
        return c;
    }
    public List<Map<String,Object>> list(long uid,String term){
        return db.queryForList("""
            SELECT id AS conversationId,title,pinned,updated_at AS updatedAt FROM ai_conversation c
            WHERE user_id=? AND (locate(?,title)>0 OR EXISTS
            (SELECT 1 FROM ai_message WHERE conversation_id=c.id AND locate(?,content)>0))
            ORDER BY pinned DESC,updated_at DESC,id DESC
            """,uid,term,term);
    }
    public void change(long uid,long id,String title,Boolean pin){
        own(uid,id);
        if(title!=null && !title.isBlank()) db.update("UPDATE ai_conversation SET title=? WHERE id=?",title.strip(),id);
        if(pin!=null) db.update("UPDATE ai_conversation SET pinned=? WHERE id=?",pin,id);
    }
    public void remove(long uid,long id){
        own(uid,id);
        conversations.deleteById(id);
    }
    public List<AiMessage> all(long uid,long id){
        own(uid,id);
        return messages.selectList(new QueryWrapper<AiMessage>().eq("conversation_id",id).orderByAsc("id"));
    }
    public AiMessage message(long uid,long id){
        var m=messages.selectById(id);
        if(m==null) throw new BizException(ErrorCode.NOT_FOUND);
        own(uid,m.getConversationId());
        return m;
    }
    public void delete(long uid,long id){message(uid,id);messages.deleteById(id);}
    public void rate(long uid,long id,int score){
        message(uid,id);
        db.update("update ai_message set metadata=json_set(coalesce(metadata,json_object()),'$.feedback',?) where id=?",score,id);
    }
    public Map<String,Object> upload(long uid,long cid,MultipartFile file){
        own(uid,cid);
        db.update("delete from ai_attachment where message_id is null and created_at<now()-interval 1 day");
        String text=FileReaderService.parse(file), name=file.getOriginalFilename();
        var key=new GeneratedKeyHolder();
        db.update(c->{
            var stmt=c.prepareStatement("INSERT INTO ai_attachment(conversation_id,name,body) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS);
            stmt.setLong(1,cid);stmt.setString(2,name);stmt.setString(3,text);
            return stmt;
        },key);
        return Map.of("id",Objects.requireNonNull(key.getKey()).longValue(),"name",name);
    }
    public void detach(long uid,long cid,long id){
        own(uid,cid);
        db.update("DELETE FROM ai_attachment WHERE id=? AND conversation_id=? AND message_id IS NULL",id,cid);
    }
    @Transactional
    public AiMessage saveQuestion(long uid,long cid,String question,List<Long> files,Map<String,Object> meta){
        own(uid,cid);
        var names=new ArrayList<String>();
        for(Long file:files){
            var rows=db.queryForList("SELECT name FROM ai_attachment WHERE id=? AND conversation_id=? AND message_id IS NULL FOR UPDATE",String.class,file,cid);
            if(rows.isEmpty()) throw new BizException(ErrorCode.NOT_FOUND);
            names.add(rows.get(0));
        }
        meta.put("files",names);
        var m=new AiMessage();m.setRole("user");m.setContent(question);m.setConversationId(cid);m.setMetadata(meta);
        messages.insert(m);
        for(Long file:files) db.update("update ai_attachment set message_id=? where id=? and conversation_id=?",m.getId(),file,cid);
        db.update("update ai_conversation set title=if(title='新会话',left(?,32),title),updated_at=now() where id=?",question,cid);
        return m;
    }
    public String excerpts(long cid,String query){
        var parts=db.queryForList("select name,body from ai_attachment where conversation_id=? and message_id is not null order by id desc limit 5",cid);
        var out=new StringBuilder();
        for(var f:parts) out.append(f.get("name")).append("\n").append(FileReaderService.excerpt((String)f.get("body"),query)).append("\n");
        return out.toString();
    }
    @Transactional
    public void saveAnswer(AiMessage message,String intent,String hits,long retrieval,long total){
        messages.insert(message);
        db.update("insert into ai_retrieval_log values(?,?,?,?,?)",message.getId(),intent,hits,retrieval,total);
        db.update("update ai_conversation set updated_at=now() where id=?",message.getConversationId());
    }
}
