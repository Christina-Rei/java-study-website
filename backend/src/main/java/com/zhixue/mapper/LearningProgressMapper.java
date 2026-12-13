package com.zhixue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhixue.entity.LearningProgress;
import com.zhixue.entity.vo.MasteryVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 学习进度表 Mapper */
public interface LearningProgressMapper extends BaseMapper<LearningProgress> {

    /** 各一级模块掌握度（读统计视图 v_mastery） */
    @Select("SELECT * FROM v_mastery WHERE user_id = #{userId} ORDER BY module_id")
    List<MasteryVO> selectMastery(@Param("userId") Long userId);
}
