package com.zhixue.security;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单（内存实现）：退出登录后使已签发 Token 失效。
 * <p>无状态 JWT 本身无法主动失效，这里用内存集合做演示级注销；生产可换 Redis。</p>
 */
@Component
public class TokenBlacklist {

    private final Set<String> tokens = ConcurrentHashMap.newKeySet();

    public void add(String token) {
        tokens.add(token);
    }

    public boolean isBlacklisted(String token) {
        return tokens.contains(token);
    }
}
