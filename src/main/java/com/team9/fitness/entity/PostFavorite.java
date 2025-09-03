package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 帖子喜欢实体
 * 
 * 记录用户对帖子的喜欢状态：
 * - 关联信息：用户ID、帖子ID
 * - 状态信息：喜欢状态、操作时间
 * - 用于统计帖子的喜欢数量和用户喜欢状态
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostFavorite {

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
     * 喜欢状态：true-已喜欢，false-取消喜欢
     */
    private Boolean isFavorited;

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
