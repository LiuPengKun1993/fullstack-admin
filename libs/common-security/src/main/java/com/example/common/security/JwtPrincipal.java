package com.example.common.security;

import java.time.Instant;

/**
 * JWT 解析结果：用户信息 + token 元数据。
 */
public record JwtPrincipal(AuthenticatedUser user, String tokenId, Instant expiresAt) {
}
