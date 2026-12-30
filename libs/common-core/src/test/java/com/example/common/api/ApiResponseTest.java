package com.example.common.api;

import com.example.common.exception.BusinessException;
import com.example.common.exception.ErrorCodes;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ApiResponseTest {

    @Test
    void successShouldBuildUnifiedEnvelope() {
        ApiResponse<Map<String, String>> response = ApiResponse.success(Map.of("status", "ok"));

        assertEquals(0, response.code());
        assertEquals("success", response.message());
        assertEquals(Map.of("status", "ok"), response.data());
    }

    @Test
    void errorShouldReturnNullData() {
        ApiResponse<Void> response = ApiResponse.error(ErrorCodes.NOT_FOUND, "资源不存在");

        assertEquals(40401, response.code());
        assertEquals("资源不存在", response.message());
        assertNull(response.data());
        assertEquals(40501, ErrorCodes.METHOD_NOT_ALLOWED);
    }

    @Test
    void businessExceptionFactoriesShouldSetHttpStatusAndCode() {
        BusinessException unauthorized = BusinessException.unauthorized("未登录");
        assertEquals(401, unauthorized.getHttpStatus());
        assertEquals(ErrorCodes.UNAUTHORIZED, unauthorized.getCode());

        BusinessException forbidden = BusinessException.forbidden("无权限");
        assertEquals(403, forbidden.getHttpStatus());
        assertEquals(ErrorCodes.FORBIDDEN, forbidden.getCode());

        BusinessException notFound = BusinessException.notFound("订单不存在");
        assertEquals(404, notFound.getHttpStatus());
        assertEquals(ErrorCodes.NOT_FOUND, notFound.getCode());

        BusinessException conflict = BusinessException.conflict("用户名已存在");
        assertEquals(409, conflict.getHttpStatus());
        assertEquals(ErrorCodes.CONFLICT, conflict.getCode());
    }

    @Test
    void pageResultShouldCalculateTotalPages() {
        PageResult<String> page = PageResult.of(List.of("a", "b"), 0, 2, 5);

        assertEquals(2, page.items().size());
        assertEquals(0, page.page());
        assertEquals(5, page.total());
        assertEquals(3, page.totalPages());
    }
}
