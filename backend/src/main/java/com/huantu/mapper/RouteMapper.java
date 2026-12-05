package com.huantu.mapper;

import com.huantu.entity.Route;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 路线 Mapper
 */
public interface RouteMapper {

    int insert(Route route);

    Route findById(@Param("id") Long id);

    List<Route> findByUserId(@Param("userId") Long userId,
                             @Param("status") Integer status);

    int updateById(Route route);

    int deleteById(@Param("id") Long id);

    int countByUserId(@Param("userId") Long userId);

    int countAll();

    /** 按月统计生成路线数（返回 [{month:'YYYY-MM', cnt:N}]） */
    List<Map<String, Object>> countByMonth();

    /** 管理端分页路线列表（含用户昵称） */
    List<Map<String, Object>> findPageAdmin(@Param("offset") int offset,
                                            @Param("limit") int limit,
                                            @Param("keyword") String keyword);

    /** 管理端路线计数（可按标题/目的地过滤） */
    int countAdmin(@Param("keyword") String keyword);
}
