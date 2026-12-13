package com.zhixue.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 题库练习统计（对应视图 v_practice_stats，数据库详细设计 §7.1）。
 */
@Data
public class PracticeStatsVO {

    private Long userId;

    /** 已作答题目数（去重） */
    private Long triedQuestions;

    /** 答对次数 */
    private Long correctCount;

    /** 答错次数 */
    private Long wrongCount;

    /** 正确率（百分比） */
    private BigDecimal correctRate;
}
