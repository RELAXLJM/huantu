package com.huantu.mapper;

import com.huantu.entity.Scenic;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 景点 Mapper
 */
public interface ScenicMapper {

    Scenic findById(@Param("id") Long id);

    /** 根据城市和类型搜索 */
    List<Scenic> search(@Param("cityCode") String cityCode,
                        @Param("poiType") String poiType,
                        @Param("keyword") String keyword);

    /**
     * 按城市精确查询（city 字段精确匹配，忽略"市"后缀差异），
     * 不做名称模糊匹配，避免"北京"命中广州的"北京路步行街"这类串城市问题
     */
    List<Scenic> findByCity(@Param("city") String city,
                            @Param("poiType") String poiType,
                            @Param("tag") String tag,
                            @Param("limit") Integer limit);

    /** 批量查询 */
    List<Scenic> findByIds(@Param("ids") List<Long> ids);

    /** 按城市统计景点数（返回 [{name:城市, value:数量}]） */
    List<Map<String, Object>> countByCity();

    /** 按类型统计景点数（返回 [{name:类型, value:数量}]） */
    List<Map<String, Object>> countByType();

    /** 管理端景点列表（不限条数，可按名称/城市关键字过滤） */
    List<Scenic> adminList(@Param("keyword") String keyword);

    int insert(Scenic scenic);

    int insertBatch(@Param("list") List<Scenic> list);

    int deleteById(@Param("id") Long id);

    int countAll();
}
