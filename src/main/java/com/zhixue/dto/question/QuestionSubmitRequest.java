package com.zhixue.dto.question;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** 提交答案请求 */
@Data
public class QuestionSubmitRequest {

    /** 用户答案：单选/判断 ["B"]，多选 ["A","C"]，填空 ["捕获"] */
    @NotEmpty(message = "答案不能为空")
    private List<String> answer;

    /** 作答耗时（毫秒） */
    private Integer elapsedMs;
}
