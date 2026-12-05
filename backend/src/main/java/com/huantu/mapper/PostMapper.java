package com.huantu.mapper;

import com.huantu.entity.Post;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 帖子 Mapper
 */
public interface PostMapper {

    int insert(Post post);

    Post findById(@Param("id") Long id);

    List<Post> findList(@Param("cityCode") String cityCode,
                        @Param("offset") int offset,
                        @Param("limit") int limit);

    /** 查询某用户的草稿列表（status=3） */
    List<Post> findDrafts(@Param("userId") Long userId);

    int updateById(Post post);

    /** 更新互动计数 */
    int updateCount(@Param("id") Long id,
                    @Param("field") String field,
                    @Param("delta") int delta);

    int deleteById(@Param("id") Long id);

    int countAll();

    /** 按月统计发布帖子数（返回 [{month:'YYYY-MM', cnt:N}]） */
    List<Map<String, Object>> countByMonth();

    // ==================== 管理端审核 ====================

    /**
     * 管理端分页帖子列表（含作者昵称，始终排除草稿）
     * @param statusList 为空时查全部非草稿状态；否则按状态过滤
     */
    List<Map<String, Object>> findPageAdmin(@Param("statusList") List<Integer> statusList,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);

    int countPageAdmin(@Param("statusList") List<Integer> statusList);

    /** 审核通过：仅对审核中(status=1)的帖子生效，置为正常(status=0) */
    int approve(@Param("id") Long id);

    /** 审核驳回：仅对审核中(status=1)的帖子生效，置为下架(status=2) */
    int reject(@Param("id") Long id);
}
