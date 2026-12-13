package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 热门搜索统计表 hot_search（由触发器 trg_search_log 聚合维护，主键为关键词）。
 */
@Data
@TableName("hot_search")
public class HotSearch {

    /** 搜索关键词 PK */
    @TableId(value = "keyword", type = IdType.INPUT)
    private String keyword;

    /** 搜索次数 */
    private Integer count;

    private LocalDateTime updatedAt;
}
