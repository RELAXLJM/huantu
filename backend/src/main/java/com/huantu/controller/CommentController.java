package com.huantu.controller;

import com.huantu.common.Result;
import com.huantu.dto.request.CommentRequest;
import com.huantu.dto.response.CommentVO;
import com.huantu.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 发表评论/回复（需登录）
     */
    @PostMapping
    public Result<CommentVO> add(HttpServletRequest request,
                                 @Valid @RequestBody CommentRequest req) {
        Long userId = getUserId(request);
        return Result.success(commentService.addComment(userId, req, request));
    }

    /**
     * 评论列表（公开）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(HttpServletRequest request,
                                            @RequestParam Long postId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = tryGetUserId(request);
        List<CommentVO> list = commentService.listComments(postId, page, pageSize, userId);
        Map<String, Object> data = new HashMap<>();
        data.put("total", commentService.countTopLevel(postId));
        data.put("list", list);
        return Result.success(data);
    }

    /**
     * 点赞/取消（需登录）
     */
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> like(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getUserId(request);
        return Result.success(commentService.likeComment(userId, id));
    }

    /**
     * 删除评论（本人/帖子作者/管理员，需登录）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getUserId(request);
        commentService.deleteComment(userId, id);
        return Result.success("评论已删除", null);
    }

    // ==================== 工具 ====================

    private Long getUserId(HttpServletRequest request) {
        Object uid = request.getAttribute("userId");
        if (uid instanceof Integer) return ((Integer) uid).longValue();
        return (Long) uid;
    }

    private Long tryGetUserId(HttpServletRequest request) {
        try {
            return getUserId(request);
        } catch (Exception e) {
            return null;
        }
    }
}
