-- ============================================================
-- 寰途旅游 - 评论功能迁移脚本
-- 执行方式：在 huantu 数据库中执行本文件
-- ============================================================
USE huantu;

-- 评论表（顶层评论 + 楼中楼回复，parent_id 指向顶层评论）
CREATE TABLE IF NOT EXISTS `comment` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id`          BIGINT       NOT NULL                COMMENT '帖子ID',
    `user_id`          BIGINT       NOT NULL                COMMENT '评论者ID',
    `parent_id`        BIGINT       DEFAULT NULL            COMMENT '父评论ID（顶层评论为NULL，回复指向顶层评论ID）',
    `reply_to_user_id` BIGINT       DEFAULT NULL            COMMENT '被回复的用户ID',
    `content`          VARCHAR(500) NOT NULL                COMMENT '评论内容',
    `like_count`       INT          NOT NULL DEFAULT 0      COMMENT '点赞数',
    `ip_region`        VARCHAR(50)  DEFAULT NULL            COMMENT 'IP属地（如：广东）',
    `status`           TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0正常 1已删除',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_parent` (`post_id`, `parent_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 评论点赞表
CREATE TABLE IF NOT EXISTS `comment_like` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `comment_id` BIGINT   NOT NULL                COMMENT '评论ID',
    `user_id`    BIGINT   NOT NULL                COMMENT '用户ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';
