package com.photospot.common;

/**
 * 业务异常：由 Service 抛出，GlobalExceptionHandler 统一转成 Result。
 */
public class BizException extends RuntimeException {

    private final int code;
    private final int httpStatus;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.httpStatus = errorCode.getHttpStatus();
    }

    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
        this.httpStatus = errorCode.getHttpStatus();
    }

    public int getCode() { return code; }
    public int getHttpStatus() { return httpStatus; }
}
