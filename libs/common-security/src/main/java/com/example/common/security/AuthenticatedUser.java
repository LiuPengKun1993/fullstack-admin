package com.example.common.security;

/**
 * 从 JWT 中解析出的当前登录用户信息，可作为 Controller 的 @AuthenticationPrincipal 参数。
 */
public record AuthenticatedUser(Long id, String username, String role) {
}
