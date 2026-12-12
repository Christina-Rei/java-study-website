package com.zhixue.common;

/**
 * 业务异常：Service 层抛出，由 {@link GlobalExceptionHandler} 统一转换为返回结构。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
