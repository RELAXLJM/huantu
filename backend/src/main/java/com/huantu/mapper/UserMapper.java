package com.huantu.mapper;

import com.huantu.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户 Mapper 接口
 */
public interface UserMapper {

    /** 根据手机号查询用户 */
    User findByPhone(@Param("phone") String phone);

    /** 根据ID查询用户 */
    User findById(@Param("id") Long id);

    /** 根据用户名查询用户 */
    User findByNickname(@Param("nickname") String nickname);

    /** 插入用户 */
    int insert(User user);

    /** 更新用户信息 */
    int updateById(User user);

    /** 统计用户的路线数 */
    int countRoutes(@Param("userId") Long userId);

    /** 统计总用户数 */
    int countAll();

    /** 按月统计注册用户数（返回 [{month:'YYYY-MM', cnt:N}]） */
    List<Map<String, Object>> countByMonth();

    /** 管理端分页用户列表（不含密码等敏感字段） */
    List<Map<String, Object>> findPage(@Param("offset") int offset,
                                       @Param("limit") int limit,
                                       @Param("keyword") String keyword);

    /** 管理端用户计数（可按昵称/手机号过滤） */
    int countFiltered(@Param("keyword") String keyword);
}
