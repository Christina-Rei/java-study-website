package com.zhixue.dto.ai;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** AI 对话请求 */
@Data
public class ChatRequest {

    @NotBlank(message = "问题不能为空")
    private String message;

    /** 会话 ID，续接多轮；不传则新建会话 */
    private Long conversationId;

    /** 幂等键 */
    private String requestId;

    /** 页面上下文 */
    private Context context;

    @Data
    public static class Context {
        private String leafId;
        private String questionId;
        private String page;
        private String code;
    }
}
