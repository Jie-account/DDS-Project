package com.team9.fitness;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Fitness Get 业务逻辑层主应用类
 * 
 * 功能特性：
 * - 接收ZRDDS数据
 * - 实现业务逻辑（service + mapper）
 * - 将执行结果通过ZRDDS返回给fitness-send
 * 
 * 技术栈：
 * - Spring Boot 3.x
 * - MyBatis + MySQL
 * - ZRDDS 物联网中间件
 */
@SpringBootApplication
@EnableAsync
@MapperScan("com.team9.fitness.mapper")
public class FitnessGetApplication {
    public static void main(String[] args) {
        SpringApplication.run(FitnessGetApplication.class, args);
    }
}
