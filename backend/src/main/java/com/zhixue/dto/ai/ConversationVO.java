package com.zhixue.dto.ai;

import lombok.Data;

import java.time.LocalDateTime;

/** AI 会话摘要 */
@Data
public class ConversationVO {

    private Long conversationId;
    private String title;
    private LocalDateTime updatedAt;
}
