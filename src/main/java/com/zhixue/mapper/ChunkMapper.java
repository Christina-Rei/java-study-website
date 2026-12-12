package com.zhixue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhixue.entity.Chunk;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 知识片段表 Mapper（RAG 语料） */
public interface ChunkMapper extends BaseMapper<Chunk> {

    /**
     * 按知识点取知识片段（联表 chunk_kp）。
     * 结果映射见 resources/mapper/ChunkMapper.xml。
     */
    List<Chunk> selectByKpId(@Param("kpId") String kpId);
}
