package com.zhixue.dto.kb;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 学习首页聚合数据 */
@Data
public class HomeVO {

    private Welcome welcome;
    private List<CategoryVO> categories;
    private ContinueLearning continueLearning;
    private List<RecommendQuestion> recommendedQuestions;

    @Data
    public static class Welcome {
        private String title;
        private String subtitle;
    }

    @Data
    public static class CategoryVO {
        private String kpId;
        private String title;
        private String desc;
        private int groupCount;
        private int leafCount;
        private boolean highlight;
    }

    @Data
    public static class ContinueLearning {
        private String kpId;
        private String title;
        private LocalDateTime lastViewedAt;
    }

    @Data
    public static class RecommendQuestion {
        private String questionId;
        private String stem;
        private String kpId;
        private String kpTitle;
        private Integer difficulty;
        private String type;
    }
}
