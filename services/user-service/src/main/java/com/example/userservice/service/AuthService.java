package com.example.userservice.service;

import com.example.userservice.dto.LoginRequest;
import com.example.userservice.dto.LoginResponse;
import com.example.userservice.dto.UserView;
import org.springframework.stereotype.Service;

/**
 * 认证相关的薄封装，便于后续扩展刷新 token、退出登录等能力。
 */
@Service
public class AuthService {

    private final UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public LoginResponse login(LoginRequest request) {
        return userService.login(request);
    }

    public UserView me(Long userId) {
        return userService.me(userId);
    }
}
