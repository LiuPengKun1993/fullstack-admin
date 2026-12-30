package com.example.orderservice.service;

import com.example.orderservice.dto.OrderView;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

/**
 * 订单详情 Redis 缓存（Cache-Aside 模式）。
 *
 * Redis 只是加速层：读失败或 Redis 不可用时自动回退数据库，
 * 写操作后删除缓存，避免脏数据。
 */
@Service
public class OrderCacheService {

    private static final Logger log = LoggerFactory.getLogger(OrderCacheService.class);
    private static final String KEY_PREFIX = "order:detail:";
    private static final Duration TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    public OrderCacheService(StringRedisTemplate redisTemplate,
                             ObjectMapper objectMapper,
                             @Value("${app.cache.redis-enabled:true}") boolean enabled) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
    }

    public Optional<OrderView> get(Long id) {
        if (!enabled) {
            return Optional.empty();
        }
        try {
            String json = redisTemplate.opsForValue().get(KEY_PREFIX + id);
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, OrderView.class));
        } catch (Exception e) {
            log.warn("读取订单缓存失败，回退数据库: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public void put(OrderView order) {
        if (!enabled) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(
                    KEY_PREFIX + order.id(),
                    objectMapper.writeValueAsString(order),
                    TTL
            );
        } catch (Exception e) {
            log.warn("写入订单缓存失败，不影响主流程: {}", e.getMessage());
        }
    }

    public void evict(Long id) {
        if (!enabled) {
            return;
        }
        try {
            redisTemplate.delete(KEY_PREFIX + id);
        } catch (Exception e) {
            log.warn("删除订单缓存失败: {}", e.getMessage());
        }
    }
}
