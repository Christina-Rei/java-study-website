package com.zhixue.dto.question;

import lombok.Data;

import java.util.List;
import java.util.Map;

/** 判题结果 */
@Data
public class SubmitResultVO {

    private String questionId;

    /** 是否正确 */
    private boolean correct;

    /** 正确答案 */
    private List<String> correctAnswer;

    /** 解析 */
    private String explanation;

    /** 易错提示 {"A":"误以为…"} */
    private Map<String, Object> commonWrong;

    /** 本次是否新增/累计错题 */
    private boolean addedToWrongBook;
}
