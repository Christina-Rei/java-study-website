package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import com.zhixue.dto.ai.ChatRequest;
import com.zhixue.dto.ai.ChatResponse;
import com.zhixue.dto.ai.ConversationVO;
import com.zhixue.dto.ai.CreateConversationRequest;
import com.zhixue.dto.ai.MessageVO;
import com.zhixue.dto.kb.SearchHit;
import com.zhixue.dto.kb.SearchRequest;
import com.zhixue.dto.kb.SearchResponse;
import com.zhixue.entity.AiConversation;
import com.zhixue.entity.AiMessage;
import com.zhixue.mapper.AiConversationMapper;
import com.zhixue.mapper.AiMessageMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI 助手服务。
 * <p>课程阶段采用「知识库检索 + 规则拼装」的实现（真实大模型调用作为后续扩展点）：
 * 先检索知识库（topK=4），命中则基于片段拼装回答并附引用；未命中明确拒答、不编造。</p>
 */
@Service
public class AiService {

    private final AiConversationMapper aiConversationMapper;
    private final AiMessageMapper aiMessageMapper;
    private final KnowledgeService knowledgeService;

    public AiService(AiConversationMapper aiConversationMapper,
                     AiMessageMapper aiMessageMapper,
                     KnowledgeService knowledgeService) {
        this.aiConversationMapper = aiConversationMapper;
        this.aiMessageMapper = aiMessageMapper;
        this.knowledgeService = knowledgeService;
    }

    /** 多轮对话 */
    public ChatResponse chat(Long userId, ChatRequest req) {
        AiConversation conv;
        if (req.getConversationId() != null) {
            conv = aiConversationMapper.selectById(req.getConversationId());
            if (conv == null || (conv.getUserId() != null && !conv.getUserId().equals(userId))) {
                throw new BizException(ErrorCode.NOT_FOUND);
            }
        } else {
            conv = new AiConversation();
            conv.setUserId(userId);
            String title = req.getMessage();
            conv.setTitle(title.length() > 30 ? title.substring(0, 30) : title);
            if (req.getContext() != null) {
                Map<String, Object> ctx = new LinkedHashMap<>();
                ctx.put("leafId", req.getContext().getLeafId());
                ctx.put("questionId", req.getContext().getQuestionId());
                ctx.put("page", req.getContext().getPage());
                ctx.put("code", req.getContext().getCode());
                conv.setContext(ctx);
            }
            aiConversationMapper.insert(conv);
        }

        // 保存用户消息
        AiMessage userMsg = new AiMessage();
        userMsg.setConversationId(conv.getId());
        userMsg.setRole("user");
        userMsg.setContent(req.getMessage());
        aiMessageMapper.insert(userMsg);

        // 检索知识库
        SearchRequest sr = new SearchRequest();
        sr.setQuery(req.getMessage());
        sr.setTopK(4);
        SearchResponse search = knowledgeService.search(sr);
        List<SearchHit> hits = search.getHits();

        AiMessage assistantMsg = new AiMessage();
        assistantMsg.setConversationId(conv.getId());
        assistantMsg.setRole("assistant");

        ChatResponse resp = new ChatResponse();
        resp.setConversationId(conv.getId());

        if (hits.isEmpty()) {
            String answer = "抱歉，知识库中暂无与「" + req.getMessage() + "」相关的资料。为避免编造，无法给出有依据的回答。";
            assistantMsg.setContent(answer);
            resp.setAnswer(answer);
            resp.setRefused(true);
            resp.setRefusedReason(ErrorCode.AI_KNOWLEDGE_MISSING.getMessage());
        } else {
            StringBuilder answer = new StringBuilder("根据知识库检索，以下内容与您的问题相关：");
            List<ChatResponse.AiRef> refs = new ArrayList<>();
            List<Map<String, Object>> dbRefs = new ArrayList<>();
            for (SearchHit hit : hits) {
                answer.append("\n\n【").append(hit.getTitle()).append("】\n")
                        .append(truncate(hit.getText(), 300));
                ChatResponse.AiRef ref = new ChatResponse.AiRef();
                ref.setChunkId(hit.getChunkId());
                ref.setTitle(hit.getTitle());
                ref.setUrl(hit.getSource() != null ? hit.getSource().getUrl() : null);
                refs.add(ref);

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("chunkId", hit.getChunkId());
                m.put("title", hit.getTitle());
                m.put("url", hit.getSource() != null ? hit.getSource().getUrl() : null);
                dbRefs.add(m);
            }
            answer.append("\n\n参考：").append(refs.stream()
                    .map(r -> r.getTitle() + "（" + (r.getUrl() == null ? "" : r.getUrl()) + "）")
                    .collect(Collectors.joining("；")));
            assistantMsg.setContent(answer.toString());
            assistantMsg.setRefs(dbRefs);
            resp.setAnswer(answer.toString());
            resp.setRefs(refs);
            resp.setRefused(false);
        }

        aiMessageMapper.insert(assistantMsg);
        resp.setMessageId(assistantMsg.getId());
        return resp;
    }

    /** 会话列表 */
    public List<ConversationVO> listConversations(Long userId) {
        return aiConversationMapper.selectList(new LambdaQueryWrapper<AiConversation>()
                        .eq(AiConversation::getUserId, userId)
                        .orderByDesc(AiConversation::getUpdatedAt))
                .stream().map(c -> {
                    ConversationVO vo = new ConversationVO();
                    vo.setConversationId(c.getId());
                    vo.setTitle(c.getTitle());
                    vo.setUpdatedAt(c.getUpdatedAt());
                    return vo;
                }).collect(Collectors.toList());
    }

    /** 新建会话 */
    public ConversationVO createConversation(Long userId, CreateConversationRequest req) {
        AiConversation conv = new AiConversation();
        conv.setUserId(userId);
        conv.setTitle(req.getTitle() == null || req.getTitle().isBlank() ? "新会话" : req.getTitle());
        conv.setContext(req.getContext());
        aiConversationMapper.insert(conv);
        ConversationVO vo = new ConversationVO();
        vo.setConversationId(conv.getId());
        vo.setTitle(conv.getTitle());
        vo.setUpdatedAt(conv.getUpdatedAt());
        return vo;
    }

    /** 会话消息列表 */
    public List<MessageVO> listMessages(Long userId, Long conversationId) {
        AiConversation conv = aiConversationMapper.selectById(conversationId);
        if (conv == null || (conv.getUserId() != null && !conv.getUserId().equals(userId))) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return aiMessageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getConversationId, conversationId)
                        .orderByAsc(AiMessage::getId))
                .stream().map(m -> {
                    MessageVO vo = new MessageVO();
                    vo.setId(m.getId());
                    vo.setRole(m.getRole());
                    vo.setContent(m.getContent());
                    vo.setRefs(m.getRefs());
                    vo.setCreatedAt(m.getCreatedAt());
                    return vo;
                }).collect(Collectors.toList());
    }

    private String truncate(String s, int maxLen) {
        if (s == null) {
            return "";
        }
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "……";
    }
}
