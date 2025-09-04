-- 删除user表的status字段
USE dds;

-- 删除status字段
ALTER TABLE user DROP COLUMN IF EXISTS status;

-- 验证表结构
DESCRIBE user;

-- 显示当前表结构
SHOW CREATE TABLE user;
