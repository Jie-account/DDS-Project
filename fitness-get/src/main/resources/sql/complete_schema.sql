-- Fitness项目完整数据库建表脚本
-- 包含所有需要的表结构和约束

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
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户资料表
CREATE TABLE IF NOT EXISTS `user_profile` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资料ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `name` VARCHAR(50) COMMENT '姓名',
    `height` DECIMAL(5,2) COMMENT '身高(cm)',
    `weight` DECIMAL(5,2) COMMENT '体重(kg)',
    `gender` VARCHAR(20) COMMENT '性别',
    `birthday` DATE COMMENT '生日',
    `des` TEXT COMMENT '个人描述',
    `location` VARCHAR(100) COMMENT '所在地',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_user_profile_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资料表';

-- 运动信息表
CREATE TABLE IF NOT EXISTS `exercise_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '运动ID',
    `name` VARCHAR(100) NOT NULL COMMENT '运动名称',
    `description` TEXT COMMENT '运动描述',
    `category` VARCHAR(50) NOT NULL COMMENT '运动分类',
    `has_speed` TINYINT(1) DEFAULT 0 COMMENT '是否支持速度记录',
    `has_heart_rate` TINYINT(1) DEFAULT 0 COMMENT '是否支持心率记录',
    `calories_per_hour` DECIMAL(8,2) COMMENT '每小时消耗卡路里',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动信息表';

-- 运动记录表
CREATE TABLE IF NOT EXISTS `exercise_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `exercise_id` BIGINT COMMENT '运动ID',
    `exercise_name` VARCHAR(100) COMMENT '运动名称',
    `start_time` TIMESTAMP NOT NULL COMMENT '开始时间',
    `end_time` TIMESTAMP NULL COMMENT '结束时间',
    `duration_seconds` BIGINT COMMENT '持续时间(秒)',
    `avg_heart_rate` DECIMAL(6,2) COMMENT '平均心率',
    `max_heart_rate` DECIMAL(6,2) COMMENT '最大心率',
    `avg_speed` DECIMAL(6,2) COMMENT '平均速度(km/h)',
    `max_speed` DECIMAL(6,2) COMMENT '最大速度(km/h)',
    `status` VARCHAR(20) DEFAULT '进行中' COMMENT '状态：进行中/已完成',
    `has_speed` TINYINT(1) DEFAULT 0 COMMENT '是否有速度数据',
    `has_heart_rate` TINYINT(1) DEFAULT 0 COMMENT '是否有心率数据',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exercise_id` (`exercise_id`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_exercise_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_exercise_record_exercise` FOREIGN KEY (`exercise_id`) REFERENCES `exercise_info` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动记录表';

-- 食物信息表
CREATE TABLE IF NOT EXISTS `food_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '食物ID',
    `name` VARCHAR(100) NOT NULL COMMENT '食物名称',
    `category` VARCHAR(50) NOT NULL COMMENT '食物分类',
    `calories` DECIMAL(8,2) NOT NULL COMMENT '每100g卡路里',
    `protein` DECIMAL(8,2) DEFAULT 0 COMMENT '蛋白质(g/100g)',
    `carbohydrates` DECIMAL(8,2) DEFAULT 0 COMMENT '碳水化合物(g/100g)',
    `fat` DECIMAL(8,2) DEFAULT 0 COMMENT '脂肪(g/100g)',
    `fiber` DECIMAL(8,2) DEFAULT 0 COMMENT '纤维(g/100g)',
    `sodium` DECIMAL(8,2) DEFAULT 0 COMMENT '钠(mg/100g)',
    `description` TEXT COMMENT '食物描述',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食物信息表';

-- 饮食记录表
CREATE TABLE IF NOT EXISTS `diet_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `food_id` BIGINT COMMENT '食物ID',
    `food_name` VARCHAR(100) COMMENT '食物名称',
    `amount` DECIMAL(8,2) NOT NULL COMMENT '食用量(g)',
    `total_calories` DECIMAL(8,2) COMMENT '总卡路里',
    `total_carbohydrates` DECIMAL(8,2) COMMENT '总碳水化合物(g)',
    `total_protein` DECIMAL(8,2) COMMENT '总蛋白质(g)',
    `total_fat` DECIMAL(8,2) COMMENT '总脂肪(g)',
    `meal_time` TIMESTAMP NOT NULL COMMENT '用餐时间',
    `meal_type` VARCHAR(20) COMMENT '餐次类型',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_food_id` (`food_id`),
    KEY `idx_meal_time` (`meal_time`),
    KEY `idx_meal_type` (`meal_type`),
    CONSTRAINT `fk_diet_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_diet_record_food` FOREIGN KEY (`food_id`) REFERENCES `food_info` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录表';

-- 饮食计划表
CREATE TABLE IF NOT EXISTS `diet` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `name` VARCHAR(100) NOT NULL COMMENT '计划名称',
    `description` TEXT COMMENT '计划描述',
    `total_calories` DECIMAL(8,2) COMMENT '总卡路里目标',
    `total_carbohydrates` DECIMAL(8,2) COMMENT '总碳水化合物目标',
    `total_protein` DECIMAL(8,2) COMMENT '总蛋白质目标',
    `total_fat` DECIMAL(8,2) COMMENT '总脂肪目标',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_diet_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食计划表';

-- 社区动态表
CREATE TABLE IF NOT EXISTS `community_post` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '动态ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_community_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区动态表';

-- 动态评论表
CREATE TABLE IF NOT EXISTS `post_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id` BIGINT NOT NULL COMMENT '动态ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_post_comment_post` FOREIGN KEY (`post_id`) REFERENCES `community_post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_post_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态评论表';

-- 帖子点赞表
CREATE TABLE IF NOT EXISTS `post_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `post_id` BIGINT NOT NULL COMMENT '动态ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `is_liked` TINYINT(1) DEFAULT 1 COMMENT '是否点赞',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_post_like_post` FOREIGN KEY (`post_id`) REFERENCES `community_post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_post_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

-- 帖子收藏表
CREATE TABLE IF NOT EXISTS `post_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `post_id` BIGINT NOT NULL COMMENT '动态ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `is_favorited` TINYINT(1) DEFAULT 1 COMMENT '是否收藏',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_post_favorite_post` FOREIGN KEY (`post_id`) REFERENCES `community_post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_post_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子收藏表';

-- 评论点赞表
CREATE TABLE IF NOT EXISTS `comment_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `comment_id` BIGINT NOT NULL COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `is_liked` TINYINT(1) DEFAULT 1 COMMENT '是否点赞',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
    KEY `idx_comment_id` (`comment_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_comment_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `post_comment` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- 插入基础数据

-- 插入测试用户
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `email`) VALUES
(1, 'test', '123456', 'test@fitness.com'),
(2, 'admin', '123456', 'admin@fitness.com');

-- 插入用户资料
INSERT IGNORE INTO `user_profile` (`user_id`, `name`, `height`, `weight`, `gender`, `birthday`, `des`, `location`) VALUES
(1, '测试用户', 175.00, 70.00, 'male', '1990-01-01', '热爱健身的测试用户', '北京市'),
(2, '管理员', 180.00, 75.00, 'male', '1985-05-15', '系统管理员', '上海市');

-- 插入运动信息
INSERT IGNORE INTO `exercise_info` (`id`, `name`, `description`, `category`, `has_speed`, `has_heart_rate`, `calories_per_hour`) VALUES
(1, '跑步', '户外或室内跑步运动', '有氧运动', 1, 1, 600.00),
(2, '骑行', '自行车骑行运动', '有氧运动', 1, 1, 500.00),
(3, '游泳', '游泳运动', '有氧运动', 0, 1, 700.00),
(4, '健身', '重量训练', '力量训练', 0, 1, 400.00),
(5, '瑜伽', '瑜伽练习', '柔韧性', 0, 0, 200.00),
(6, '篮球', '篮球运动', '球类运动', 0, 1, 600.00),
(7, '网球', '网球运动', '球类运动', 0, 1, 500.00),
(8, '乒乓球', '乒乓球运动', '球类运动', 0, 1, 300.00),
(9, '羽毛球', '羽毛球运动', '球类运动', 0, 1, 400.00),
(10, '足球', '足球运动', '球类运动', 0, 1, 700.00),
(11, '排球', '排球运动', '球类运动', 0, 1, 400.00),
(12, '棒球', '棒球运动', '球类运动', 0, 1, 350.00),
(13, '高尔夫', '高尔夫运动', '球类运动', 0, 0, 300.00),
(14, '保龄球', '保龄球运动', '球类运动', 0, 0, 200.00),
(15, '台球', '台球运动', '球类运动', 0, 0, 150.00),
(16, '壁球', '壁球运动', '球类运动', 0, 1, 600.00),
(17, '曲棍球', '曲棍球运动', '球类运动', 0, 1, 500.00),
(18, '橄榄球', '橄榄球运动', '球类运动', 0, 1, 800.00),
(19, '马拉松', '长跑运动', '长跑', 1, 1, 650.00),
(20, '徒步', '徒步旅行', '长跑', 1, 0, 300.00),
(21, 'HIIT', '高强度间歇训练', '高强度训练', 0, 1, 800.00),
(22, 'CrossFit', '综合健身训练', '综合训练', 0, 1, 700.00),
(23, '普拉提', '普拉提训练', '核心训练', 0, 0, 250.00),
(24, '太极拳', '太极拳练习', '艺术运动', 0, 0, 200.00),
(25, '舞蹈', '舞蹈练习', '艺术运动', 0, 1, 400.00),
(26, '体操', '竞技体操', '艺术运动', 0, 1, 500.00),
(27, '击剑', '击剑运动', '格斗运动', 0, 1, 400.00),
(28, '拳击', '拳击运动', '格斗运动', 0, 1, 600.00),
(29, '跆拳道', '跆拳道练习', '格斗运动', 0, 1, 500.00),
(30, '空手道', '空手道练习', '格斗运动', 0, 1, 450.00);

-- 插入食物信息
INSERT IGNORE INTO `food_info` (`id`, `name`, `category`, `calories`, `protein`, `carbohydrates`, `fat`, `fiber`, `sodium`, `description`) VALUES
(1, '大米', '主食', 130.00, 2.70, 28.00, 0.30, 0.40, 1.00, '优质碳水化合物来源'),
(2, '面粉', '主食', 361.00, 12.00, 76.00, 1.00, 2.70, 2.00, '小麦面粉，制作面食的原料'),
(3, '鸡蛋', '蛋白质', 155.00, 13.00, 1.10, 11.00, 0.00, 124.00, '优质蛋白质来源'),
(4, '牛肉', '蛋白质', 250.00, 26.00, 0.00, 17.00, 0.00, 60.00, '高蛋白肉类'),
(5, '猪肉', '蛋白质', 242.00, 27.00, 0.00, 14.00, 0.00, 62.00, '常见肉类'),
(6, '鸡肉', '蛋白质', 165.00, 31.00, 0.00, 3.60, 0.00, 74.00, '低脂肉类'),
(7, '鱼肉', '蛋白质', 206.00, 22.00, 0.00, 12.00, 0.00, 96.00, '海鲜蛋白质来源'),
(8, '豆腐', '蛋白质', 76.00, 8.10, 1.90, 4.80, 0.30, 7.00, '植物蛋白'),
(9, '牛奶', '乳制品', 61.00, 3.30, 4.80, 3.30, 0.00, 44.00, '钙质来源'),
(10, '酸奶', '乳制品', 59.00, 3.50, 4.70, 3.00, 0.00, 46.00, '益生菌饮品'),
(11, '奶酪', '乳制品', 402.00, 7.00, 1.30, 33.00, 0.00, 621.00, '高钙乳制品'),
(12, '黄瓜', '蔬菜', 16.00, 0.70, 3.60, 0.10, 0.50, 2.00, '低热量蔬菜'),
(13, '西红柿', '蔬菜', 18.00, 0.90, 3.90, 0.20, 1.20, 5.00, '富含维生素C'),
(14, '菠菜', '蔬菜', 23.00, 2.90, 3.60, 0.40, 2.20, 79.00, '富含铁质'),
(15, '胡萝卜', '蔬菜', 41.00, 0.90, 9.60, 0.20, 2.80, 69.00, '富含胡萝卜素'),
(16, '白菜', '蔬菜', 13.00, 1.10, 2.60, 0.20, 1.00, 56.00, '常见绿叶蔬菜'),
(17, '土豆', '蔬菜', 77.00, 2.00, 17.00, 0.10, 2.20, 6.00, '富含淀粉'),
(18, '苹果', '水果', 52.00, 0.20, 14.00, 0.20, 2.40, 1.00, '常见水果'),
(19, '香蕉', '水果', 89.00, 1.10, 23.00, 0.30, 2.60, 1.00, '高钾水果'),
(20, '橙子', '水果', 47.00, 0.90, 12.00, 0.10, 2.40, 0.00, '富含维生素C'),
(21, '葡萄', '水果', 69.00, 0.60, 18.00, 0.20, 0.90, 2.00, '甜水果'),
(22, '草莓', '水果', 32.00, 0.70, 7.70, 0.30, 2.00, 1.00, '浆果类水果'),
(23, '花生', '坚果', 567.00, 25.80, 16.30, 49.20, 8.50, 18.00, '高蛋白坚果'),
(24, '核桃', '坚果', 654.00, 15.20, 13.70, 65.20, 6.70, 2.00, '健康坚果'),
(25, '杏仁', '坚果', 579.00, 21.20, 19.70, 49.90, 12.20, 1.00, '营养坚果'),
(26, '橄榄油', '油脂', 884.00, 0.00, 0.00, 100.00, 0.00, 2.00, '健康食用油'),
(27, '菜籽油', '油脂', 884.00, 0.00, 0.00, 100.00, 0.00, 0.00, '常见食用油'),
(28, '大豆油', '油脂', 884.00, 0.00, 0.00, 100.00, 0.00, 0.00, '植物食用油'),
(29, '蜂蜜', '调味品', 304.00, 0.30, 82.40, 0.00, 0.20, 4.00, '天然甜味剂'),
(30, '白糖', '调味品', 387.00, 0.00, 100.00, 0.00, 0.00, 0.00, '精制糖'),
(31, '食盐', '调味品', 0.00, 0.00, 0.00, 0.00, 0.00, 39370.00, '调味品'),
(32, '酱油', '调味品', 53.00, 1.90, 4.70, 0.10, 0.80, 5490.00, '调味酱料');

-- 插入社区动态示例数据
INSERT IGNORE INTO `community_post` (`id`, `user_id`, `title`, `content`, `like_count`, `comment_count`, `favorite_count`) VALUES
(1, 1, '今天完成了5公里跑步', '早上6点起床，完成了5公里晨跑，心率保持在150-160之间，感觉状态不错！', 2, 1, 1),
(2, 1, 'HIIT训练分享', '今天尝试了新的HIIT训练计划，30分钟内进行了8组高强度训练，消耗了约400卡路里。', 3, 2, 2),
(3, 2, '饮食控制小技巧', '分享一些饮食控制的小技巧：1. 早餐吃好，2. 多喝水，3. 少吃零食，4. 规律作息。', 1, 0, 1);

-- 插入评论示例数据
INSERT IGNORE INTO `post_comment` (`id`, `post_id`, `user_id`, `content`, `like_count`) VALUES
(1, 1, 2, '太棒了！坚持就是胜利！', 1),
(2, 2, 1, 'HIIT确实很有效，我也要试试', 0),
(3, 2, 2, '可以分享一下具体的训练计划吗？', 1);

-- 插入点赞数据
INSERT IGNORE INTO `post_like` (`post_id`, `user_id`, `is_liked`) VALUES
(1, 2, 1),
(2, 1, 1),
(2, 2, 1),
(3, 1, 1);

-- 插入收藏数据
INSERT IGNORE INTO `post_favorite` (`post_id`, `user_id`, `is_favorited`) VALUES
(1, 2, 1),
(2, 1, 1),
(2, 2, 1),
(3, 1, 1);

-- 插入评论点赞数据
INSERT IGNORE INTO `comment_like` (`comment_id`, `user_id`, `is_liked`) VALUES
(1, 1, 1),
(3, 1, 1);

COMMIT;
