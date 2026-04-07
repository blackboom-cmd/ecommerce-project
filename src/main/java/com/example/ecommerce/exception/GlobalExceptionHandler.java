package com.example.ecommerce.exception;

import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntime(RuntimeException e) {
        String msg = e.getMessage() != null ? e.getMessage() : "服务器错误";
        return Result.fail(msg);
    }
}
