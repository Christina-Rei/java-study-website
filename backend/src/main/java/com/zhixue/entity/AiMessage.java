package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * AI 消息表 ai_message（数据库详细设计 §3.11）。
 */
@Data
@TableName(value = "ai_message", autoResultMap = true)
public class AiMessage {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属会话 ID */
    private Long conversationId;

    /** 角色 user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    /** 引用来源（chunkId + 标题 + URL） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> refs;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String,Object> metadata;

    private LocalDateTime createdAt;
}
