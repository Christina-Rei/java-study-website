package com.zhixue.dto.kb;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/** 知识检索请求（格式沿用检索接口契约 v1.0） */
@Data
public class SearchRequest {

    @NotBlank(message = "检索关键词不能为空")
    private String query;

    /** 返回条数，默认 5 */
    private Integer topK;

    private Filters filters;

    @Data
    public static class Filters {
        private List<String> kpIds;
        private List<String> types;
        private Integer difficultyMax;
        private Integer minJdk;
    }
}
