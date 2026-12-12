package com.zhixue.dto.ai;

import lombok.Data;

import java.util.Map;

/** 新建 AI 会话请求 */
@Data
public class CreateConversationRequest {

    private String title;

    private Map<String, Object> context;
}
