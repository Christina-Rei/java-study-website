package com.zhixue.dto.kb;

import lombok.Data;

/** 叶子知识点讲解正文（对应 content.js 的 o/c/s/a/code/out/q/ans/an） */
@Data
public class KnowledgeContentVO {

    private String overview;
    private String coreConcepts;
    private String syntaxRules;
    private String appNotes;
    private String code;
    private String output;
    private String exampleQuestion;
    private String exampleAnswer;
    private String exampleAnalysis;
}
