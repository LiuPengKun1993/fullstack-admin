package com.example.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 创建用户请求参数，仅管理员可调用。
 */
public record CreateUserRequest(
        @NotBlank(message = "username 不能为空")
        @Pattern(regexp = "^[a-zA-Z0-9_]{3,50}$", message = "username 只能包含字母、数字、下划线，长度 3-50")
        String username,

        @NotBlank(message = "password 不能为空")
        @Size(min = 6, max = 100, message = "password 长度必须为 6-100")
        String password,

        @NotBlank(message = "nickname 不能为空")
        @Size(max = 50, message = "nickname 长度不能超过 50")
        String nickname,

        @NotBlank(message = "email 不能为空")
        @Email(message = "email 格式不正确")
        @Size(max = 100, message = "email 长度不能超过 100")
        String email,

        String role
) {
}
