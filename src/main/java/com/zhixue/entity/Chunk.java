package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识片段表 chunk（数据库详细设计 §3.4，RAG 语料）。
 */
@Data
@TableName(value = "chunk", autoResultMap = true)
public class Chunk {

    /** 片段编号 PK（如 EX-CH-0001） */
    @TableId(value = "chunk_id", type = IdType.INPUT)
    private String chunkId;

    /** 知识库版本 */
    private String kbVersion;

    /** 片段标题 */
    private String title;

    /** 片段类型 concept/syntax/code/output/mistake/faq/best-practice */
    private String type;

    /** 难度 1~3 */
    private Integer difficulty;

    /** 纯文字正文（向量化主料） */
    private String text;

    /** 代码语言 */
    private String codeLanguage;

    /** 代码 */
    private String code;

    /** 预期输出 */
    private String codeExpectedOutput;

    /** 来源五元组 */
    private String sourceId;
    private String sourceTitle;
    private String sourceUrl;
    private String sourceLocator;
    private String sourceLicense;

    /** 关键词数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> keywords;

    /** 最低 JDK 版本 */
    private Integer minJdk;

    /** 状态 active / deprecated */
    private String status;

    /** 更新日期（DATE） */
    private LocalDate updatedAt;

    private LocalDateTime createdAt;
}
