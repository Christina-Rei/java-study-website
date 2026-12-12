package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识点树表 knowledge_point（数据库详细设计 §3.2，56 节点）。
 * JSON 列（keywords/prerequisites/related/common_mistakes）经 JacksonTypeHandler 类型化映射。
 */
@Data
@TableName(value = "knowledge_point", autoResultMap = true)
public class KnowledgePoint {

    /** 知识点编号 PK（如 EX-01-03-01） */
    @TableId(value = "kp_id", type = IdType.INPUT)
    private String kpId;

    /** 节点标题 */
    private String title;

    /** 层级：1 模块 / 2 分组 / 3 叶子 */
    private Integer level;

    /** 父节点编号（一级为 null） */
    private String parentId;

    /** 同级排序 */
    private Integer sortOrder;

    /** 摘要 */
    private String summary;

    /** 关键词数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> keywords;

    /** 难度 1~3 */
    private Integer difficulty;

    /** 前置知识点 kp_id 数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> prerequisites;

    /** 关联知识点 kp_id 数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> related;

    /** 常见错误数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> commonMistakes;

    /** 状态：1 启用 / 0 弃用 */
    private Integer status;

    /** 知识库版本 */
    private String kbVersion;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
