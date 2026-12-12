package com.zhixue.dto.record;

import lombok.Data;

import java.time.LocalDateTime;

/** 学习进度 */
@Data
public class ProgressVO {

    private String kpId;
    private Integer progress;
    private String status;
    private Integer viewCount;
    private LocalDateTime lastViewedAt;
}
