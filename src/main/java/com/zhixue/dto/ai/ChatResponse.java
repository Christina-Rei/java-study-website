package com.zhixue.dto.ai;

import com.zhixue.dto.CodeBlockVO;
import lombok.Data;

import java.util.List;

/** AI 对话响应 */
@Data
public class ChatResponse {

    private Long conversationId;
    private Long messageId;
    private String answer;
    private List<String> steps;
    private List<CodeBlockVO> codeBlocks;
    private List<AiRef> refs;

    /** 是否超纲拒答 */
    private boolean refused;
    private String refusedReason;

    @Data
    public static class AiRef {
        private String chunkId;
        private String title;
        private String url;
    }
}
