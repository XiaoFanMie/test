package com.example.test.common.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.test.common.exception.BusinessException;
import com.example.test.common.exception.ErrorCode;
import com.example.test.common.model.ApiResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 全局异常处理器单元测试：验证业务、参数、系统异常三类分发。
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("业务异常应返回对应错误码与消息")
    void handleBusinessException_returnsBusinessCode() {
        BusinessException exception = new BusinessException(ErrorCode.DATA_NOT_FOUND);
        ApiResponse<Void> response = handler.handleBusinessException(exception);
        assertEquals(ErrorCode.DATA_NOT_FOUND.getCode(), response.getCode());
        assertEquals(ErrorCode.DATA_NOT_FOUND.getMessage(), response.getMessage());
    }

    @Test
    @DisplayName("参数异常应映射为统一参数错误")
    void handleParamException_returnsParamCode() {
        ApiResponse<Void> response = handler.handleParamException(new IllegalArgumentException("bad"));
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), response.getCode());
        assertEquals(ErrorCode.PARAM_INVALID.getMessage(), response.getMessage());
    }

    @Test
    @DisplayName("未知异常应映射为系统异常")
    void handleException_returnsSystemCode() {
        ApiResponse<Void> response = handler.handleException(new RuntimeException("oops"));
        assertEquals(ErrorCode.SYSTEM_ERROR.getCode(), response.getCode());
        assertEquals(ErrorCode.SYSTEM_ERROR.getMessage(), response.getMessage());
    }
}
