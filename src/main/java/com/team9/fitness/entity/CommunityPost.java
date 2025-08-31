package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 社区动态实体类
 * 
 * 存储健身社区的用户动态信息：
 * - 基本信息：用户ID、标题、内容
 * - 时间管理：创建时间、更新时间
 * - 内容管理：支持标题和详细内容
 * 
 * 功能特性：
 * - 用户分享健身心得和成果
 * - 支持动态内容的编辑和更新
 * - 时间戳记录创建和修改时间
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunityPost {

    private Long id;

    private Long userId;

    /**
     * 帖子标题
     */
    private String title;

    /**
     * 帖子内容
     */
    private String content;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public void setCreatedAtIfNull() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void setUpdatedAtIfNull() {
        updatedAt = LocalDateTime.now();
    }
}
