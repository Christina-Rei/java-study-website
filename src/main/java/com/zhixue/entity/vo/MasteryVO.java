package com.zhixue.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 各一级模块掌握度（对应视图 v_mastery，数据库详细设计 §7.2）。
 */
@Data
public class MasteryVO {

    private Long userId;

    /** 模块编号（如 EX-01） */
    private String moduleId;

    /** 模块标题 */
    private String moduleTitle;

    /** 掌握度（百分比） */
    private BigDecimal mastery;
}
