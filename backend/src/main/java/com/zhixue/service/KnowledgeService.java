package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import com.zhixue.dto.CodeBlockVO;
import com.zhixue.dto.SourceRefVO;
import com.zhixue.dto.kb.ChunkVO;
import com.zhixue.dto.kb.HomeVO;
import com.zhixue.dto.kb.KnowledgeContentVO;
import com.zhixue.dto.kb.KnowledgeDetailVO;
import com.zhixue.dto.kb.KnowledgeNodeVO;
import com.zhixue.dto.kb.KnowledgePointVO;
import com.zhixue.dto.kb.RelatedVO;
import com.zhixue.dto.kb.SearchHit;
import com.zhixue.dto.kb.SearchRequest;
import com.zhixue.dto.kb.SearchResponse;
import com.zhixue.entity.Chunk;
import com.zhixue.entity.ChunkKp;
import com.zhixue.entity.HotSearch;
import com.zhixue.entity.KnowledgeContent;
import com.zhixue.entity.KnowledgePoint;
import com.zhixue.entity.LearningProgress;
import com.zhixue.entity.Question;
import com.zhixue.entity.QuestionKp;
import com.zhixue.mapper.ChunkKpMapper;
import com.zhixue.mapper.ChunkMapper;
import com.zhixue.mapper.HotSearchMapper;
import com.zhixue.mapper.KnowledgeContentMapper;
import com.zhixue.mapper.KnowledgePointMapper;
import com.zhixue.mapper.LearningProgressMapper;
import com.zhixue.mapper.QuestionKpMapper;
import com.zhixue.mapper.QuestionMapper;
import com.zhixue.security.UserContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 知识服务：知识树、知识点详情、关联知识、知识检索、片段详情、首页聚合、热搜。
 */
@Service
public class KnowledgeService {

    private final KnowledgePointMapper knowledgePointMapper;
    private final KnowledgeContentMapper knowledgeContentMapper;
    private final ChunkMapper chunkMapper;
    private final ChunkKpMapper chunkKpMapper;
    private final QuestionMapper questionMapper;
    private final QuestionKpMapper questionKpMapper;
    private final LearningProgressMapper learningProgressMapper;
    private final HotSearchMapper hotSearchMapper;

    @Value("${zhixue.kb.version:0.1.0}")
    private String kbVersion;

    public KnowledgeService(KnowledgePointMapper knowledgePointMapper,
                            KnowledgeContentMapper knowledgeContentMapper,
                            ChunkMapper chunkMapper,
                            ChunkKpMapper chunkKpMapper,
                            QuestionMapper questionMapper,
                            QuestionKpMapper questionKpMapper,
                            LearningProgressMapper learningProgressMapper,
                            HotSearchMapper hotSearchMapper) {
        this.knowledgePointMapper = knowledgePointMapper;
        this.knowledgeContentMapper = knowledgeContentMapper;
        this.chunkMapper = chunkMapper;
        this.chunkKpMapper = chunkKpMapper;
        this.questionMapper = questionMapper;
        this.questionKpMapper = questionKpMapper;
        this.learningProgressMapper = learningProgressMapper;
        this.hotSearchMapper = hotSearchMapper;
    }

    /** 知识树：按 parentId / level 过滤，按 sortOrder 排序 */
    public List<KnowledgePointVO> listKnowledgePoints(String parentId, Integer level) {
        LambdaQueryWrapper<KnowledgePoint> w = new LambdaQueryWrapper<>();
        w.eq(KnowledgePoint::getStatus, 1);
        if (parentId != null && !parentId.isBlank()) {
            w.eq(KnowledgePoint::getParentId, parentId);
        }
        if (level != null) {
            w.eq(KnowledgePoint::getLevel, level);
        }
        w.orderByAsc(KnowledgePoint::getSortOrder);
        return knowledgePointMapper.selectList(w).stream().map(this::toPointVO).collect(Collectors.toList());
    }

    /** 知识点详情（含讲解正文与题目数） */
    public KnowledgeDetailVO getDetail(String kpId) {
        KnowledgePoint kp = requireKnowledgePoint(kpId);
        KnowledgeDetailVO vo = new KnowledgeDetailVO();
        vo.setKpId(kp.getKpId());
        vo.setTitle(kp.getTitle());
        vo.setLevel(kp.getLevel());
        vo.setParentId(kp.getParentId());
        vo.setSortOrder(kp.getSortOrder());
        vo.setSummary(kp.getSummary());
        vo.setDifficulty(kp.getDifficulty());
        vo.setKeywords(kp.getKeywords());
        vo.setPrerequisites(kp.getPrerequisites());
        vo.setRelated(kp.getRelated());
        vo.setCommonMistakes(kp.getCommonMistakes());

        KnowledgeContent content = knowledgeContentMapper.selectById(kpId);
        if (content != null) {
            KnowledgeContentVO cv = new KnowledgeContentVO();
            cv.setOverview(content.getOverview());
            cv.setCoreConcepts(content.getCoreConcepts());
            cv.setSyntaxRules(content.getSyntaxRules());
            cv.setAppNotes(content.getAppNotes());
            cv.setCode(content.getCode());
            cv.setOutput(content.getOutput());
            cv.setExampleQuestion(content.getExampleQuestion());
            cv.setExampleAnswer(content.getExampleAnswer());
            cv.setExampleAnalysis(content.getExampleAnalysis());
            vo.setContent(cv);
        }

        Long count = questionKpMapper.selectCount(new LambdaQueryWrapper<QuestionKp>().eq(QuestionKp::getKpId, kpId));
        vo.setQuestionCount(count == null ? 0 : count);
        return vo;
    }

    /** 关联知识（前置 + 相关） */
    public RelatedVO getRelated(String kpId) {
        KnowledgePoint kp = requireKnowledgePoint(kpId);
        RelatedVO vo = new RelatedVO();
        vo.setKpId(kpId);
        vo.setPrerequisites(toNodes(kp.getPrerequisites()));
        vo.setRelated(toNodes(kp.getRelated()));
        return vo;
    }

    /** 知识检索（关键词 + 过滤，格式沿用检索接口契约 v1.0） */
    public SearchResponse search(SearchRequest req) {
        long start = System.currentTimeMillis();

        List<Chunk> chunks = chunkMapper.selectList(new LambdaQueryWrapper<Chunk>().eq(Chunk::getStatus, "active"));
        Map<String, List<String>> kpMap = chunkKpMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(ChunkKp::getChunkId,
                        Collectors.mapping(ChunkKp::getKpId, Collectors.toList())));

        List<SearchHit> hits = new ArrayList<>();
        for (Chunk c : chunks) {
            List<String> kpIds = kpMap.getOrDefault(c.getChunkId(), List.of());
            if (!passFilter(c, kpIds, req.getFilters())) {
                continue;
            }
            double score = score(c, req.getQuery());
            if (score <= 0) {
                continue;
            }
            SearchHit hit = new SearchHit();
            hit.setChunkId(c.getChunkId());
            hit.setTitle(c.getTitle());
            hit.setText(c.getText());
            if (c.getCode() != null) {
                CodeBlockVO cb = new CodeBlockVO();
                cb.setLanguage(c.getCodeLanguage());
                cb.setCode(c.getCode());
                cb.setExpectedOutput(c.getCodeExpectedOutput());
                hit.setCode(cb);
            }
            hit.setScore(round2(score));
            hit.setKpIds(kpIds);
            hit.setType(c.getType());
            hit.setDifficulty(c.getDifficulty());
            hit.setSource(toSource(c));
            hits.add(hit);
        }

        hits.sort(Comparator.comparingDouble(SearchHit::getScore).reversed());
        int topK = req.getTopK() == null ? 5 : Math.max(1, req.getTopK());
        if (hits.size() > topK) {
            hits = new ArrayList<>(hits.subList(0, topK));
        }

        SearchResponse resp = new SearchResponse();
        resp.setKbVersion(kbVersion);
        resp.setQuery(req.getQuery());
        resp.setElapsedMs(System.currentTimeMillis() - start);
        resp.setHits(hits);
        return resp;
    }

    /** 知识片段详情 */
    public ChunkVO getChunk(String chunkId) {
        Chunk c = chunkMapper.selectById(chunkId);
        if (c == null || !"active".equals(c.getStatus())) {
            throw new BizException(ErrorCode.CHUNK_NOT_FOUND);
        }
        ChunkVO vo = new ChunkVO();
        vo.setChunkId(c.getChunkId());
        vo.setKbVersion(c.getKbVersion());
        vo.setTitle(c.getTitle());
        vo.setType(c.getType());
        vo.setDifficulty(c.getDifficulty());
        vo.setText(c.getText());
        if (c.getCode() != null) {
            CodeBlockVO cb = new CodeBlockVO();
            cb.setLanguage(c.getCodeLanguage());
            cb.setCode(c.getCode());
            cb.setExpectedOutput(c.getCodeExpectedOutput());
            vo.setCode(cb);
        }
        vo.setKpIds(chunkKpMapper.selectList(new LambdaQueryWrapper<ChunkKp>().eq(ChunkKp::getChunkId, chunkId))
                .stream().map(ChunkKp::getKpId).collect(Collectors.toList()));
        vo.setKeywords(c.getKeywords());
        vo.setMinJdk(c.getMinJdk());
        vo.setSource(toSource(c));
        return vo;
    }

    /** 首页聚合 */
    public HomeVO getHome() {
        HomeVO home = new HomeVO();
        HomeVO.Welcome welcome = new HomeVO.Welcome();
        welcome.setTitle("java智学");
        welcome.setSubtitle("Java 异常体系与异常处理交互式学习平台");
        home.setWelcome(welcome);

        List<KnowledgePoint> modules = knowledgePointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getLevel, 1)
                .eq(KnowledgePoint::getStatus, 1)
                .orderByAsc(KnowledgePoint::getSortOrder));
        List<HomeVO.CategoryVO> categories = new ArrayList<>();
        for (KnowledgePoint m : modules) {
            HomeVO.CategoryVO cv = new HomeVO.CategoryVO();
            cv.setKpId(m.getKpId());
            cv.setTitle(m.getTitle());
            cv.setDesc(m.getSummary() == null ? "" : m.getSummary());
            Long groupCount = knowledgePointMapper.selectCount(new LambdaQueryWrapper<KnowledgePoint>()
                    .eq(KnowledgePoint::getParentId, m.getKpId()));
            Long leafCount = knowledgePointMapper.selectCount(new LambdaQueryWrapper<KnowledgePoint>()
                    .eq(KnowledgePoint::getLevel, 3)
                    .eq(KnowledgePoint::getStatus, 1)
                    .likeRight(KnowledgePoint::getKpId, m.getKpId() + "-"));
            cv.setGroupCount(groupCount == null ? 0 : groupCount.intValue());
            cv.setLeafCount(leafCount == null ? 0 : leafCount.intValue());
            cv.setHighlight("EX-01".equals(m.getKpId()));
            categories.add(cv);
        }
        home.setCategories(categories);

        Long userId = UserContext.get();
        if (userId != null) {
            LearningProgress latest = learningProgressMapper.selectOne(new LambdaQueryWrapper<LearningProgress>()
                    .eq(LearningProgress::getUserId, userId)
                    .orderByDesc(LearningProgress::getLastViewedAt)
                    .last("LIMIT 1"));
            if (latest != null) {
                HomeVO.ContinueLearning cl = new HomeVO.ContinueLearning();
                cl.setKpId(latest.getKpId());
                KnowledgePoint kp = knowledgePointMapper.selectById(latest.getKpId());
                cl.setTitle(kp == null ? "" : kp.getTitle());
                cl.setLastViewedAt(latest.getLastViewedAt());
                home.setContinueLearning(cl);
            }
        }

        List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getStatus, 1)
                .orderByAsc(Question::getDifficulty)
                .last("LIMIT 3"));
        List<HomeVO.RecommendQuestion> recs = new ArrayList<>();
        for (Question q : questions) {
            HomeVO.RecommendQuestion rq = new HomeVO.RecommendQuestion();
            rq.setQuestionId(q.getQuestionId());
            rq.setStem(q.getStem());
            rq.setDifficulty(q.getDifficulty());
            rq.setType(q.getType());
            List<QuestionKp> qks = questionKpMapper.selectList(new LambdaQueryWrapper<QuestionKp>()
                    .eq(QuestionKp::getQuestionId, q.getQuestionId()));
            if (!qks.isEmpty()) {
                String kpId = qks.get(0).getKpId();
                rq.setKpId(kpId);
                KnowledgePoint kp = knowledgePointMapper.selectById(kpId);
                rq.setKpTitle(kp == null ? "" : kp.getTitle());
            }
            recs.add(rq);
        }
        home.setRecommendedQuestions(recs);
        return home;
    }

    /** 热门搜索词 */
    public List<HotSearch> hotSearches() {
        return hotSearchMapper.selectList(new LambdaQueryWrapper<HotSearch>()
                .orderByDesc(HotSearch::getCount)
                .last("LIMIT 10"));
    }

    // ---------- 私有辅助 ----------

    private KnowledgePoint requireKnowledgePoint(String kpId) {
        KnowledgePoint kp = knowledgePointMapper.selectById(kpId);
        if (kp == null || (kp.getStatus() != null && kp.getStatus() == 0)) {
            throw new BizException(ErrorCode.KP_NOT_FOUND);
        }
        return kp;
    }

    private KnowledgePointVO toPointVO(KnowledgePoint kp) {
        KnowledgePointVO vo = new KnowledgePointVO();
        vo.setKpId(kp.getKpId());
        vo.setTitle(kp.getTitle());
        vo.setLevel(kp.getLevel());
        vo.setParentId(kp.getParentId());
        vo.setSortOrder(kp.getSortOrder());
        vo.setSummary(kp.getSummary());
        vo.setDifficulty(kp.getDifficulty());
        vo.setKeywords(kp.getKeywords());
        return vo;
    }

    private List<KnowledgeNodeVO> toNodes(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<KnowledgeNodeVO> nodes = new ArrayList<>();
        for (String id : ids) {
            KnowledgePoint kp = knowledgePointMapper.selectById(id);
            if (kp == null) {
                continue;
            }
            KnowledgeNodeVO node = new KnowledgeNodeVO();
            node.setKpId(kp.getKpId());
            node.setTitle(kp.getTitle());
            node.setLevel(kp.getLevel());
            nodes.add(node);
        }
        return nodes;
    }

    private boolean passFilter(Chunk c, List<String> kpIds, SearchRequest.Filters f) {
        if (f == null) {
            return true;
        }
        if (f.getKpIds() != null && !f.getKpIds().isEmpty()) {
            boolean match = kpIds.stream().anyMatch(f.getKpIds()::contains);
            if (!match) {
                return false;
            }
        }
        if (f.getTypes() != null && !f.getTypes().isEmpty()
                && (c.getType() == null || !f.getTypes().contains(c.getType()))) {
            return false;
        }
        if (f.getDifficultyMax() != null && c.getDifficulty() != null
                && c.getDifficulty() > f.getDifficultyMax()) {
            return false;
        }
        if (f.getMinJdk() != null && c.getMinJdk() != null && c.getMinJdk() < f.getMinJdk()) {
            return false;
        }
        return true;
    }

    /** 简单关键词相关性打分（0~1），课程阶段用关键词检索，后续可换向量检索 */
    private double score(Chunk c, String query) {
        String q = query.toLowerCase();
        String title = c.getTitle() == null ? "" : c.getTitle().toLowerCase();
        String text = c.getText() == null ? "" : c.getText().toLowerCase();
        double s = 0;
        if (title.contains(q)) {
            s += 0.5;
        }
        if (text.contains(q)) {
            s += 0.3;
        }
        for (String token : q.split("[\\s,，。？！;；、]+")) {
            if (token.isBlank()) {
                continue;
            }
            if (title.contains(token)) {
                s += 0.3;
            } else if (text.contains(token)) {
                s += 0.2;
            }
        }
        if (c.getKeywords() != null) {
            for (String kw : c.getKeywords()) {
                if (kw == null) {
                    continue;
                }
                String k = kw.toLowerCase();
                if (q.contains(k) || k.contains(q) || title.contains(k)) {
                    s += 0.2;
                    break;
                }
            }
        }
        return Math.min(s, 1.0);
    }

    private SourceRefVO toSource(Chunk c) {
        SourceRefVO src = new SourceRefVO();
        src.setId(c.getSourceId());
        src.setTitle(c.getSourceTitle());
        src.setUrl(c.getSourceUrl());
        src.setLocator(c.getSourceLocator());
        src.setLicense(c.getSourceLicense());
        return src;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
