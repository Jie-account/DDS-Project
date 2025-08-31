package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 帖子评论实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostComment {

    private Long id;

    private Long postId;

    private Long userId;

    /**
     * 评论内容
     */
    private String content;

    private LocalDateTime createdAt;

    public void setCreatedAtIfNull() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
