package com.kisssheep.backend.common.exception;

/**
 * 业务异常，可携带 HTTP 状态码
 */
public class BadRequestException extends RuntimeException {
    private int httpCode = 400;

    public BadRequestException(String message, int httpCode) {
        super(message);
        this.httpCode = httpCode;
    }

    public BadRequestException(String message) {
        super(message);
    }

    public int getHttpCode() {
        return httpCode;
    }
}
