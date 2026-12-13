package com.zhixue.common;

/**
 * 业务错误码枚举（接口设计文档 §2.4）。
 * 0 成功；1xxx 通用/系统；2xxx 用户/认证；3xxx 知识库；4xxx 题库；5xxx AI。
 */
public enum ErrorCode {

    SUCCESS(0, "ok"),
    SYSTEM_ERROR(1000, "系统内部错误"),
    PARAM_INVALID(1001, "参数校验失败"),
    UNAUTHORIZED(1002, "未登录或登录已过期"),
    FORBIDDEN(1003, "无权限"),
    NOT_FOUND(1004, "资源不存在"),
    DUPLICATE_SUBMIT(1005, "重复提交"),
    TOO_MANY_REQUESTS(1006, "请求过于频繁"),

    USERNAME_EXISTS(2001, "用户名已存在"),
    LOGIN_FAILED(2002, "用户名或密码错误"),
    PASSWORD_WRONG(2003, "旧密码错误"),
    ACCOUNT_DISABLED(2004, "账号被禁用"),

    KP_NOT_FOUND(3001, "知识点不存在"),
    CHUNK_NOT_FOUND(3002, "知识片段不存在"),

    QUESTION_NOT_FOUND(4001, "题目不存在"),
    ANSWER_ALREADY_SUBMITTED(4002, "已提交过该题答案"),
    WRONG_QUESTION_NOT_FOUND(4003, "错题记录不存在"),

    AI_SERVICE_UNAVAILABLE(5001, "大模型服务不可用"),
    AI_KNOWLEDGE_MISSING(5002, "知识库无相关内容"),
    AI_TIMEOUT(5003, "AI 请求超时");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
