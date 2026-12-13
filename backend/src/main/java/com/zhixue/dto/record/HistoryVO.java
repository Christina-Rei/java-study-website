package com.zhixue.dto.record;

import lombok.Data;

import java.time.LocalDateTime;

/** 练习历史条目（按天聚合） */
@Data
public class HistoryVO {

    private String title;
    private LocalDateTime submittedAt;
    private int questionCount;
    private int correctCount;
    private double correctRate;
    private boolean allCorrect;
}
