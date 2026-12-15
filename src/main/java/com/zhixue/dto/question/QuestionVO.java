package com.zhixue.dto.question;

import lombok.Data;

import java.util.List;
import java.util.Map;

/** 题目展示（不含答案与解析，判定由提交接口返回） */
@Data
public class QuestionVO {

    private String questionId;
    private List<String> kpIds;
    private String type;
    private Integer difficulty;
    private String stem;
    private String code;
    private List<Map<String, Object>> options;
    private Map<String, Object> judgeRules;
    private Integer score;
    private List<String> tags;
}
