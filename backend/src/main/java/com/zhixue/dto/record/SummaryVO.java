package com.zhixue.dto.record;

import lombok.Data;

/** 学习总览统计 */
@Data
public class SummaryVO {

    /** 已完成分类数 */
    private long categoryCompleted;

    /** 分类总数 */
    private int categoryTotal;

    /** 已作答题目数（去重） */
    private long questionDone;

    /** 题目总数 */
    private long questionTotal;

    /** 题库完成率（0~1） */
    private double questionDoneRate;

    /** 正确率（0~1） */
    private double correctRate;
}
