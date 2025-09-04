-- Fitness数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS dds DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE dds;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) COMMENT '邮箱',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户资料表
CREATE TABLE IF NOT EXISTS `user_profile` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资料ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `phone` VARCHAR(20) COMMENT '手机号',
    `birth_date` DATE COMMENT '出生日期',
    `gender` ENUM('MALE', 'FEMALE') COMMENT '性别',
    `height` DECIMAL(5,2) COMMENT '身高(cm)',
    `weight` DECIMAL(5,2) COMMENT '体重(kg)',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资料表';

-- 运动记录表
CREATE TABLE IF NOT EXISTS `exercise_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `exercise_type` VARCHAR(50) NOT NULL COMMENT '运动类型',
    `duration` INT NOT NULL COMMENT '运动时长(分钟)',
    `calories` DECIMAL(8,2) COMMENT '消耗卡路里',
    `distance` DECIMAL(8,2) COMMENT '运动距离(km)',
    `exercise_date` DATE NOT NULL COMMENT '运动日期',
    `notes` TEXT COMMENT '备注',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exercise_date` (`exercise_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动记录表';

-- 饮食记录表
CREATE TABLE IF NOT EXISTS `diet_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `food_name` VARCHAR(100) NOT NULL COMMENT '食物名称',
    `quantity` DECIMAL(8,2) NOT NULL COMMENT '数量',
    `unit` VARCHAR(20) COMMENT '单位',
    `calories` DECIMAL(8,2) COMMENT '卡路里',
    `meal_type` ENUM('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK') COMMENT '餐次',
    `diet_date` DATE NOT NULL COMMENT '饮食日期',
    `notes` TEXT COMMENT '备注',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_diet_date` (`diet_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录表';

-- 社区动态表
CREATE TABLE IF NOT EXISTS `community_post` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '动态ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `images` TEXT COMMENT '图片URLs(JSON格式)',
    `likes_count` INT DEFAULT 0 COMMENT '点赞数',
    `comments_count` INT DEFAULT 0 COMMENT '评论数',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区动态表';

-- 动态评论表
CREATE TABLE IF NOT EXISTS `post_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id` BIGINT NOT NULL COMMENT '动态ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `parent_id` BIGINT COMMENT '父评论ID',
    `likes_count` INT DEFAULT 0 COMMENT '点赞数',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态评论表';

-- 插入测试数据
INSERT INTO `user` (`username`, `password`, `email`) VALUES 
('admin', '123456', 'admin@fitness.com'),
('testuser', '123456', 'test@fitness.com');

INSERT INTO `user_profile` (`user_id`, `real_name`, `phone`, `gender`, `height`, `weight`) VALUES 
(1, '管理员', '13800138000', 'MALE', 175.0, 70.0),
(2, '测试用户', '13800138001', 'FEMALE', 165.0, 55.0);

-- 创建索引
CREATE INDEX idx_user_username ON user(username);
CREATE INDEX idx_user_profile_user_id ON user_profile(user_id);
CREATE INDEX idx_exercise_record_user_date ON exercise_record(user_id, exercise_date);
CREATE INDEX idx_diet_record_user_date ON diet_record(user_id, diet_date);
CREATE INDEX idx_community_post_user_time ON community_post(user_id, create_time);
CREATE INDEX idx_post_comment_post_time ON post_comment(post_id, create_time);
