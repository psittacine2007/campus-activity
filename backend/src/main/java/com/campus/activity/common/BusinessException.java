package com.campus.activity.common;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final int code;
    private final HttpStatus status;

    public BusinessException(int code, HttpStatus status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public static BusinessException unauthorized() {
        return new BusinessException(401, HttpStatus.UNAUTHORIZED, "未登录");
    }

    public static BusinessException badRequest(String message) {
        return new BusinessException(400, HttpStatus.BAD_REQUEST, message);
    }

public static BusinessException forbidden(String message) {
        return new BusinessException(403, HttpStatus.FORBIDDEN, message);
    }

    public static BusinessException notFound(String message) {
        return new BusinessException(404, HttpStatus.NOT_FOUND, message);
    }

    public int getCode() { return code; }
    public HttpStatus getStatus() { return status; }
}
