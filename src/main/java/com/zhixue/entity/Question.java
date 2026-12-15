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
 * 题目表 question（数据库详细设计 §3.6）。
 * options/answer/common_wrong/tags 为 JSON 列，经 JacksonTypeHandler 类型化映射。
 */
@Data
@TableName(value = "question", autoResultMap = true)
public class Question {

    /** 题目编号 PK（如 EX-Q-0001） */
    @TableId(value = "question_id", type = IdType.INPUT)
    private String questionId;

    /** 题型 single/multiple/judge/fill/code-reading/code-completion */
    private String type;

    /** 难度 1~3 */
    private Integer difficulty;

    /** 题干 */
    private String stem;

    /** 代码片段（code-* 类型） */
    private String code;

    /** 选项 [{key,text}]；judge 固定 A/B；fill 为空 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> options;

    /** 答案数组 ["B"] / ["A","C"] / 填空多答案；代码补全题为参考答案代码 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> answer;

    /** 代码补全判题规则 {"required":[...],"forbidden":[...]}，仅 code-completion 使用 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> judgeRules;

    /** 解析 */
    private String explanation;

    /** 易错提示 {"A":"误以为…"} */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> commonWrong;

    /** 分值 */
    private Integer score;

    /** 标签数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;

    /** 状态：1 启用 / 0 弃用 */
    private Integer status;

    /** 知识库版本 */
    private String kbVersion;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
