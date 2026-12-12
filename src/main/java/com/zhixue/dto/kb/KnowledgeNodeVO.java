package com.zhixue.dto.kb;

import lombok.Data;

/** 知识点简略节点（关联/前置展示用） */
@Data
public class KnowledgeNodeVO {

    private String kpId;
    private String title;
    private Integer level;
}
