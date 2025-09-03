package com.team9.fitness.controller;

import com.team9.fitness.service.PostLikeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 帖子点赞控制器
 * 
 * 提供帖子点赞相关的REST API：
 * - 点赞帖子
 * - 取消点赞帖子
 * - 切换点赞状态
 * - 查询点赞状态和数量
 */
@Slf4j
@RestController
@RequestMapping("/api/post-like")
@CrossOrigin(origins = { "*" }, allowCredentials = "false")
public class PostLikeController {

    @Autowired
    private PostLikeService postLikeService;

    //
    // /**
    // * 点赞帖子
    // */
    // @PostMapping("/like")
    // public ResponseEntity<Map<String, Object>> likePost(@RequestParam Long
    // userId, @RequestParam Long postId) {
    // Map<String, Object> response = new HashMap<>();
    //
    // try {
    // log.info("用户点赞帖子: userId={}, postId={}", userId, postId);
    //
    // boolean success = postLikeService.likePost(userId, postId);
    //
    // if (success) {
    // response.put("success", true);
    // response.put("message", "点赞成功");
    // response.put("likeCount", postLikeService.getPostLikeCount(postId));
    // } else {
    // response.put("success", false);
    // response.put("message", "点赞失败，可能已经点赞过");
    // }
    //
    // return ResponseEntity.ok(response);
    // } catch (Exception e) {
    // log.error("点赞帖子异常", e);
    // response.put("success", false);
    // response.put("message", "点赞失败：" + e.getMessage());
    // return ResponseEntity.ok(response);
    // }
    // }
    //
    // /**
    // * 取消点赞帖子
    // */
    // @PostMapping("/unlike")
    // public ResponseEntity<Map<String, Object>> unlikePost(@RequestParam Long
    // userId, @RequestParam Long postId) {
    // Map<String, Object> response = new HashMap<>();
    //
    // try {
    // log.info("用户取消点赞帖子: userId={}, postId={}", userId, postId);
    //
    // boolean success = postLikeService.unlikePost(userId, postId);
    //
    // if (success) {
    // response.put("success", true);
    // response.put("message", "取消点赞成功");
    // response.put("likeCount", postLikeService.getPostLikeCount(postId));
    // } else {
    // response.put("success", false);
    // response.put("message", "取消点赞失败，可能未点赞过");
    // }
    //
    // return ResponseEntity.ok(response);
    // } catch (Exception e) {
    // log.error("取消点赞帖子异常", e);
    // response.put("success", false);
    // response.put("message", "取消点赞失败：" + e.getMessage());
    // return ResponseEntity.ok(response);
    // }
    // }

    /**
     * 切换帖子点赞状态
     */
    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> togglePostLike(@RequestParam Long userId, @RequestParam Long postId) {
        Map<String, Object> response = new HashMap<>();

        try {
            log.info("用户切换帖子点赞状态: userId={}, postId={}", userId, postId);

            boolean success = postLikeService.togglePostLike(userId, postId);

            if (success) {
                Boolean isLiked = postLikeService.getUserLikeStatus(userId, postId);
                response.put("success", true);
                response.put("message", isLiked ? "点赞成功" : "取消点赞成功");
                response.put("isLiked", isLiked);
                response.put("likeCount", postLikeService.getPostLikeCount(postId));
            } else {
                response.put("success", false);
                response.put("message", "操作失败");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("切换帖子点赞状态异常", e);
            response.put("success", false);
            response.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 获取用户点赞状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getLikeStatus(@RequestParam Long userId, @RequestParam Long postId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Boolean isLiked = postLikeService.getUserLikeStatus(userId, postId);
            int likeCount = postLikeService.getPostLikeCount(postId);

            response.put("success", true);
            response.put("isLiked", isLiked);
            response.put("likeCount", likeCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取点赞状态异常", e);
            response.put("success", false);
            response.put("message", "获取状态失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 获取帖子点赞数量
     */
    @GetMapping("/count/{postId}")
    public ResponseEntity<Map<String, Object>> getLikeCount(@PathVariable Long postId) {
        Map<String, Object> response = new HashMap<>();

        try {
            int likeCount = postLikeService.getPostLikeCount(postId);

            response.put("success", true);
            response.put("likeCount", likeCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取点赞数量异常", e);
            response.put("success", false);
            response.put("message", "获取数量失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}
