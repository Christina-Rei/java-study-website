package com.zhixue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhixue.entity.KnowledgePoint;

/**
 * 知识点树表 Mapper。
 * <p>知识树按父子层级查询可直接用 {@link BaseMapper#selectList} 配合 LambdaQueryWrapper：
 * {@code eq(parentId).eq(status,1).orderByAsc(sortOrder)}，无需额外 SQL。</p>
 */
public interface KnowledgePointMapper extends BaseMapper<KnowledgePoint> {
}
