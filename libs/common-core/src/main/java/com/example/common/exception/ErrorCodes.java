package com.example.common.exception;

/**
 * 统一业务错误码。
 */
public final class ErrorCodes {

    public static final int SUCCESS = 0;
    public static final int BAD_REQUEST = 40001;
    public static final int UNAUTHORIZED = 40101;
    public static final int FORBIDDEN = 40301;
    public static final int NOT_FOUND = 40401;
    public static final int METHOD_NOT_ALLOWED = 40501;
    public static final int CONFLICT = 40901;
    public static final int INTERNAL_ERROR = 50001;

    private ErrorCodes() {
    }
}
