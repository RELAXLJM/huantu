package com.huantu.mapper;

import com.huantu.entity.Comment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论 Mapper
 */
public interface CommentMapper {

    int insert(Comment comment);

    Comment findById(@Param("id") Long id);

    /** 顶层评论分页（parent_id IS NULL） */
    List<Comment> findTopLevel(@Param("postId") Long postId,
                               @Param("offset") int offset,
                               @Param("limit") int limit);

    /** 某顶层评论下的全部回复 */
    List<Comment> findReplies(@Param("parentId") Long parentId);

    /** 帖子顶层评论总数 */
    int countTopLevel(@Param("postId") Long postId);

    /** 更新点赞数 */
    int updateLikeCount(@Param("id") Long id, @Param("delta") int delta);

    int deleteById(@Param("id") Long id);

    /** 点赞 */
    int insertLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    int deleteLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    int countLike(@Param("commentId") Long commentId, @Param("userId") Long userId);
}
