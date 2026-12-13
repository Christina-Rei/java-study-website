package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * AI 会话表 ai_conversation（数据库详细设计 §3.11）。
 */
@Data
@TableName(value = "ai_conversation", autoResultMap = true)
public class AiConversation {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户 ID（可空支持游客） */
    private Long userId;

    /** 会话标题 */
    private String title;

    /** 页面上下文 leafId/questionId/page/code */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> context;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
