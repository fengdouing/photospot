package com.photospot.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;

/**
 * JWT 工具：签名用 HMAC-SHA256，payload 只有 sub（用户 id）与过期时间。
 * 密钥来自 app.jwt.secret（环境变量 JWT_SECRET），长度不足 32 字节时做一次 SHA-256。
 */
@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expireSeconds;

    public JwtUtil(@Value("${app.jwt.secret:photospot-dev-secret-key-change-me-32bytes}") String secret,
                   @Value("${app.jwt.expire-seconds:604800}") long expireSeconds) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            try {
                bytes = MessageDigest.getInstance("SHA-256").digest(bytes);
            } catch (Exception e) {
                throw new IllegalStateException("SHA-256 not available", e);
            }
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expireSeconds = expireSeconds;
    }

    public String createToken(Long userId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expireSeconds * 1000))
                .signWith(key)
                .compact();
    }

    /** 解析失败 / 过期 / 签名不对都返回 null（由拦截器决定是否 401） */
    public Long parseUserId(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
            String sub = claims.getSubject();
            return sub == null ? null : Long.valueOf(sub);
        } catch (Exception e) {
            return null;
        }
    }

    public long getExpireSeconds() {
        return expireSeconds;
    }
}
