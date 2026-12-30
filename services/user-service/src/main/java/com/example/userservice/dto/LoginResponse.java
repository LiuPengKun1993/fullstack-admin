package com.example.userservice.dto;

/**
 * 登录成功响应：JWT + 当前用户信息。
 */
public record LoginResponse(String token, String tokenType, long expiresIn, UserView user) {
}
