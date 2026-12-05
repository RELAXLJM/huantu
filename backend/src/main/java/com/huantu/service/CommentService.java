package com.huantu.service;

import com.huantu.common.ResultCode;
import com.huantu.common.exception.BusinessException;
import com.huantu.dto.request.CommentRequest;
import com.huantu.dto.response.CommentVO;
import com.huantu.entity.Comment;
import com.huantu.entity.Post;
import com.huantu.entity.User;
import com.huantu.mapper.CommentMapper;
import com.huantu.mapper.PostMapper;
import com.huantu.mapper.UserMapper;
import com.huantu.util.IpRegionUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论业务逻辑（B 站式：顶层评论 + 楼中楼回复）
 */
@Service
public class CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentService.class);
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired private CommentMapper commentMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private PostMapper postMapper;
    @Autowired private IpRegionUtil ipRegionUtil;

    /**
     * 发表评论/回复
     */
    public CommentVO addComment(Long userId, CommentRequest req, HttpServletRequest request) {
        Post post = postMapper.findById(req.getPostId());
        if (post == null) {
            throw new BusinessException(ResultCode.POST_NOT_FOUND);
        }

        // 回复时校验父评论存在
        if (req.getParentId() != null) {
            Comment parent = commentMapper.findById(req.getParentId());
            if (parent == null || !parent.getPostId().equals(req.getPostId())) {
                throw new BusinessException(ResultCode.NOT_FOUND, "回复的评论不存在");
            }
        }

        Comment c = new Comment();
        c.setPostId(req.getPostId());
        c.setUserId(userId);
        c.setParentId(req.getParentId());
        c.setReplyToUserId(req.getReplyToUserId());
        c.setContent(req.getContent().trim());
        c.setIpRegion(ipRegionUtil.getProvince(request));
        c.setStatus(0);
        commentMapper.insert(c);

        log.info("新评论: commentId={}, postId={}, userId={}, parentId={}", c.getId(), req.getPostId(), userId, req.getParentId());
        return toVO(c, userId);
    }

    /**
     * 评论列表（顶层评论分页 + 每条内嵌全部回复）
     */
    public List<CommentVO> listComments(Long postId, int page, int pageSize, Long currentUserId) {
        int offset = (page - 1) * pageSize;
        List<Comment> tops = commentMapper.findTopLevel(postId, offset, pageSize);
        List<CommentVO> result = new ArrayList<>();
        for (Comment c : tops) {
            CommentVO vo = toVO(c, currentUserId);
            List<Comment> replies = commentMapper.findReplies(c.getId());
            vo.setReplies(replies.stream().map(r -> toVO(r, currentUserId)).collect(Collectors.toList()));
            result.add(vo);
        }
        return result;
    }

    public int countTopLevel(Long postId) {
        return commentMapper.countTopLevel(postId);
    }

    /**
     * 点赞/取消（切换）
     */
    @Transactional
    public Map<String, Object> likeComment(Long userId, Long commentId) {
        Comment c = commentMapper.findById(commentId);
        if (c == null || c.getStatus() != null && c.getStatus() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }

        boolean active;
        if (commentMapper.countLike(commentId, userId) > 0) {
            commentMapper.deleteLike(commentId, userId);
            commentMapper.updateLikeCount(commentId, -1);
            active = false;
        } else {
            commentMapper.insertLike(commentId, userId);
            commentMapper.updateLikeCount(commentId, 1);
            active = true;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("isActive", active);
        Comment updated = commentMapper.findById(commentId);
        result.put("likeCount", updated.getLikeCount());
        return result;
    }

    /**
     * 删除评论（本人 / 帖子作者 / 管理员）
     */
    public void deleteComment(Long userId, Long commentId) {
        Comment c = commentMapper.findById(commentId);
        if (c == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }

        Post post = postMapper.findById(c.getPostId());
        boolean isAuthor = c.getUserId().equals(userId);
        boolean isPostAuthor = post != null && post.getAuthorId().equals(userId);
        User u = userMapper.findById(userId);
        boolean isAdmin = u != null && u.getRole() != null && u.getRole() == 1;

        if (!isAuthor && !isPostAuthor && !isAdmin) {
            throw new BusinessException(ResultCode.POST_PERMISSION_DENIED);
        }

        commentMapper.deleteById(commentId);
        // 顶层评论：级联删除其下回复
        if (c.getParentId() == null) {
            for (Comment r : commentMapper.findReplies(commentId)) {
                commentMapper.deleteById(r.getId());
            }
        }
        log.info("评论已删除: commentId={}, userId={}", commentId, userId);
    }

    // ==================== 内部方法 ====================

    private CommentVO toVO(Comment c, Long currentUserId) {
        CommentVO vo = new CommentVO();
        vo.setId(c.getId());
        vo.setPostId(c.getPostId());
        vo.setUserId(c.getUserId());
        vo.setParentId(c.getParentId());
        vo.setReplyToUserId(c.getReplyToUserId());
        vo.setContent(c.getContent());
        vo.setLikeCount(c.getLikeCount());
        vo.setIpRegion(c.getIpRegion());
        if (c.getCreatedAt() != null) {
            vo.setCreatedAt(c.getCreatedAt().format(DTF));
        }

        User u = userMapper.findById(c.getUserId());
        if (u != null) {
            vo.setUserNickname(u.getNickname());
            vo.setUserAvatar(u.getAvatarUrl());
        }
        if (c.getReplyToUserId() != null) {
            User ru = userMapper.findById(c.getReplyToUserId());
            if (ru != null) vo.setReplyToNickname(ru.getNickname());
        }
        if (currentUserId != null) {
            vo.setLiked(commentMapper.countLike(c.getId(), currentUserId) > 0);
        }
        return vo;
    }
}
