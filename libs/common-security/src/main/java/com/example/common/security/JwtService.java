package com.example.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 生成与校验工具。
 *
 * 所有业务服务共享同一个 app.jwt.secret，因此用户服务签发的 token
 * 可以被订单服务直接校验，无需再回查用户服务。
 */
public class JwtService {

    private final SecretKey key;
    private final long expirationSeconds;

    public JwtService(JwtProperties properties) {
        String secret = properties.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("app.jwt.secret 至少需要 32 字节");
        }
        if (properties.getExpirationSeconds() <= 0) {
            throw new IllegalArgumentException("app.jwt.expiration-seconds 必须大于 0");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = properties.getExpirationSeconds();
    }

    public String generateToken(Long userId, String username, String role) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationSeconds);
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
    }

    /**
     * 解析并校验签名、过期时间，失败时抛出 JwtException。
     */
    public JwtPrincipal parseToken(String token) throws JwtException {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        String role = claims.get("role", String.class);
        if (username == null || role == null) {
            throw new JwtException("token 缺少必要字段");
        }
        return new JwtPrincipal(
                new AuthenticatedUser(userId, username, role),
                claims.getId(),
                claims.getExpiration().toInstant()
        );
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
