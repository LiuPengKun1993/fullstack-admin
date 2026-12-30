package com.example.orderservice.dto;

import java.math.BigDecimal;

/**
 * 订单看板统计数据。
 */
public record OrderStats(
        long totalOrders,
        long created,
        long paid,
        long shipped,
        long completed,
        long cancelled,
        BigDecimal totalAmount
) {
}
