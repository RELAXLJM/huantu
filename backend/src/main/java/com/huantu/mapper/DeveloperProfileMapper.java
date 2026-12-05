package com.huantu.mapper;

import com.huantu.entity.DeveloperProfile;
import org.apache.ibatis.annotations.Param;

/**
 * 开发者信息 Mapper
 */
public interface DeveloperProfileMapper {

    /** 查询开发者信息（单例 id=1） */
    DeveloperProfile findById(@Param("id") Long id);

    /** 插入开发者信息 */
    int insert(DeveloperProfile profile);

    /** 更新开发者信息 */
    int update(DeveloperProfile profile);
}
