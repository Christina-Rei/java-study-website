package com.zhixue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhixue.entity.PracticeRecord;
import com.zhixue.entity.vo.PracticeStatsVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 练习记录流水表 Mapper */
public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {

    /** 题库练习统计（读统计视图 v_practice_stats） */
    @Select("SELECT * FROM v_practice_stats WHERE user_id = #{userId}")
    PracticeStatsVO selectStats(@Param("userId") Long userId);

    /** 已作答题目数（去重） */
    @Select("SELECT COUNT(DISTINCT question_id) FROM practice_record WHERE user_id = #{userId}")
    long countDistinctQuestion(@Param("userId") Long userId);
}
