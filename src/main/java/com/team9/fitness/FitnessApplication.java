package com.team9.fitness;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Fitness Keep 健身管理系统主应用类
 * 
 * 功能特性：
 * - 用户注册登录管理
 * - 社区动态发布和评论
 * - 饮食记录和营养分析
 * - 运动记录和健康监控
 * - 实时传感器数据监控和警报
 * - 基于ZRDDS的物联网数据集成
 * 
 * 技术栈：
 * - Spring Boot 3.x
 * - MyBatis + MySQL
 * - WebSocket 实时通信
 * - ZRDDS 物联网中间件
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@MapperScan("com.team9.fitness.mapper")
public class FitnessApplication {
    public static void main(String[] args) {
        SpringApplication.run(FitnessApplication.class, args);
    }
}
