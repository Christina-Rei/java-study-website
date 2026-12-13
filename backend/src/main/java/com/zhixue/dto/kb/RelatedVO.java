package com.zhixue.dto.kb;

import lombok.Data;

import java.util.List;

/** 关联知识（前置 + 相关） */
@Data
public class RelatedVO {

    private String kpId;
    private List<KnowledgeNodeVO> prerequisites;
    private List<KnowledgeNodeVO> related;
}
