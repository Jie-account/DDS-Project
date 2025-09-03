package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 帖子点赞实体
 * 
 * 记录用户对帖子的点赞状态：
 * - 关联信息：用户ID、帖子ID
 * - 状态信息：点赞状态、操作时间
 * - 用于统计帖子的点赞数量和用户点赞状态
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostLike {

    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 点赞状态：true-已点赞，false-取消点赞
     */
    private Boolean isLiked;

    /**
     * 操作时间
     */
    private LocalDateTime createdAt;

    public void setCreatedAtIfNull() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
