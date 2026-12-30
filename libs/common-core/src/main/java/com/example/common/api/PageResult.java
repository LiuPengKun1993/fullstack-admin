package com.example.common.api;

import java.util.List;

/**
 * 统一分页响应：items 为当前页数据，page 从 0 开始。
 */
public record PageResult<T>(
        List<T> items,
        int page,
        int size,
        long total,
        int totalPages
) {

    public static <T> PageResult<T> of(List<T> items, int page, int size, long total) {
        int totalPages = size <= 0 ? 0 : (int) ((total + size - 1) / size);
        return new PageResult<>(items, page, size, total, totalPages);
    }
}
