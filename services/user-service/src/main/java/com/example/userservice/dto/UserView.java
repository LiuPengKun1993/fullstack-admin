package com.example.userservice.dto;

import com.example.userservice.entity.UserEntity;

import java.time.Instant;

/**
 * 对外返回的用户信息，不包含密码哈希。
 */
public record UserView(
        Long id,
        String username,
        String nickname,
        String email,
        String role,
        String status,
        Instant createdAt
) {

    public static UserView from(UserEntity entity) {
        return new UserView(
                entity.getId(),
                entity.getUsername(),
                entity.getNickname(),
                entity.getEmail(),
                entity.getRole(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
