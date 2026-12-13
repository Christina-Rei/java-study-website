package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习进度表 learning_progress（数据库详细设计 §3.8）。
 * 唯一键 (user_id, kp_id)：一个用户对一个知识点一条进度。
 */
@Data
@TableName("learning_progress")
public class LearningProgress {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 知识点编号（叶子） */
    private String kpId;

    /** 进度 0~100 */
    private Integer progress;

    /** not_started / learning / mastered */
    private String status;

    /** 浏览次数 */
    private Integer viewCount;

    /** 最近学习时间 */
    private LocalDateTime lastViewedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
