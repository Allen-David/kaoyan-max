package com.situ.kaoyanmax.common.exception;

import com.situ.kaoyanmax.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常，Controller 不写 try-catch，统一由 GlobalExceptionHandler 捕获
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BizException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
