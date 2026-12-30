package com.example.orderservice.service;

import com.example.common.api.PageResult;
import com.example.common.exception.BusinessException;
import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.OrderStats;
import com.example.orderservice.dto.OrderView;
import com.example.orderservice.entity.OrderEntity;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单业务逻辑：创建、查询（Redis 缓存）、状态流转、删除、统计。
 */
@Service
public class OrderService {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.CREATED, Set.of(OrderStatus.PAID, OrderStatus.CANCELLED),
            OrderStatus.PAID, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.COMPLETED),
            OrderStatus.COMPLETED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    private final OrderRepository orderRepository;
    private final OrderCacheService orderCacheService;

    public OrderService(OrderRepository orderRepository, OrderCacheService orderCacheService) {
        this.orderRepository = orderRepository;
        this.orderCacheService = orderCacheService;
    }

    @Transactional
    public OrderView create(CreateOrderRequest request, Long currentUserId) {
        Long userId = request.userId() != null ? request.userId() : currentUserId;
        Instant now = Instant.now();
        String tempOrderNo = "TMP-" + UUID.randomUUID().toString().substring(0, 12);
        OrderEntity entity = new OrderEntity(
                tempOrderNo,
                userId,
                request.productName().trim(),
                request.amount(),
                OrderStatus.CREATED.name(),
                now,
                now
        );
        entity = orderRepository.saveAndFlush(entity);
        entity.setOrderNo("ORD-" + String.format("%06d", entity.getId()));
        return OrderView.from(orderRepository.save(entity));
    }

    /**
     * 详情查询不开启数据库事务：缓存命中时不占用数据库连接，
     * 未命中时由 Repository 自身的只读事务完成查询，再回填缓存。
     */
    public OrderView getById(Long id) {
        return orderCacheService.get(id).orElseGet(() -> {
            OrderEntity entity = findOrder(id);
            OrderView view = OrderView.from(entity);
            orderCacheService.put(view);
            return view;
        });
    }

    @Transactional(readOnly = true)
    public PageResult<OrderView> list(String keyword, String status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String normalizedKeyword = normalizeKeyword(keyword);
        String normalizedStatus = normalizeStatusFilter(status);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<OrderEntity> result = orderRepository.search(normalizedKeyword, normalizedStatus, pageable);
        return PageResult.of(
                result.getContent().stream().map(OrderView::from).toList(),
                safePage,
                safeSize,
                result.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public OrderStats stats() {
        OrderRepository.OrderSummary summary = orderRepository.summarize();
        if (summary == null) {
            return new OrderStats(0, 0, 0, 0, 0, 0, BigDecimal.ZERO);
        }
        return new OrderStats(
                summary.getTotalOrders(),
                zeroIfNull(summary.getCreated()),
                zeroIfNull(summary.getPaid()),
                zeroIfNull(summary.getShipped()),
                zeroIfNull(summary.getCompleted()),
                zeroIfNull(summary.getCancelled()),
                summary.getTotalAmount() == null ? BigDecimal.ZERO : summary.getTotalAmount()
        );
    }

    @Transactional
    public OrderView updateStatus(Long id, String targetStatusRaw) {
        OrderStatus targetStatus = parseStatus(targetStatusRaw);
        OrderEntity entity = findOrder(id);
        OrderStatus currentStatus = parseStatus(entity.getStatus());

        if (currentStatus == targetStatus) {
            throw BusinessException.badRequest("订单状态未变化: " + currentStatus);
        }
        if (!ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(targetStatus)) {
            throw BusinessException.badRequest("不允许从 " + currentStatus + " 变更为 " + targetStatus);
        }

        entity.setStatus(targetStatus.name());
        entity.setUpdatedAt(Instant.now());
        OrderView view = OrderView.from(orderRepository.save(entity));
        evictCacheAfterCommit(id);
        return view;
    }

    @Transactional
    public void delete(Long id) {
        OrderEntity entity = findOrder(id);
        orderRepository.delete(entity);
        evictCacheAfterCommit(id);
    }

    /**
     * 事务提交后再删除缓存，避免事务回滚时误删缓存，
     * 也避免并发读在提交前把旧数据重新写回 Redis。
     */
    private void evictCacheAfterCommit(Long id) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    orderCacheService.evict(id);
                }
            });
        } else {
            orderCacheService.evict(id);
        }
    }

    private long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }

    private OrderEntity findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("订单不存在: " + id));
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String trimmed = keyword.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeStatusFilter(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return parseStatus(status).name();
    }

    private OrderStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            throw BusinessException.badRequest("status 不能为空");
        }
        try {
            return OrderStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            String allowed = Arrays.stream(OrderStatus.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw BusinessException.badRequest("status 不合法，可选值: " + allowed);
        }
    }
}
