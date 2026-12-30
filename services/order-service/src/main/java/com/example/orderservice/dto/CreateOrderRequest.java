package com.example.orderservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 创建订单请求参数。userId 可选，不传时使用当前登录用户。
 */
public record CreateOrderRequest(
        @Positive(message = "userId 必须大于 0")
        Long userId,

        @NotBlank(message = "productName 不能为空")
        @Size(max = 100, message = "productName 长度不能超过 100")
        String productName,

        @NotNull(message = "amount 不能为空")
        @DecimalMin(value = "0.01", message = "amount 必须大于 0")
        @Digits(integer = 10, fraction = 2, message = "amount 最多 10 位整数、2 位小数")
        BigDecimal amount
) {
}
