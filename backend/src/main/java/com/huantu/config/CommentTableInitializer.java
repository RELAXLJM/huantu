package com.huantu.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

/**
 * 评论表自动建表（幂等，启动时执行 CREATE TABLE IF NOT EXISTS）
 * 避免用户手动执行 SQL 的步骤，重启后端即自动就绪
 */
@Component
public class CommentTableInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CommentTableInitializer.class);

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) {
        String createComment = "CREATE TABLE IF NOT EXISTS `comment` (" +
                "`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID'," +
                "`post_id` BIGINT NOT NULL COMMENT '帖子ID'," +
                "`user_id` BIGINT NOT NULL COMMENT '评论者ID'," +
                "`parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID（顶层评论为NULL，回复指向顶层评论ID）'," +
                "`reply_to_user_id` BIGINT DEFAULT NULL COMMENT '被回复的用户ID'," +
                "`content` VARCHAR(500) NOT NULL COMMENT '评论内容'," +
                "`like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数'," +
                "`ip_region` VARCHAR(50) DEFAULT NULL COMMENT 'IP属地'," +
                "`status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0正常 1已删除'," +
                "`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "PRIMARY KEY (`id`), KEY `idx_post_parent` (`post_id`, `parent_id`), KEY `idx_user_id` (`user_id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表'";

        String createCommentLike = "CREATE TABLE IF NOT EXISTS `comment_like` (" +
                "`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID'," +
                "`comment_id` BIGINT NOT NULL COMMENT '评论ID'," +
                "`user_id` BIGINT NOT NULL COMMENT '用户ID'," +
                "`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间'," +
                "PRIMARY KEY (`id`), UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表'";

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createComment);
            stmt.execute(createCommentLike);
            log.info("评论表已就绪（comment / comment_like）");
        } catch (Exception e) {
            log.error("评论表自动建表失败，请手动执行 sql/migration-add-comment.sql", e);
        }
    }
}
