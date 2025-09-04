package com.team9.fitness;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Fitness Send 前端接口层主应用类
 * 
 * 功能特性：
 * - 接收前端HTTP请求
 * - 使用ZRDDS将请求数据发送给fitness-get
 * - 接收fitness-get的执行结果并返回给前端
 * 
 * 技术栈：
 * - Spring Boot 3.x
 * - ZRDDS 物联网中间件
 */
@SpringBootApplication
@EnableAsync
public class FitnessSendApplication {
    public static void main(String[] args) {
        SpringApplication.run(FitnessSendApplication.class, args);
    }
}
