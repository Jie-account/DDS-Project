package com.team9.fitness.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 传感器数据实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SensorData {

    private Long id;

    /**
     * 传感器类型：TEMPERATURE, HUMIDITY
     */
    private SensorType sensorType;

    /**
     * 传感器值
     */
    private Double value;

    /**
     * 单位
     */
    private String unit;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 传感器类型枚举
     */
    public enum SensorType {
        TEMPERATURE("温度"),
        HUMIDITY("湿度");

        private final String description;

        SensorType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 设置创建时间
     */
    public void setCreatedAtIfNull() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
