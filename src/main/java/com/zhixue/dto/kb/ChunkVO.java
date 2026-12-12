package com.zhixue.dto.kb;

import com.zhixue.dto.CodeBlockVO;
import com.zhixue.dto.SourceRefVO;
import lombok.Data;

import java.util.List;

/** 知识片段详情 */
@Data
public class ChunkVO {

    private String chunkId;
    private String kbVersion;
    private String title;
    private String type;
    private Integer difficulty;
    private String text;
    private CodeBlockVO code;
    private List<String> kpIds;
    private List<String> keywords;
    private Integer minJdk;
    private SourceRefVO source;
}
