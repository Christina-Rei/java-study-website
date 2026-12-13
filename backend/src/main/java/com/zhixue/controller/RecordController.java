package com.zhixue.controller;

import com.zhixue.common.PageResult;
import com.zhixue.common.Result;
import com.zhixue.dto.record.HistoryVO;
import com.zhixue.dto.record.ProgressRequest;
import com.zhixue.dto.record.ProgressVO;
import com.zhixue.dto.record.SummaryVO;
import com.zhixue.entity.vo.MasteryVO;
import com.zhixue.security.UserContext;
import com.zhixue.service.RecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学习记录接口：总览、掌握度、练习历史、进度上报（均需登录）。
 */
@RestController
@RequestMapping("/api/users/me")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping("/records/summary")
    public Result<SummaryVO> getSummary() {
        return Result.ok(recordService.getSummary(UserContext.require()));
    }

    @GetMapping("/records/mastery")
    public Result<List<MasteryVO>> getMastery() {
        return Result.ok(recordService.getMastery(UserContext.require()));
    }

    @GetMapping("/records/history")
    public Result<PageResult<HistoryVO>> getHistory(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(recordService.getHistory(UserContext.require(), page, size));
    }

    @PostMapping("/progress")
    public Result<ProgressVO> reportProgress(@Valid @RequestBody ProgressRequest req) {
        return Result.ok(recordService.reportProgress(UserContext.require(), req));
    }
}
