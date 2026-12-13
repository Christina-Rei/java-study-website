package com.zhixue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhixue.entity.Question;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 题目表 Mapper */
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 按知识点抽题（联表 question_kp，由易到难）。
     * 结果映射见 resources/mapper/QuestionMapper.xml。
     */
    List<Question> selectByKpId(@Param("kpId") String kpId);

    /**
     * 按多个知识点抽题（支持分组/模块抽题），可选题型、难度过滤。
     */
    List<Question> selectByKpIds(@Param("kpIds") List<String> kpIds,
                                 @Param("type") String type,
                                 @Param("difficulty") Integer difficulty);
}
