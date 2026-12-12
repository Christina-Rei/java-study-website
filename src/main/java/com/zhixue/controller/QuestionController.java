package com.zhixue.controller;

import com.zhixue.common.PageResult;
import com.zhixue.common.Result;
import com.zhixue.dto.question.QuestionSubmitRequest;
import com.zhixue.dto.question.QuestionVO;
import com.zhixue.dto.question.SubmitResultVO;
import com.zhixue.dto.question.WrongQuestionVO;
import com.zhixue.security.UserContext;
import com.zhixue.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 题库接口：题目列表/详情（匿名）、提交判定与错题本（需登录）。
 */
@RestController
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/api/kb/questions")
    public Result<PageResult<QuestionVO>> listQuestions(
            @RequestParam(required = false) String kpId,
            @RequestParam(required = false) String groupId,
            @RequestParam(required = false) String moduleId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(questionService.listQuestions(kpId, groupId, moduleId, type, difficulty, page, size));
    }

    @GetMapping("/api/kb/questions/{questionId}")
    public Result<QuestionVO> getQuestion(@PathVariable String questionId) {
        return Result.ok(questionService.getQuestion(questionId));
    }

    @PostMapping("/api/questions/{questionId}/submit")
    public Result<SubmitResultVO> submit(@PathVariable String questionId,
                                         @Valid @RequestBody QuestionSubmitRequest req) {
        return Result.ok(questionService.submit(UserContext.require(), questionId, req));
    }

    @GetMapping("/api/users/me/wrong-questions")
    public Result<PageResult<WrongQuestionVO>> listWrongQuestions(
            @RequestParam(required = false) Integer resolved,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(questionService.listWrongQuestions(UserContext.require(), resolved, page, size));
    }

    @PostMapping("/api/users/me/wrong-questions/{questionId}")
    public Result<Void> addWrongQuestion(@PathVariable String questionId) {
        questionService.addWrongQuestion(UserContext.require(), questionId);
        return Result.ok();
    }

    @DeleteMapping("/api/users/me/wrong-questions/{questionId}")
    public Result<Void> removeWrongQuestion(@PathVariable String questionId) {
        questionService.removeWrongQuestion(UserContext.require(), questionId);
        return Result.ok();
    }
}
