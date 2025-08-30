package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 系统配置实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfig {

    private Long id;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置描述
     */
    private String description;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 设置更新时间
     */
    public void setUpdatedAtIfNull() {
        updatedAt = LocalDateTime.now();
    }
}
