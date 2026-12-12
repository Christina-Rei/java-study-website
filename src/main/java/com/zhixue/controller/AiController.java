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

/**
 * AI 助手接口（需登录）。
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest req) {
        return Result.ok(aiService.chat(UserContext.require(), req));
    }

    @GetMapping("/conversations")
    public Result<List<ConversationVO>> listConversations() {
        return Result.ok(aiService.listConversations(UserContext.require()));
    }

    @PostMapping("/conversations")
    public Result<ConversationVO> createConversation(@RequestBody CreateConversationRequest req) {
        return Result.ok(aiService.createConversation(UserContext.require(), req));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public Result<List<MessageVO>> listMessages(@PathVariable Long conversationId) {
        return Result.ok(aiService.listMessages(UserContext.require(), conversationId));
    }
}
