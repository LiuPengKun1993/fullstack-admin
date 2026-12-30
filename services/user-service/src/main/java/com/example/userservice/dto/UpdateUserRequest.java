package com.example.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 更新用户请求参数。password 为空表示不修改密码。
 */
public record UpdateUserRequest(
        @NotBlank(message = "nickname 不能为空")
        @Size(max = 50, message = "nickname 长度不能超过 50")
        String nickname,

        @NotBlank(message = "email 不能为空")
        @Email(message = "email 格式不正确")
        @Size(max = 100, message = "email 长度不能超过 100")
        String email,

        String role,

        String status,

        String password
) {
}
