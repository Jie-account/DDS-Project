package com.team9.fitness.controller;

import com.team9.fitness.entity.CommunityPost;
import com.team9.fitness.service.ZRDDSSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 社区动态管理控制器
 */
@RestController
@RequestMapping("/api/community-posts")
@CrossOrigin(origins = { "*" }, allowCredentials = "false")
@Slf4j
public class CommunityPostController {

    @Autowired
    private ZRDDSSendService zrddsSendService;

    /**
     * 创建帖子
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<Map<String, Object>>> createPost(@RequestBody CommunityPost post) {

        log.info("创建社区帖子请求: userId={}, title={}", post.getUserId(), post.getTitle());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("post", post);

        return zrddsSendService.sendBusinessRequest("COMMUNITY_CREATE_POST", "POST", "/api/community-posts",
                post.getUserId().toString(), requestBody)
                .thenApply(response -> {
                    Map<String, Object> result = new HashMap<>();
                    if (response.getSuccess()) {
                        result.put("success", true);
                        result.put("message", "帖子创建成功");
                        result.put("data", response.getData());
                        log.info("帖子创建成功: userId={}, title={}", post.getUserId(), post.getTitle());
                    } else {
                        result.put("success", false);
                        result.put("message", response.getMessage() != null ? response.getMessage() : "帖子创建失败");
                        log.warn("帖子创建失败: userId={}, title={}, error={}", post.getUserId(), post.getTitle(),
                                response.getError());
                    }
                    return ResponseEntity.ok(result);
                })
                .exceptionally(throwable -> {
                    log.error("帖子创建异常: userId={}, title={}", post.getUserId(), post.getTitle(), throwable);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", false);
                    result.put("message", "帖子创建服务异常，请稍后重试");
                    return ResponseEntity.ok(result);
                });
    }

    /**
     * 获取所有帖子
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<Map<String, Object>>> getAllPosts(
            @RequestParam(required = false) Long currentUserId) {

        log.info("获取所有社区帖子请求: currentUserId={}", currentUserId);

        Map<String, Object> requestBody = new HashMap<>();
        if (currentUserId != null) {
            requestBody.put("currentUserId", currentUserId);
        }

        return zrddsSendService.sendBusinessRequest("COMMUNITY_GET_ALL_POSTS", "GET", "/api/community-posts",
                currentUserId != null ? currentUserId.toString() : null, requestBody)
                .thenApply(response -> {
                    Map<String, Object> result = new HashMap<>();
                    if (response.getSuccess()) {
                        result.put("success", true);
                        result.put("message", "获取帖子成功");
                        result.put("data", response.getData());
                        log.info("获取帖子成功: currentUserId={}", currentUserId);
                    } else {
                        result.put("success", false);
                        result.put("message", response.getMessage() != null ? response.getMessage() : "获取帖子失败");
                        log.warn("获取帖子失败: currentUserId={}, error={}", currentUserId, response.getError());
                    }
                    return ResponseEntity.ok(result);
                })
                .exceptionally(throwable -> {
                    log.error("获取帖子异常: currentUserId={}", currentUserId, throwable);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", false);
                    result.put("message", "获取帖子服务异常，请稍后重试");
                    return ResponseEntity.ok(result);
                });
    }
}
