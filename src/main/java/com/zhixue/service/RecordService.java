package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.common.PageResult;
import com.zhixue.dto.record.HistoryVO;
import com.zhixue.dto.record.ProgressRequest;
import com.zhixue.dto.record.ProgressVO;
import com.zhixue.dto.record.SummaryVO;
import com.zhixue.entity.KnowledgePoint;
import com.zhixue.entity.LearningProgress;
import com.zhixue.entity.PracticeRecord;
import com.zhixue.entity.Question;
import com.zhixue.entity.vo.MasteryVO;
import com.zhixue.entity.vo.PracticeStatsVO;
import com.zhixue.mapper.KnowledgePointMapper;
import com.zhixue.mapper.LearningProgressMapper;
import com.zhixue.mapper.PracticeRecordMapper;
import com.zhixue.mapper.QuestionMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学习记录服务：总览、掌握度、练习历史、进度上报。
 */
@Service
public class RecordService {

    private final KnowledgePointMapper knowledgePointMapper;
    private final LearningProgressMapper learningProgressMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final QuestionMapper questionMapper;

    public RecordService(KnowledgePointMapper knowledgePointMapper,
                         LearningProgressMapper learningProgressMapper,
                         PracticeRecordMapper practiceRecordMapper,
                         QuestionMapper questionMapper) {
        this.knowledgePointMapper = knowledgePointMapper;
        this.learningProgressMapper = learningProgressMapper;
        this.practiceRecordMapper = practiceRecordMapper;
        this.questionMapper = questionMapper;
    }

    /** 学习总览 */
    public SummaryVO getSummary(Long userId) {
        // 各一级模块「完成」= 该模块所有叶子均已掌握
        List<KnowledgePoint> leaves = knowledgePointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getLevel, 3)
                .eq(KnowledgePoint::getStatus, 1));
        Set<String> mastered = learningProgressMapper.selectList(new LambdaQueryWrapper<LearningProgress>()
                        .eq(LearningProgress::getUserId, userId)
                        .eq(LearningProgress::getStatus, "mastered"))
                .stream().map(LearningProgress::getKpId).collect(Collectors.toSet());

        Map<String, Long> leafCountByModule = leaves.stream()
                .collect(Collectors.groupingBy(l -> l.getKpId().substring(0, 5), Collectors.counting()));
        Map<String, Long> masteredByModule = leaves.stream()
                .filter(l -> mastered.contains(l.getKpId()))
                .collect(Collectors.groupingBy(l -> l.getKpId().substring(0, 5), Collectors.counting()));

        long completed = leafCountByModule.entrySet().stream()
                .filter(e -> masteredByModule.getOrDefault(e.getKey(), 0L) >= e.getValue())
                .count();

        long questionTotal = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getStatus, 1));
        long questionDone = practiceRecordMapper.countDistinctQuestion(userId);

        PracticeStatsVO stats = practiceRecordMapper.selectStats(userId);
        double correctRate = stats != null && stats.getCorrectRate() != null
                ? stats.getCorrectRate().doubleValue() / 100.0 : 0.0;

        SummaryVO vo = new SummaryVO();
        vo.setCategoryCompleted(completed);
        vo.setCategoryTotal(leafCountByModule.size());
        vo.setQuestionDone(questionDone);
        vo.setQuestionTotal(questionTotal);
        vo.setQuestionDoneRate(questionTotal == 0 ? 0 : (double) questionDone / questionTotal);
        vo.setCorrectRate(round4(correctRate));
        return vo;
    }

    /** 各一级模块掌握度（读视图 v_mastery，缺失模块补 0） */
    public List<MasteryVO> getMastery(Long userId) {
        Map<String, MasteryVO> byModule = learningProgressMapper.selectMastery(userId).stream()
                .collect(Collectors.toMap(MasteryVO::getModuleId, v -> v, (a, b) -> a));
        List<KnowledgePoint> modules = knowledgePointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getLevel, 1)
                .eq(KnowledgePoint::getStatus, 1)
                .orderByAsc(KnowledgePoint::getSortOrder));
        List<MasteryVO> result = new ArrayList<>();
        for (KnowledgePoint m : modules) {
            MasteryVO vo = byModule.get(m.getKpId());
            if (vo == null) {
                vo = new MasteryVO();
                vo.setUserId(userId);
                vo.setModuleId(m.getKpId());
                vo.setModuleTitle(m.getTitle());
                vo.setMastery(BigDecimal.ZERO);
            }
            result.add(vo);
        }
        return result;
    }

    /** 练习历史（按天聚合） */
    public PageResult<HistoryVO> getHistory(Long userId, long page, long size) {
        List<PracticeRecord> records = practiceRecordMapper.selectList(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getUserId, userId)
                .orderByDesc(PracticeRecord::getSubmittedAt));
        Map<LocalDate, List<PracticeRecord>> byDay = records.stream()
                .collect(Collectors.groupingBy(r -> r.getSubmittedAt().toLocalDate()));

        List<HistoryVO> all = new ArrayList<>();
        for (Map.Entry<LocalDate, List<PracticeRecord>> e : byDay.entrySet()) {
            List<PracticeRecord> dayRecords = e.getValue();
            int count = dayRecords.size();
            int correct = (int) dayRecords.stream()
                    .filter(r -> r.getIsCorrect() != null && r.getIsCorrect() == 1).count();
            HistoryVO vo = new HistoryVO();
            vo.setTitle(e.getKey() + " 综合练习");
            vo.setSubmittedAt(dayRecords.get(0).getSubmittedAt());
            vo.setQuestionCount(count);
            vo.setCorrectCount(correct);
            vo.setCorrectRate(count == 0 ? 0 : round4((double) correct / count));
            vo.setAllCorrect(correct == count);
            all.add(vo);
        }
        all.sort(Comparator.comparing(HistoryVO::getSubmittedAt).reversed());
        return PageResult.of(all, page, size);
    }

    /** 上报学习进度（upsert，浏览次数 +1） */
    public ProgressVO reportProgress(Long userId, ProgressRequest req) {
        LearningProgress lp = learningProgressMapper.selectOne(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, userId)
                .eq(LearningProgress::getKpId, req.getKpId()));
        if (lp == null) {
            lp = new LearningProgress();
            lp.setUserId(userId);
            lp.setKpId(req.getKpId());
            lp.setProgress(req.getProgress() == null ? 0 : req.getProgress());
            lp.setStatus(req.getStatus() == null ? "learning" : req.getStatus());
            lp.setViewCount(1);
            lp.setLastViewedAt(LocalDateTime.now());
            learningProgressMapper.insert(lp);
        } else {
            if (req.getProgress() != null) {
                lp.setProgress(req.getProgress());
            }
            if (req.getStatus() != null) {
                lp.setStatus(req.getStatus());
            }
            lp.setViewCount((lp.getViewCount() == null ? 0 : lp.getViewCount()) + 1);
            lp.setLastViewedAt(LocalDateTime.now());
            learningProgressMapper.updateById(lp);
        }

        ProgressVO vo = new ProgressVO();
        vo.setKpId(lp.getKpId());
        vo.setProgress(lp.getProgress());
        vo.setStatus(lp.getStatus());
        vo.setViewCount(lp.getViewCount());
        vo.setLastViewedAt(lp.getLastViewedAt());
        return vo;
    }

    private double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
