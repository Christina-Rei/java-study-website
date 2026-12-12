package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 练习记录流水表 practice_record（数据库详细设计 §3.9）。
 * 允许同一用户对同一题多条记录（保留作答历史）。
 */
@Data
@TableName(value = "practice_record", autoResultMap = true)
public class PracticeRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 题目编号 */
    private String questionId;

    /** 用户提交答案（数组） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> userAnswer;

    /** 是否正确 1 对 / 0 错 */
    private Integer isCorrect;

    /** 作答耗时（毫秒） */
    private Integer elapsedMs;

    /** 提交时间 */
    private LocalDateTime submittedAt;
}
