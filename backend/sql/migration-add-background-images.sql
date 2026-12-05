-- ============================================================
-- 开发者信息表增加背景图字段（轮播背景）
-- ============================================================
ALTER TABLE `developer_profile`
    ADD COLUMN `background_images` JSON DEFAULT NULL COMMENT '背景图列表(JSON数组,存图片URL)' AFTER `avatar_url`;
