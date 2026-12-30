package com.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 更新订单状态请求参数。
 */
public record UpdateOrderStatusRequest(
        @NotBlank(message = "status 不能为空")
        String status
) {
}
