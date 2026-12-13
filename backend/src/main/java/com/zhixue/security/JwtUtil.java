package com.zhixue.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 JWT 工具（HMAC-SHA256，JDK 内置实现，不引入额外依赖）。
 * <p>Token 结构：base64url(header).base64url(payload).base64url(签名)，有效期默认 7 天。</p>
 */
@Component
public class JwtUtil {

    private static final long EXPIRE_MILLIS = 7 * 24 * 60 * 60 * 1000L;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String secret;

    public JwtUtil(@Value("${zhixue.jwt.secret:java-zhixue-jwt-secret-please-change-in-prod}") String secret) {
        this.secret = secret;
    }

    public String generateToken(Long userId, String username) {
        long now = System.currentTimeMillis();
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("uid", userId);
        payload.put("username", username);
        payload.put("exp", now + EXPIRE_MILLIS);

        String h = encode(json(header));
        String p = encode(json(payload));
        String signingInput = h + "." + p;
        return signingInput + "." + encode(hmac(signingInput));
    }

    /** 解析并校验 token，返回负载；无效/过期抛 UNAUTHORIZED。 */
    public JwtClaims parse(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        String signingInput = parts[0] + "." + parts[1];
        if (!encode(hmac(signingInput)).equals(parts[2])) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        JwtClaims claims;
        try {
            claims = objectMapper.readValue(Base64.getUrlDecoder().decode(parts[1]), JwtClaims.class);
        } catch (Exception e) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (claims.getExp() == null || claims.getExp() < System.currentTimeMillis()) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return claims;
    }

    private String json(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            throw new IllegalStateException("JWT 序列化失败", e);
        }
    }

    private byte[] hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }

    private String encode(byte[] bytes) {
        return Base64.getUrlEncoder().encodeToString(bytes);
    }

    private String encode(String s) {
        return encode(s.getBytes(StandardCharsets.UTF_8));
    }

    /** JWT 负载 */
    @Data
    public static class JwtClaims {
        private Long uid;
        private String username;
        private Long exp;
    }
}
