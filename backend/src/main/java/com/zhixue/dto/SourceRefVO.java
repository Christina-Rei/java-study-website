package com.zhixue.dto;

import lombok.Data;

/** 来源引用（片段/题目依据的知识来源） */
@Data
public class SourceRefVO {
    private String id;
    private String title;
    private String url;
    private String locator;
    private String license;
}
