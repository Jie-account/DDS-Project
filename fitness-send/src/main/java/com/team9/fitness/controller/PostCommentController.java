package com.team9.fitness.controller;

import com.team9.fitness.entity.PostComment;
import com.team9.fitness.service.ZRDDSSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

/**
 * 帖子评论控制器
 */
@RestController
@RequestMapping("/api/post-comments")
@CrossOrigin(origins = { "*" }, allowCredentials = "false")
@Slf4j
public class PostCommentController {

    @Autowired
    private ZRDDSSendService zrddsSendService;

    /**
     * 创建评论
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<Map<String, Object>>> createComment(@RequestBody PostComment comment) {

        log.info("创建帖子评论请求: postId={}, userId={}", comment.getPostId(), comment.getUserId());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("comment", comment);

        return zrddsSendService.sendBusinessRequest("POST_COMMENT_CREATE", "POST", "/api/post-comments",
                comment.getUserId().toString(), requestBody)
                .thenApply(response -> {
                    Map<String, Object> result = new HashMap<>();
                    if (response.getSuccess()) {
                        result.put("success", true);
                        result.put("message", "评论创建成功");
                        result.put("data", response.getData());
                        log.info("评论创建成功: postId={}, userId={}", comment.getPostId(), comment.getUserId());
                    } else {
                        result.put("success", false);
                        result.put("message", response.getMessage() != null ? response.getMessage() : "评论创建失败");
                        log.warn("评论创建失败: postId={}, userId={}, error={}", comment.getPostId(), comment.getUserId(),
                                response.getError());
                    }
                    return ResponseEntity.ok(result);
                })
                .exceptionally(throwable -> {
                    log.error("评论创建异常: postId={}, userId={}", comment.getPostId(), comment.getUserId(), throwable);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", false);
                    result.put("message", "评论创建服务异常，请稍后重试");
                    return ResponseEntity.ok(result);
                });
    }

    /**
     * 根据帖子ID获取评论列表
     */
    @GetMapping("/post/{postId}")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> getCommentsByPostId(@PathVariable Long postId,
            @RequestParam(required = false) Long currentUserId) {

        log.info("获取帖子评论列表请求: postId={}, currentUserId={}", postId, currentUserId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("postId", postId);
        if (currentUserId != null) {
            requestBody.put("currentUserId", currentUserId);
        }

        return zrddsSendService
                .sendBusinessRequest("POST_COMMENT_GET_BY_POST", "GET", "/api/post-comments/post/" + postId,
                        currentUserId != null ? currentUserId.toString() : null, requestBody)
                .thenApply(response -> {
                    Map<String, Object> result = new HashMap<>();
                    if (response.getSuccess()) {
                        result.put("success", true);
                        result.put("message", "获取评论列表成功");
                        result.put("data", response.getData());
                        log.info("获取评论列表成功: postId={}", postId);
                    } else {
                        result.put("success", false);
                        result.put("message", response.getMessage() != null ? response.getMessage() : "获取评论列表失败");
                        log.warn("获取评论列表失败: postId={}, error={}", postId, response.getError());
                    }
                    return ResponseEntity.ok(result);
                })
                .exceptionally(throwable -> {
                    log.error("获取评论列表异常: postId={}", postId, throwable);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", false);
                    result.put("message", "获取评论列表服务异常，请稍后重试");
                    return ResponseEntity.ok(result);
                });
    }

    /**
     * 根据帖子id获取帖子评论总数
     */
    @GetMapping("/post/{postId}/count")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> getCommentCountByPostId(@PathVariable Long postId) {

        log.info("获取帖子评论总数请求: postId={}", postId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("postId", postId);

        return zrddsSendService
                .sendBusinessRequest("POST_COMMENT_GET_COUNT", "GET", "/api/post-comments/post/" + postId + "/count",
                        null, requestBody)
                .thenApply(response -> {
                    Map<String, Object> result = new HashMap<>();
                    if (response.getSuccess()) {
                        result.put("success", true);
                        result.put("message", "获取评论总数成功");
                        result.put("data", response.getData());
                        log.info("获取评论总数成功: postId={}", postId);
                    } else {
                        result.put("success", false);
                        result.put("message", response.getMessage() != null ? response.getMessage() : "获取评论总数失败");
                        log.warn("获取评论总数失败: postId={}, error={}", postId, response.getError());
                    }
                    return ResponseEntity.ok(result);
                })
                .exceptionally(throwable -> {
                    log.error("获取评论总数异常: postId={}", postId, throwable);
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", false);
                    result.put("message", "获取评论总数服务异常，请稍后重试");
                    return ResponseEntity.ok(result);
                });
    }
}
