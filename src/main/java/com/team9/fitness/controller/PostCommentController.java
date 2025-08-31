package com.team9.fitness.controller;

import com.team9.fitness.entity.PostComment;
import com.team9.fitness.service.PostCommentService;
import com.team9.fitness.service.ZRDDSDataExchangeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 帖子评论控制器
 */
@RestController
@RequestMapping("/api/post-comments")
@Slf4j
public class PostCommentController {

    @Autowired
    private PostCommentService postCommentService;

    @Autowired
    private ZRDDSDataExchangeService zrddsDataExchangeService;

    /**
     * 创建评论
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createComment(@RequestBody PostComment comment) {
        Map<String, Object> response = new HashMap<>();

        try {
            log.info("收到创建评论请求: userId={}, postId={}", comment.getUserId(), comment.getPostId());

            // 通过ZRDDS发布评论数据，让ZRDDS执行核心业务逻辑
            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("postId", comment.getPostId());
            additionalData.put("content", comment.getContent());
            additionalData.put("createTime", java.time.LocalDateTime.now().toString());

            boolean published = zrddsDataExchangeService.publishCommunityActivity("ADD_COMMENT",
                    comment.getUserId(), comment.getPostId(), additionalData);

            if (published) {
                // 等待ZRDDS处理完成，然后返回结果
                int maxWaitTime = 5000; // 最大等待5秒
                int waitInterval = 100; // 每100ms检查一次
                int totalWaitTime = 0;

                while (totalWaitTime < maxWaitTime) {
                    if (zrddsDataExchangeService.hasProcessingResult("ADD_COMMENT", comment.getUserId().toString())) {
                        Object result = zrddsDataExchangeService.getProcessingResult("ADD_COMMENT",
                                comment.getUserId().toString());
                        if (result instanceof Map) {
                            return ResponseEntity.ok((Map<String, Object>) result);
                        }
                    }
                    try {
                        Thread.sleep(waitInterval);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    totalWaitTime += waitInterval;
                }

                // 超时，返回处理中状态
                response.put("success", true);
                response.put("message", "评论创建请求已提交，正在处理中");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "评论创建请求提交失败");
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            log.error("创建评论失败", e);
            response.put("success", false);
            response.put("message", "创建失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 根据帖子ID获取评论列表
     */
    @GetMapping("/post/{postId}")
    public ResponseEntity<Map<String, Object>> getCommentsByPostId(@PathVariable Long postId) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<PostComment> comments = postCommentService.getCommentsByPostId(postId);
            response.put("success", true);
            response.put("data", comments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取评论列表失败", e);
            response.put("success", false);
            response.put("message", "获取失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 根据用户ID获取评论列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getCommentsByUserId(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<PostComment> comments = postCommentService.getCommentsByUserId(userId);
            response.put("success", true);
            response.put("data", comments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取用户评论失败", e);
            response.put("success", false);
            response.put("message", "获取失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 根据ID获取评论
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCommentById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            var comment = postCommentService.getCommentById(id);
            if (comment.isPresent()) {
                response.put("success", true);
                response.put("data", comment.get());
            } else {
                response.put("success", false);
                response.put("message", "评论不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取评论失败", e);
            response.put("success", false);
            response.put("message", "获取失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 更新评论
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateComment(@PathVariable Long id, @RequestBody PostComment comment) {
        Map<String, Object> response = new HashMap<>();

        try {
            comment.setId(id);
            PostComment updatedComment = postCommentService.updateComment(comment);
            response.put("success", true);
            response.put("message", "评论更新成功");
            response.put("data", updatedComment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("更新评论失败", e);
            response.put("success", false);
            response.put("message", "更新失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            postCommentService.deleteComment(id);
            response.put("success", true);
            response.put("message", "评论删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除评论失败", e);
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}
