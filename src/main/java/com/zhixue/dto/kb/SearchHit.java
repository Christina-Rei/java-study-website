package com.zhixue.dto.kb;

import com.zhixue.dto.CodeBlockVO;
import com.zhixue.dto.SourceRefVO;
import lombok.Data;

import java.util.List;

/** 检索命中片段 */
@Data
public class SearchHit {

    private String chunkId;
    private String title;
    private String text;
    private CodeBlockVO code;
    private double score;
    private List<String> kpIds;
    private String type;
    private Integer difficulty;
    private SourceRefVO source;
}
