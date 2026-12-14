package com.zhixue.controller;

import com.zhixue.common.Result;
import com.zhixue.dto.ai.ChatRequest;
import com.zhixue.dto.ai.ChatResponse;
import com.zhixue.dto.ai.ConversationVO;
import com.zhixue.dto.ai.CreateConversationRequest;
import com.zhixue.dto.ai.MessageVO;
import com.zhixue.security.UserContext;
import com.zhixue.service.AiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import com.zhixue.service.ai.*;
import com.zhixue.entity.AiMessage;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import jakarta.validation.constraints.Size;

/**
 * AI 助手接口（需登录）。
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    private final ChatStream stream;
    private final ChatStore store;
    public AiController(AiService aiService, ChatStream stream, ChatStore store) {
        this.stream=stream;this.store=store;
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest req) {
        return Result.ok(aiService.chat(UserContext.require(), req));
    }

    @GetMapping("/conversations")
    public Result<?> listConversations(@RequestParam(defaultValue="") String search) {
        return Result.ok(store.list(UserContext.require(),search));
    }

    @PostMapping("/conversations")
    public Result<ConversationVO> createConversation(@RequestBody CreateConversationRequest req) {
        return Result.ok(aiService.createConversation(UserContext.require(), req));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public Result<List<AiMessage>> listMessages(@PathVariable Long conversationId) {
        return Result.ok(store.all(UserContext.require(), conversationId));
    }

    @GetMapping("/status")
    public Result<?> status(){return Result.ok(stream.status(UserContext.require()));}
    @PostMapping(value="/chat/stream",produces="text/event-stream")
    public SseEmitter chatStream(@Valid @RequestBody ChatRequest req){return stream.start(UserContext.require(),req);}
    @PostMapping("/chat/{id}/stop")
    public Result<?> stop(@PathVariable String id){stream.stop(UserContext.require(),id);return Result.ok(true);}
    public record Change(@Size(max=180) String title,Boolean pinned){}
    @PatchMapping("/conversations/{id}")
    public Result<?> change(@PathVariable long id,@Valid @RequestBody Change req){
        store.change(UserContext.require(),id,req.title(),req.pinned());return Result.ok(true);
    }
    @DeleteMapping("/conversations/{id}")
    public Result<?> remove(@PathVariable long id){store.remove(UserContext.require(),id);return Result.ok(true);}
    @DeleteMapping("/messages/{id}")
    public Result<?> delete(@PathVariable long id){store.delete(UserContext.require(),id);return Result.ok(true);}
    @PostMapping("/messages/{id}/feedback")
    public Result<?> rate(@PathVariable long id,@RequestParam int value){
        store.rate(UserContext.require(),id,Integer.signum(value));return Result.ok(true);
    }
    @PostMapping("/attachments")
    public Result<?> upload(@RequestParam long cid,@RequestParam MultipartFile file){
        return Result.ok(store.upload(UserContext.require(),cid,file));
    }
    @DeleteMapping("/attachments/{id}")
    public Result<?> detach(@PathVariable long id,@RequestParam long cid){
        store.detach(UserContext.require(),cid,id);return Result.ok(true);
    }
}
