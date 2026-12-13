package com.zhixue.dto.kb;

import lombok.Data;

import java.util.List;

/** 知识点详情（元数据 + 讲解正文 + 题目数） */
@Data
public class KnowledgeDetailVO {

    private String kpId;
    private String title;
    private Integer level;
    private String parentId;
    private Integer sortOrder;
    private String summary;
    private Integer difficulty;
    private List<String> keywords;
    private List<String> prerequisites;
    private List<String> related;
    private List<String> commonMistakes;

    private KnowledgeContentVO content;

    private long questionCount;
}
