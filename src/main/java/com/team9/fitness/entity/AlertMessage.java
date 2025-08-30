package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 警报信息实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertMessage {
    private Long id;

    /**
     * 警报级别
     */
    private AlertLevel level;

    /**
     * 警报标题
     */
    private String title;

    /**
     * 警报内容
     */
    private String content;

    /**
     * 传感器类型
     */
    private SensorData.SensorType sensorType;

    /**
     * 触发值
     */
    private Double triggerValue;

    /**
     * 阈值
     */
    private Double threshold;

    /**
     * 是否已读
     */
    private Boolean isRead = false;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 警报级别枚举
     */
    public enum AlertLevel {
        INFO("信息"),
        WARNING("警告"),
        ERROR("错误"),
        CRITICAL("严重");

        private final String description;

        AlertLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 设置创建时间和默认值
     */
    public void setDefaultsIfNull() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (isRead == null) {
            isRead = false;
        }
    }
}
