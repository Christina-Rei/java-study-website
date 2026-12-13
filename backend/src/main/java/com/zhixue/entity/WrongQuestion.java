package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 错题本表 wrong_question（数据库详细设计 §3.10）。
 * 唯一键 (user_id, question_id)。
 */
@Data
@TableName("wrong_question")
public class WrongQuestion {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 题目编号 */
    private String questionId;

    /** 累计错误次数 */
    private Integer wrongCount;

    /** 最近答错时间 */
    private LocalDateTime lastWrongAt;

    /** 0 未解决 / 1 已重练通过 */
    private Integer resolved;
}
