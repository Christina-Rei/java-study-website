package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 叶子知识点详解表 knowledge_content（数据库详细设计 §3.3，1:1，对应前端 content.js 的 o/c/s/a/code/out/q/ans/an）。
 */
@Data
@TableName("knowledge_content")
public class KnowledgeContent {

    /** 叶子知识点编号 PK/FK */
    @TableId(value = "kp_id", type = IdType.INPUT)
    private String kpId;

    /** 概述 */
    private String overview;

    /** 核心概念 */
    private String coreConcepts;

    /** 语法规则 */
    private String syntaxRules;

    /** 应用注意 */
    private String appNotes;

    /** 代码讲解 */
    private String code;

    /** 运行结果 / 预期输出 */
    private String output;

    /** 例题题干 */
    private String exampleQuestion;

    /** 例题答案 */
    private String exampleAnswer;

    /** 例题解析 */
    private String exampleAnalysis;
}
