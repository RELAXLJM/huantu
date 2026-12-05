-- ============================================================
-- 寰途旅游 - 增量迁移脚本：为 user 表新增 role 角色字段
-- 适用场景：数据库已初始化（已执行过 init.sql），无需重建库
-- 执行方式：Navicat / MySQL 客户端直接运行本文件
-- ============================================================

USE huantu;

-- 1. 新增角色字段（0 游客 / 1 管理员）
ALTER TABLE `user`
    ADD COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0游客 1管理员' AFTER `status`;

-- 2. 将已有的 admin 账号标记为管理员
UPDATE `user` SET `role` = 1 WHERE `phone` = 'admin';
