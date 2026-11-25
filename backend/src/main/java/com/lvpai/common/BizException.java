package com.lvpai.common;

import lombok.Getter;

/** 业务异常：由 GlobalExceptionHandler 转成 4xx + message（需求 5.1） */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
