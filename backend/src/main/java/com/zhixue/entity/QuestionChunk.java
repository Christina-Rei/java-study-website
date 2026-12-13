package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 题目-片段关联表 question_chunk（数据库详细设计 §3.7，M:N，对应 source_chunk_ids）。
 */
@Data
@TableName("question_chunk")
public class QuestionChunk {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 题目编号 */
    private String questionId;

    /** 片段编号 */
    private String chunkId;
}
