package com.zhixue.security;

import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;

/**
 * 当前登录用户上下文（ThreadLocal）。
 * <p>由 {@link JwtAuthFilter} 解析 Token 后写入；Controller/Service 通过 {@link #require()} 获取并校验登录态。</p>
 */
public final class UserContext {

    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Long userId) {
        HOLDER.set(userId);
    }

    /** 当前用户 ID，未登录返回 null（匿名接口用） */
    public static Long get() {
        return HOLDER.get();
    }

    /** 当前用户 ID，未登录抛 UNAUTHORIZED（受保护接口用） */
    public static Long require() {
        Long userId = HOLDER.get();
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
