package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.dto.kb.KbImportRequest;
import com.zhixue.entity.Chunk;
import com.zhixue.entity.ChunkKp;
import com.zhixue.entity.KnowledgePoint;
import com.zhixue.entity.Question;
import com.zhixue.entity.QuestionChunk;
import com.zhixue.entity.QuestionKp;
import com.zhixue.mapper.ChunkKpMapper;
import com.zhixue.mapper.ChunkMapper;
import com.zhixue.mapper.KnowledgePointMapper;
import com.zhixue.mapper.QuestionChunkMapper;
import com.zhixue.mapper.QuestionKpMapper;
import com.zhixue.mapper.QuestionMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识库导入服务：按种子包格式批量 upsert 知识点 / 片段 / 题目。
 *
 * <p>幂等语义：按主键（kp_id / chunk_id / question_id）存在则更新、不存在则插入；
 * 片段-知识点、题目-知识点、题目-片段三张关联表采用「先删后插」方式重建。
 * 整个导入在一个事务内，任一失败整体回滚。</p>
 */
@Service
public class KbImportService {

    private final KnowledgePointMapper knowledgePointMapper;
    private final ChunkMapper chunkMapper;
    private final ChunkKpMapper chunkKpMapper;
    private final QuestionMapper questionMapper;
    private final QuestionKpMapper questionKpMapper;
    private final QuestionChunkMapper questionChunkMapper;

    @Value("${zhixue.kb.version:0.1.0}")
    private String defaultKbVersion;

    public KbImportService(KnowledgePointMapper knowledgePointMapper,
                           ChunkMapper chunkMapper,
                           ChunkKpMapper chunkKpMapper,
                           QuestionMapper questionMapper,
                           QuestionKpMapper questionKpMapper,
                           QuestionChunkMapper questionChunkMapper) {
        this.knowledgePointMapper = knowledgePointMapper;
        this.chunkMapper = chunkMapper;
        this.chunkKpMapper = chunkKpMapper;
        this.questionMapper = questionMapper;
        this.questionKpMapper = questionKpMapper;
        this.questionChunkMapper = questionChunkMapper;
    }

    @Transactional
    public Map<String, Integer> importData(KbImportRequest req) {
        String batchVersion = (req.getKbVersion() == null || req.getKbVersion().isBlank())
                ? defaultKbVersion : req.getKbVersion();

        int points = 0, chunks = 0, questions = 0;

        // 1) 知识点：按 level 升序，保证父节点先于子节点插入（满足 fk_kp_parent）
        if (req.getKnowledgePoints() != null) {
            List<KbImportRequest.KnowledgePoint> list = new ArrayList<>(req.getKnowledgePoints());
            list.sort(Comparator.comparingInt(p -> p.getLevel() == null ? 0 : p.getLevel()));
            for (KbImportRequest.KnowledgePoint p : list) {
                upsertPoint(p, batchVersion);
                points++;
            }
        }

        // 2) 片段 + 片段-知识点关联
        if (req.getChunks() != null) {
            for (KbImportRequest.Chunk c : req.getChunks()) {
                upsertChunk(c, batchVersion);
                chunks++;
            }
        }

        // 3) 题目 + 题目-知识点/片段关联
        if (req.getQuestions() != null) {
            for (KbImportRequest.Question q : req.getQuestions()) {
                upsertQuestion(q, batchVersion);
                questions++;
            }
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("knowledgePoints", points);
        result.put("chunks", chunks);
        result.put("questions", questions);
        return result;
    }

    private void upsertPoint(KbImportRequest.KnowledgePoint p, String batchVersion) {
        KnowledgePoint kp = new KnowledgePoint();
        kp.setKpId(p.getKpId());
        kp.setTitle(p.getTitle());
        kp.setLevel(p.getLevel());
        kp.setParentId(p.getParentId());
        kp.setSortOrder(p.getOrder());
        kp.setSummary(p.getSummary());
        kp.setKeywords(p.getKeywords());
        kp.setDifficulty(p.getDifficulty());
        kp.setKbVersion(batchVersion);

        KnowledgePoint existing = knowledgePointMapper.selectById(p.getKpId());
        if (existing != null) {
            // 前置/关联/常见错误等字段不在种子包内，更新时保留原值
            kp.setPrerequisites(existing.getPrerequisites());
            kp.setRelated(existing.getRelated());
            kp.setCommonMistakes(existing.getCommonMistakes());
            knowledgePointMapper.updateById(kp);
        } else {
            kp.setStatus(1);
            knowledgePointMapper.insert(kp);
        }
    }

    private void upsertChunk(KbImportRequest.Chunk src, String batchVersion) {
        Chunk c = new Chunk();
        c.setChunkId(src.getChunkId());
        c.setKbVersion(src.getKbVersion() == null || src.getKbVersion().isBlank()
                ? batchVersion : src.getKbVersion());
        c.setTitle(src.getTitle());
        c.setType(src.getType());
        c.setDifficulty(src.getDifficulty());
        c.setText(src.getText());
        if (src.getCode() != null) {
            c.setCodeLanguage(src.getCode().getLanguage());
            c.setCode(src.getCode().getCode());
            c.setCodeExpectedOutput(src.getCode().getExpectedOutput());
        }
        if (src.getSource() != null) {
            c.setSourceId(src.getSource().getId());
            c.setSourceTitle(src.getSource().getTitle());
            c.setSourceUrl(src.getSource().getUrl());
            c.setSourceLocator(src.getSource().getLocator());
            c.setSourceLicense(src.getSource().getLicense());
        }
        c.setKeywords(src.getKeywords());
        c.setMinJdk(src.getMinJdk());
        c.setUpdatedAt(parseDate(src.getUpdatedAt()));

        if (chunkMapper.selectById(src.getChunkId()) != null) {
            chunkMapper.updateById(c);
        } else {
            c.setStatus("active");
            chunkMapper.insert(c);
        }

        rebuildChunkKp(src.getChunkId(), src.getKpIds());
    }

    private void upsertQuestion(KbImportRequest.Question src, String batchVersion) {
        Question q = new Question();
        q.setQuestionId(src.getQuestionId());
        q.setType(src.getType());
        q.setDifficulty(src.getDifficulty());
        q.setStem(src.getStem());
        q.setCode(src.getCode());
        q.setOptions(src.getOptions());
        q.setAnswer(src.getAnswer());
        q.setExplanation(src.getExplanation());
        q.setCommonWrong(src.getCommonWrong());
        q.setScore(src.getScore() == null ? 2 : src.getScore());
        q.setTags(src.getTags());
        q.setKbVersion(batchVersion);

        if (questionMapper.selectById(src.getQuestionId()) != null) {
            questionMapper.updateById(q);
        } else {
            q.setStatus(1);
            questionMapper.insert(q);
        }

        rebuildQuestionKp(src.getQuestionId(), src.getKpIds());
        rebuildQuestionChunk(src.getQuestionId(), src.getSourceChunkIds());
    }

    private void rebuildChunkKp(String chunkId, List<String> kpIds) {
        chunkKpMapper.delete(new LambdaQueryWrapper<ChunkKp>().eq(ChunkKp::getChunkId, chunkId));
        if (kpIds == null) {
            return;
        }
        for (String kpId : kpIds) {
            ChunkKp ck = new ChunkKp();
            ck.setChunkId(chunkId);
            ck.setKpId(kpId);
            chunkKpMapper.insert(ck);
        }
    }

    private void rebuildQuestionKp(String questionId, List<String> kpIds) {
        questionKpMapper.delete(new LambdaQueryWrapper<QuestionKp>().eq(QuestionKp::getQuestionId, questionId));
        if (kpIds == null) {
            return;
        }
        for (String kpId : kpIds) {
            QuestionKp qk = new QuestionKp();
            qk.setQuestionId(questionId);
            qk.setKpId(kpId);
            questionKpMapper.insert(qk);
        }
    }

    private void rebuildQuestionChunk(String questionId, List<String> chunkIds) {
        questionChunkMapper.delete(new LambdaQueryWrapper<QuestionChunk>().eq(QuestionChunk::getQuestionId, questionId));
        if (chunkIds == null) {
            return;
        }
        for (String chunkId : chunkIds) {
            QuestionChunk qc = new QuestionChunk();
            qc.setQuestionId(questionId);
            qc.setChunkId(chunkId);
            questionChunkMapper.insert(qc);
        }
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }
}
