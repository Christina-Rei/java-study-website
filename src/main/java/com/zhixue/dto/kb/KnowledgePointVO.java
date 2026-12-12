package com.zhixue.dto.kb;

import lombok.Data;

import java.util.List;

/** 知识树节点 */
@Data
public class KnowledgePointVO {

    private String kpId;
    private String title;
    private Integer level;
    private String parentId;
    private Integer sortOrder;
    private String summary;
    private Integer difficulty;
    private List<String> keywords;
}
