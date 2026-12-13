package com.zhixue.controller;

import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import com.zhixue.common.Result;
import com.zhixue.dto.kb.KbImportRequest;
import com.zhixue.service.KbImportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 知识库导入接口（管理/联调用，非面向普通用户）。
 *
 * <p>开关与令牌：{@code zhixue.kb.import-enabled} 控制是否开放；
 * 若配置 {@code zhixue.kb.import-token} 非空，则要求请求头 {@code X-Admin-Token} 与之匹配。</p>
 */
@RestController
@RequestMapping("/api/kb")
public class KbImportController {

    private final KbImportService kbImportService;

    @Value("${zhixue.kb.import-enabled:false}")
    private boolean importEnabled;

    @Value("${zhixue.kb.import-token:}")
    private String importToken;

    public KbImportController(KbImportService kbImportService) {
        this.kbImportService = kbImportService;
    }

    @PostMapping("/import")
    public Result<Map<String, Integer>> importData(@RequestBody KbImportRequest req,
                                                   @RequestHeader(value = "X-Admin-Token", required = false) String token) {
        if (!importEnabled) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "知识库导入接口未开放");
        }
        if (importToken != null && !importToken.isBlank() && !importToken.equals(token)) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "导入令牌无效");
        }
        return Result.ok(kbImportService.importData(req));
    }
}
