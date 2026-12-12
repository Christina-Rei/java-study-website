package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 搜索日志表 search_log（数据库详细设计 §3.12，可选，热门搜索统计）。
 */
@Data
@TableName("search_log")
public class SearchLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户 ID（可空） */
    private Long userId;

    /** 搜索关键词 */
    private String keyword;

    private LocalDateTime searchedAt;
}
