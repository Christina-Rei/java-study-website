package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import com.zhixue.common.PageResult;
import com.zhixue.dto.question.QuestionSubmitRequest;
import com.zhixue.dto.question.QuestionVO;
import com.zhixue.dto.question.SubmitResultVO;
import com.zhixue.dto.question.WrongQuestionVO;
import com.zhixue.entity.KnowledgePoint;
import com.zhixue.entity.PracticeRecord;
import com.zhixue.entity.Question;
import com.zhixue.entity.QuestionKp;
import com.zhixue.entity.WrongQuestion;
import com.zhixue.mapper.KnowledgePointMapper;
import com.zhixue.mapper.PracticeRecordMapper;
import com.zhixue.mapper.QuestionKpMapper;
import com.zhixue.mapper.QuestionMapper;
import com.zhixue.mapper.WrongQuestionMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 题库服务：题目列表/详情、提交判定、错题本。
 */
@Service
public class QuestionService {

    private final QuestionMapper questionMapper;
    private final QuestionKpMapper questionKpMapper;
    private final KnowledgePointMapper knowledgePointMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;

    public QuestionService(QuestionMapper questionMapper,
                           QuestionKpMapper questionKpMapper,
                           KnowledgePointMapper knowledgePointMapper,
                           PracticeRecordMapper practiceRecordMapper,
                           WrongQuestionMapper wrongQuestionMapper) {
        this.questionMapper = questionMapper;
        this.questionKpMapper = questionKpMapper;
        this.knowledgePointMapper = knowledgePointMapper;
        this.practiceRecordMapper = practiceRecordMapper;
        this.wrongQuestionMapper = wrongQuestionMapper;
    }

    /** 题目列表（按叶子/分组/模块抽题，由易到难，不含答案） */
    public PageResult<QuestionVO> listQuestions(String kpId, String groupId, String moduleId,
                                                String type, Integer difficulty, long page, long size) {
        List<String> leafIds = resolveLeafIds(kpId, groupId, moduleId);
        if (leafIds.isEmpty()) {
            return PageResult.of(new ArrayList<>(), page, size);
        }
        List<Question> questions = questionMapper.selectByKpIds(leafIds, type, difficulty);
        List<QuestionVO> vos = questions.stream()
                .map(q -> toVO(q, kpIdsOf(q.getQuestionId())))
                .collect(Collectors.toList());
        return PageResult.of(vos, page, size);
    }

    /** 题目详情（不含答案与解析） */
    public QuestionVO getQuestion(String questionId) {
        Question q = requireQuestion(questionId);
        return toVO(q, kpIdsOf(questionId));
    }

    /** 提交答案：判定 + 写练习记录（错题收录由触发器 trg_practice_wrong 完成） */
    public SubmitResultVO submit(Long userId, String questionId, QuestionSubmitRequest req) {
        Question q = requireQuestion(questionId);
        boolean correct = judge(q, req.getAnswer());

        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setQuestionId(questionId);
        record.setUserAnswer(req.getAnswer());
        record.setIsCorrect(correct ? 1 : 0);
        record.setElapsedMs(req.getElapsedMs());
        record.setSubmittedAt(LocalDateTime.now());
        practiceRecordMapper.insert(record);

        SubmitResultVO vo = new SubmitResultVO();
        vo.setQuestionId(questionId);
        vo.setCorrect(correct);
        vo.setCorrectAnswer(q.getAnswer());
        vo.setExplanation(q.getExplanation());
        vo.setCommonWrong(q.getCommonWrong());
        vo.setAddedToWrongBook(!correct);
        return vo;
    }

    /** 错题本列表 */
    public PageResult<WrongQuestionVO> listWrongQuestions(Long userId, Integer resolved, long page, long size) {
        LambdaQueryWrapper<WrongQuestion> w = new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId);
        if (resolved != null) {
            w.eq(WrongQuestion::getResolved, resolved);
        }
        w.orderByDesc(WrongQuestion::getLastWrongAt);
        List<WrongQuestion> wqs = wrongQuestionMapper.selectList(w);

        List<WrongQuestionVO> vos = new ArrayList<>();
        for (WrongQuestion wq : wqs) {
            Question q = questionMapper.selectById(wq.getQuestionId());
            if (q == null) {
                continue;
            }
            WrongQuestionVO vo = new WrongQuestionVO();
            vo.setQuestionId(q.getQuestionId());
            vo.setType(q.getType());
            vo.setDifficulty(q.getDifficulty());
            vo.setStem(q.getStem());
            List<String> kpIds = kpIdsOf(q.getQuestionId());
            vo.setKpIds(kpIds);
            vo.setGroupTitle(groupTitleOf(kpIds));
            vo.setWrongCount(wq.getWrongCount());
            vo.setLastWrongAt(wq.getLastWrongAt());
            vo.setResolved(wq.getResolved());
            vos.add(vo);
        }
        return PageResult.of(vos, page, size);
    }

    /** 手动收录错题 */
    public void addWrongQuestion(Long userId, String questionId) {
        requireQuestion(questionId);
        WrongQuestion existing = wrongQuestionMapper.selectOne(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getQuestionId, questionId));
        if (existing != null) {
            existing.setWrongCount((existing.getWrongCount() == null ? 0 : existing.getWrongCount()) + 1);
            existing.setLastWrongAt(LocalDateTime.now());
            existing.setResolved(0);
            wrongQuestionMapper.updateById(existing);
        } else {
            WrongQuestion wq = new WrongQuestion();
            wq.setUserId(userId);
            wq.setQuestionId(questionId);
            wq.setWrongCount(1);
            wq.setLastWrongAt(LocalDateTime.now());
            wq.setResolved(0);
            wrongQuestionMapper.insert(wq);
        }
    }

    /** 移除错题（重练通过） */
    public void removeWrongQuestion(Long userId, String questionId) {
        int deleted = wrongQuestionMapper.delete(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getQuestionId, questionId));
        if (deleted == 0) {
            throw new BizException(ErrorCode.WRONG_QUESTION_NOT_FOUND);
        }
    }

    // ---------- 私有辅助 ----------

    private List<String> resolveLeafIds(String kpId, String groupId, String moduleId) {
        if (kpId != null && !kpId.isBlank()) {
            return List.of(kpId);
        }
        LambdaQueryWrapper<KnowledgePoint> w = new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getLevel, 3)
                .eq(KnowledgePoint::getStatus, 1);
        if (groupId != null && !groupId.isBlank()) {
            w.eq(KnowledgePoint::getParentId, groupId);
        } else if (moduleId != null && !moduleId.isBlank()) {
            w.likeRight(KnowledgePoint::getKpId, moduleId + "-");
        }
        return knowledgePointMapper.selectList(w).stream()
                .map(KnowledgePoint::getKpId).collect(Collectors.toList());
    }

    private List<String> kpIdsOf(String questionId) {
        return questionKpMapper.selectList(new LambdaQueryWrapper<QuestionKp>()
                        .eq(QuestionKp::getQuestionId, questionId))
                .stream().map(QuestionKp::getKpId).collect(Collectors.toList());
    }

    private String groupTitleOf(List<String> kpIds) {
        if (kpIds.isEmpty()) {
            return "";
        }
        KnowledgePoint leaf = knowledgePointMapper.selectById(kpIds.get(0));
        if (leaf == null || leaf.getParentId() == null) {
            return "";
        }
        KnowledgePoint group = knowledgePointMapper.selectById(leaf.getParentId());
        return group == null ? "" : group.getTitle();
    }

    private Question requireQuestion(String questionId) {
        Question q = questionMapper.selectById(questionId);
        if (q == null || (q.getStatus() != null && q.getStatus() == 0)) {
            throw new BizException(ErrorCode.QUESTION_NOT_FOUND);
        }
        return q;
    }

    private QuestionVO toVO(Question q, List<String> kpIds) {
        QuestionVO vo = new QuestionVO();
        vo.setQuestionId(q.getQuestionId());
        vo.setKpIds(kpIds);
        vo.setType(q.getType());
        vo.setDifficulty(q.getDifficulty());
        vo.setStem(q.getStem());
        vo.setCode(q.getCode());
        vo.setOptions(q.getOptions());
        vo.setJudgeRules(q.getJudgeRules());
        vo.setScore(q.getScore());
        vo.setTags(q.getTags());
        return vo;
    }

    /** 判题规则（后端功能清单 §3）：单选/判断/代码阅读精确匹配；多选无序集合相等；填空大小写不敏感多答案；代码补全按规则匹配 */
    private boolean judge(Question q, List<String> userAnswer) {
        if (userAnswer == null || userAnswer.isEmpty()) {
            return false;
        }
        String type = q.getType() == null ? "" : q.getType();
        if ("code-completion".equals(type)) {
            return judgeCodeCompletion(q, userAnswer);
        }
        List<String> correct = q.getAnswer();
        if (correct == null || correct.isEmpty()) {
            return false;
        }
        switch (type) {
            case "multiple":
                return new HashSet<>(correct).equals(new HashSet<>(userAnswer));
            case "fill":
                for (String ua : userAnswer) {
                    if (ua == null) {
                        continue;
                    }
                    for (String ca : correct) {
                        if (ca != null && ua.trim().equalsIgnoreCase(ca.trim())) {
                            return true;
                        }
                    }
                }
                return false;
            default: // single / judge / code-reading
                return correct.get(0).equals(userAnswer.get(0));
        }
    }

    /**
     * 代码补全判题：读取 judge_rules（{required:[...], forbidden:[...]}）。
     * <p>匹配前去除用户代码与规则串中的全部空白，再做大小写敏感的子串匹配，
     * 以容忍换行、空格等排版差异。required 全部出现且 forbidden 全部不出现则判对；
     * 未配置规则时回退为「与参考答案（answer[0]）去空白后精确相等」。</p>
     */
    private boolean judgeCodeCompletion(Question q, List<String> userAnswer) {
        String code = stripWhitespace(userAnswer.get(0));
        if (code.isEmpty()) {
            return false;
        }
        Map<String, Object> rules = q.getJudgeRules();
        if (rules == null) {
            List<String> correct = q.getAnswer();
            if (correct == null || correct.isEmpty()) {
                return false;
            }
            return stripWhitespace(correct.get(0)).equals(code);
        }
        if (rules.get("required") instanceof List<?> required) {
            for (Object r : required) {
                if (r != null && !code.contains(stripWhitespace(String.valueOf(r)))) {
                    return false;
                }
            }
        }
        if (rules.get("forbidden") instanceof List<?> forbidden) {
            for (Object f : forbidden) {
                if (f != null && code.contains(stripWhitespace(String.valueOf(f)))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** 去除所有空白字符（空格/制表符/换行），用于代码归一化比较 */
    private String stripWhitespace(String s) {
        return s == null ? "" : s.replaceAll("\\s+", "");
    }
}
