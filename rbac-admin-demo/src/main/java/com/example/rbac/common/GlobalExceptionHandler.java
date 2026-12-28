package com.example.rbac.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * 【发现问题】如果每个 Controller 都写 try-catch，代码重复且容易漏；
 * 异常直接抛给前端会暴露堆栈信息，也不友好。
 * 【解决】用 @RestControllerAdvice 统一捕获异常，返回统一 JSON。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        return Result.fail(500, e.getMessage());
    }
}
