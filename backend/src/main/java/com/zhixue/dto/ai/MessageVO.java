package com.zhixue.dto.ai;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** AI 会话消息 */
@Data
public class MessageVO {

    private Long id;
    private String role;
    private String content;
    private List<Map<String, Object>> refs;
    private LocalDateTime createdAt;
}
