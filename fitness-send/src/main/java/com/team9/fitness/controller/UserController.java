package com.team9.fitness.controller;

import com.team9.fitness.dto.SignInDTO;
import com.team9.fitness.dto.SignUpDTO;
import com.team9.fitness.service.ZRDDSSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = { "*" }, allowCredentials = "false")
@Slf4j
public class UserController {

        @Autowired
        private ZRDDSSendService zrddsSendService;

        /**
         * 用户登录
         */
        @PostMapping("/signIn")
        public CompletableFuture<ResponseEntity<Map<String, Object>>> signIn(
                        @RequestBody SignInDTO signInDTO) {

                log.info("用户登录请求: username={}", signInDTO.getUsername());

                return zrddsSendService.sendUserLoginRequest(signInDTO.getUsername(), signInDTO.getPassword())
                                .thenApply(response -> {
                                        Map<String, Object> result = new HashMap<>();
                                        if (response.getSuccess()) {
                                                result.put("success", true);
                                                result.put("message", "登录成功");
                                                result.put("data", response.getData());
                                                log.info("用户登录成功: username={}", signInDTO.getUsername());
                                        } else {
                                                result.put("success", false);
                                                result.put("message",
                                                                response.getMessage() != null ? response.getMessage()
                                                                                : "登录失败");
                                                log.warn("用户登录失败: username={}, error={}", signInDTO.getUsername(),
                                                                response.getError());
                                        }
                                        return ResponseEntity.ok(result);
                                })
                                .exceptionally(throwable -> {
                                        log.error("用户登录异常: username={}", signInDTO.getUsername(), throwable);
                                        Map<String, Object> result = new HashMap<>();
                                        result.put("success", false);
                                        result.put("message", "登录服务异常，请稍后重试");
                                        return ResponseEntity.ok(result);
                                });
        }

        /**
         * 用户注册
         */
        @PostMapping("/signUp")
        public CompletableFuture<ResponseEntity<Map<String, Object>>> signUp(
                        @RequestBody SignUpDTO signUpDTO) {

                log.info("用户注册请求: username={}, email={}", signUpDTO.getUsername(), signUpDTO.getEmail());

                return zrddsSendService
                                .sendUserRegisterRequest(signUpDTO.getUsername(), signUpDTO.getPassword(),
                                                signUpDTO.getEmail())
                                .thenApply(response -> {
                                        Map<String, Object> result = new HashMap<>();
                                        if (response.getSuccess()) {
                                                result.put("success", true);
                                                result.put("message", "注册成功");
                                                result.put("data", response.getData());
                                                log.info("用户注册成功: username={}", signUpDTO.getUsername());
                                        } else {
                                                result.put("success", false);
                                                result.put("message",
                                                                response.getMessage() != null ? response.getMessage()
                                                                                : "注册失败");
                                                log.warn("用户注册失败: username={}, error={}", signUpDTO.getUsername(),
                                                                response.getError());
                                        }
                                        return ResponseEntity.ok(result);
                                })
                                .exceptionally(throwable -> {
                                        log.error("用户注册异常: username={}", signUpDTO.getUsername(), throwable);
                                        Map<String, Object> result = new HashMap<>();
                                        result.put("success", false);
                                        result.put("message", "注册服务异常，请稍后重试");
                                        return ResponseEntity.ok(result);
                                });
        }
}
