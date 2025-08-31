package com.team9.fitness.controller;

import com.team9.fitness.dto.SignInDTO;
import com.team9.fitness.dto.SignUpDTO;
import com.team9.fitness.service.UserService;
import com.team9.fitness.service.ZRDDSDataExchangeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 * 
 * 提供用户注册、登录、查询等核心功能
 * 支持用户名唯一性检查
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private ZRDDSDataExchangeService zrddsDataExchangeService;

    /**
     * 用户登录
     */
    @PostMapping("/signIn")
    public ResponseEntity<Map<String, Object>> signIn(@RequestBody SignInDTO signInDTO) {
        log.info("收到登录请求: username={}", signInDTO != null ? signInDTO.getUsername() : "null");
        Map<String, Object> response = new HashMap<>();

        try {
            // 通过ZRDDS发布登录数据，让ZRDDS执行核心业务逻辑
            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("password", signInDTO.getPassword());
            additionalData.put("loginTime", java.time.LocalDateTime.now().toString());
            additionalData.put("ipAddress", "127.0.0.1"); // 实际项目中应该获取真实IP

            boolean published = zrddsDataExchangeService.publishUserAction("LOGIN", null, signInDTO.getUsername(),
                    additionalData);

            if (published) {
                // 等待ZRDDS处理完成，然后返回结果
                int maxWaitTime = 5000; // 最大等待5秒
                int waitInterval = 100; // 每100ms检查一次
                int totalWaitTime = 0;

                while (totalWaitTime < maxWaitTime) {
                    if (zrddsDataExchangeService.hasProcessingResult("LOGIN", signInDTO.getUsername())) {
                        Object result = zrddsDataExchangeService.getProcessingResult("LOGIN", signInDTO.getUsername());
                        if (result instanceof Map) {
                            return ResponseEntity.ok((Map<String, Object>) result);
                        }
                    }
                    Thread.sleep(waitInterval);
                    totalWaitTime += waitInterval;
                }

                // 超时，返回处理中状态
                response.put("success", true);
                response.put("message", "登录请求已提交，正在处理中");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "登录请求提交失败");
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            log.error("登录处理异常", e);
            response.put("success", false);
            response.put("message", "登录处理失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/signUp")
    public ResponseEntity<Map<String, Object>> signUp(@RequestBody SignUpDTO signUpDTO) {
        log.info("收到注册请求: username={}", signUpDTO != null ? signUpDTO.getUsername() : "null");
        Map<String, Object> response = new HashMap<>();

        try {
            // 通过ZRDDS发布注册数据，让ZRDDS执行核心业务逻辑
            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("password", signUpDTO.getPassword());
            additionalData.put("confirmPassword", signUpDTO.getConfirmPassword());
            additionalData.put("registerTime", java.time.LocalDateTime.now().toString());
            additionalData.put("ipAddress", "127.0.0.1"); // 实际项目中应该获取真实IP

            boolean published = zrddsDataExchangeService.publishUserAction("REGISTER", null, signUpDTO.getUsername(),
                    additionalData);

            if (published) {
                // 等待ZRDDS处理完成，然后返回结果
                response.put("success", true);
                response.put("message", "注册请求已提交，正在处理中");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "注册请求提交失败");
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            log.error("注册处理异常", e);
            response.put("success", false);
            response.put("message", "注册处理失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 根据用户名查找用户
     */
    @GetMapping("/{username}")
    public ResponseEntity<Map<String, Object>> getUserByUsername(@PathVariable String username) {
        log.info("查询用户: username={}", username);
        return userService.getUserByUsername(username);
    }

    /**
     * 检查用户名是否已存在
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<Map<String, Object>> checkUsernameExists(@PathVariable String username) {
        log.info("检查用户名是否存在: username={}", username);
        return userService.getUserByUsername(username);
    }

}
