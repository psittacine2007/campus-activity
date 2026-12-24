-- ============================================================
-- 校园活动平台 · 用户表（乙负责）
-- 用法：在 mysql 中执行 source database/users.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_activity
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_activity;

CREATE TABLE IF NOT EXISTS users (
  id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  username   VARCHAR(50)  NOT NULL UNIQUE     COMMENT '登录名',
  password   VARCHAR(100) NOT NULL            COMMENT 'BCrypt 密文，长度 60',
  role       VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '角色：user / admin',
  nickname   VARCHAR(50)                      COMMENT '昵称',
  college    VARCHAR(50)                      COMMENT '学院',
  email      VARCHAR(100)                     COMMENT '邮箱',
  phone      VARCHAR(20)                      COMMENT '手机号',
  bio        VARCHAR(255)                     COMMENT '个人简介',
  avatar     MEDIUMTEXT                       COMMENT '头像：URL 或 data:image base64',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 兼容旧库：头像改为 MEDIUMTEXT，支持前端粘贴图片后保存的 base64 数据
ALTER TABLE users MODIFY COLUMN avatar MEDIUMTEXT COMMENT '头像：URL 或 data:image base64';


-- 已有数据库升级：若 users 缺少 role 字段则自动补上（兼容之前执行过 init.sql 的库）
SET @role_column_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'campus_activity' AND TABLE_NAME = 'users' AND COLUMN_NAME = 'role'
);
SET @add_role_sql = IF(@role_column_exists = 0,
  'ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT ''user'' COMMENT ''角色：user / admin'' AFTER password',
  'SELECT 1');
PREPARE add_role_stmt FROM @add_role_sql;
EXECUTE add_role_stmt;
DEALLOCATE PREPARE add_role_stmt;

-- 管理员账号：admin / 123456
INSERT INTO users (username, password, role, nickname, college, email, phone, bio)
VALUES (
  'admin',
  '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6',
  'admin',
  '管理员',
  '信息中心',
  'admin@example.com',
  '13800138002',
  '活动平台管理员'
)
ON DUPLICATE KEY UPDATE username = username;
-- 默认测试账号：tom / 123456
-- 下面的密文就是 123456 的 BCrypt 结果，可直接登录
INSERT INTO users (username, password, nickname, college, email, phone, bio)
VALUES (
  'tom',
  '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6',
  '汤姆',
  '软件工程',
  'tom@example.com',
  '13800138000',
  '华东师大软件工程'
)
ON DUPLICATE KEY UPDATE username = username;
