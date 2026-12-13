package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 片段-知识点关联表 chunk_kp（数据库详细设计 §3.5，M:N）。
 */
@Data
@TableName("chunk_kp")
public class ChunkKp {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 片段编号 */
    private String chunkId;

    /** 知识点编号 */
    private String kpId;
}
