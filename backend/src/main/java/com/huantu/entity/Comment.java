package com.huantu.entity;

import java.time.LocalDateTime;

/**
 * 评论实体
 */
public class Comment {

    private Long id;
    private Long postId;
    private Long userId;
    private Long parentId;          // 顶层评论为 NULL，回复指向顶层评论ID
    private Long replyToUserId;     // 被回复的用户ID
    private String content;
    private Integer likeCount;
    private String ipRegion;
    private Integer status;         // 0正常 1已删除
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public Long getReplyToUserId() { return replyToUserId; }
    public void setReplyToUserId(Long replyToUserId) { this.replyToUserId = replyToUserId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public String getIpRegion() { return ipRegion; }
    public void setIpRegion(String ipRegion) { this.ipRegion = ipRegion; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
