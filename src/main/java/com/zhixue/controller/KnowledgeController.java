package com.zhixue.controller;

import com.zhixue.common.Result;
import com.zhixue.dto.kb.ChunkVO;
import com.zhixue.dto.kb.HomeVO;
import com.zhixue.dto.kb.KnowledgeDetailVO;
import com.zhixue.dto.kb.KnowledgePointVO;
import com.zhixue.dto.kb.RelatedVO;
import com.zhixue.dto.kb.SearchRequest;
import com.zhixue.dto.kb.SearchResponse;
import com.zhixue.entity.HotSearch;
import com.zhixue.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 知识接口：知识树、详情、关联、检索、片段、首页、热搜（均为匿名可访问）。
 */
@RestController
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping("/api/kb/knowledge-points")
    public Result<List<KnowledgePointVO>> listKnowledgePoints(
            @RequestParam(required = false) String parentId,
            @RequestParam(required = false) Integer level) {
        return Result.ok(knowledgeService.listKnowledgePoints(parentId, level));
    }

    @GetMapping("/api/kb/knowledge-points/{kpId}")
    public Result<KnowledgeDetailVO> getDetail(@PathVariable String kpId) {
        return Result.ok(knowledgeService.getDetail(kpId));
    }

    @GetMapping("/api/kb/knowledge-points/{kpId}/related")
    public Result<RelatedVO> getRelated(@PathVariable String kpId) {
        return Result.ok(knowledgeService.getRelated(kpId));
    }

    @PostMapping("/api/kb/search")
    public Result<SearchResponse> search(@Valid @RequestBody SearchRequest req) {
        return Result.ok(knowledgeService.search(req));
    }

    @GetMapping("/api/kb/chunks/{chunkId}")
    public Result<ChunkVO> getChunk(@PathVariable String chunkId) {
        return Result.ok(knowledgeService.getChunk(chunkId));
    }

    @GetMapping("/api/home")
    public Result<HomeVO> getHome() {
        return Result.ok(knowledgeService.getHome());
    }

    @GetMapping("/api/kb/hot-searches")
    public Result<List<HotSearch>> hotSearches() {
        return Result.ok(knowledgeService.hotSearches());
    }
}
