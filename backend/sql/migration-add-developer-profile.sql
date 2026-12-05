-- ============================================================
-- 开发者信息表（单例，id 恒为 1）
-- 用于首页入口开发者介绍页展示，仅管理员可编辑
-- ============================================================
DROP TABLE IF EXISTS `developer_profile`;
CREATE TABLE `developer_profile` (
    `id`          BIGINT        NOT NULL                 COMMENT '固定为 1',
    `name`        VARCHAR(50)   DEFAULT NULL             COMMENT '开发者姓名',
    `email`       VARCHAR(100)  DEFAULT NULL             COMMENT '邮箱',
    `title`       VARCHAR(100)  DEFAULT NULL             COMMENT '一句话头衔（如：全栈开发者 / 旅行爱好者）',
    `intro`       VARCHAR(500)  DEFAULT NULL             COMMENT '个人介绍',
    `avatar_url`  VARCHAR(500)  DEFAULT NULL             COMMENT '头像URL',
    `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='开发者信息表';

-- 初始化一条占位数据
INSERT INTO `developer_profile` (`id`, `name`, `email`, `title`, `intro`) VALUES
(1, '寰途开发者', 'developer@huantu.com', '全栈开发者 · 旅行爱好者',
 '你好，我是寰途的开发者。我热爱旅行，也热爱用代码把旅途中的美好装进这款应用。');
