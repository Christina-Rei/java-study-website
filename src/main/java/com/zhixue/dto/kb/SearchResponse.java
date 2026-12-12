package com.zhixue.dto.kb;

import lombok.Data;

import java.util.List;

/** 知识检索响应 */
@Data
public class SearchResponse {

    private String kbVersion;
    private String query;
    private long elapsedMs;
    private List<SearchHit> hits;
}
