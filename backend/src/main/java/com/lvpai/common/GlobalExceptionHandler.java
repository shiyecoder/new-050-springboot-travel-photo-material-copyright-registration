package com.lvpai.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.servlet.http.HttpServletResponse;

/** 全局异常：业务异常按原状态码返回，其余 500 并记录日志 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public Result<Void> biz(BizException e, HttpServletResponse response) {
        response.setStatus(e.getCode());
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> valid(Exception e, HttpServletResponse response) {
        response.setStatus(400);
        String msg = "参数校验失败";
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException m = (MethodArgumentNotValidException) e;
            if (m.getBindingResult().getFieldError() != null) {
                msg = m.getBindingResult().getFieldError().getDefaultMessage();
            }
        }
        return Result.fail(400, msg);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> tooLarge(HttpServletResponse response) {
        response.setStatus(413);
        return Result.fail(413, "文件超过 20MB 限制");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> other(Exception e, HttpServletResponse response) {
        log.error("未处理异常", e);
        response.setStatus(500);
        return Result.fail(500, "服务异常：" + e.getMessage());
    }
}
