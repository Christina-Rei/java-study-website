package com.zhixue.dto.record;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 学习进度上报请求 */
@Data
public class ProgressRequest {

    @NotBlank(message = "知识点编号不能为空")
    private String kpId;

    /** 0~100 */
    private Integer progress;

    /** not_started / learning / mastered */
    private String status;
}
