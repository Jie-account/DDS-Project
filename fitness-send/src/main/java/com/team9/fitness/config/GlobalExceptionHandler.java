package com.team9.fitness.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理静态资源未找到错误（主要是Chrome DevTools请求）
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResourceFoundException(NoResourceFoundException e) {
        // 对于Chrome DevTools等工具的请求，只记录debug级别日志，不返回错误
        if (e.getResourcePath() != null &&
                (e.getResourcePath().contains(".well-known") ||
                        e.getResourcePath().contains("com.chrome.devtools"))) {
            log.debug("忽略Chrome DevTools等工具的资源请求: {}", e.getResourcePath());

            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "资源不存在");
            response.put("error", "RESOURCE_NOT_FOUND");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // 对于其他静态资源请求，正常记录错误
        log.warn("静态资源未找到: {}", e.getResourcePath());

        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "请求的资源不存在");
        response.put("error", "RESOURCE_NOT_FOUND");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * 处理JSON解析错误
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e) {
        log.error("JSON解析错误", e);

        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "请求数据格式错误，请检查JSON格式");
        response.put("error", "JSON_PARSE_ERROR");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("系统异常", e);

        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "系统内部错误");
        response.put("error", "INTERNAL_ERROR");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
