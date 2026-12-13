package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 题目-知识点关联表 question_kp（数据库详细设计 §3.7，M:N，考查知识点）。
 */
@Data
@TableName("question_kp")
public class QuestionKp {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 题目编号 */
    private String questionId;

    /** 知识点编号 */
    private String kpId;
}
