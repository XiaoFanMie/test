package com.example.test.common.exception;

public enum ErrorCode {
    PARAM_INVALID(40001, "参数错误"),
    DATA_NOT_FOUND(40401, "数据不存在"),
    BUSINESS_ERROR(50001, "业务处理失败"),
    SYSTEM_ERROR(50000, "系统异常");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
