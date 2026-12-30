package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderEntity;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 对外返回的订单信息。
 */
public record OrderView(
        Long id,
        String orderNo,
        Long userId,
        String productName,
        BigDecimal amount,
        String status,
        Instant createdAt,
        Instant updatedAt
) {

    public static OrderView from(OrderEntity entity) {
        return new OrderView(
                entity.getId(),
                entity.getOrderNo(),
                entity.getUserId(),
                entity.getProductName(),
                entity.getAmount(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
