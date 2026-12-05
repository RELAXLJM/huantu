package com.huantu.service;

import com.huantu.dto.response.ScenicVO;
import com.huantu.entity.Scenic;
import com.huantu.mapper.ScenicMapper;
import com.huantu.service.AmapService.WeatherInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 主页/探索业务逻辑
 */
@Service
public class ExploreService {

    private static final Logger log = LoggerFactory.getLogger(ExploreService.class);

    @Autowired
    private ScenicMapper scenicMapper;

    @Autowired
    private AmapService amapService;

    /**
     * 周边热门景点（根据城市）
     */
    public List<ScenicVO> getNearby(String city, Integer limit) {
        if (limit == null || limit <= 0) limit = 10;
        // 按城市精确匹配（此前用关键字模糊搜索，导致"北京"会命中广州的"北京路步行街"）
        List<Scenic> scenics = scenicMapper.findByCity(city, null, null, limit);
        return scenics.stream()
                .sorted(enrichedFirst())
                .limit(limit)
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 天气查询
     */
    public WeatherInfo getWeather(String cityCode) {
        return amapService.getWeather(cityCode);
    }

    /**
     * 城市必玩榜单（按评分排序）
     */
    public List<ScenicVO> getRankings(String city, String tag, Integer limit) {
        if (limit == null || limit <= 0) limit = 5;

        // 按城市精确匹配 + 标签过滤
        List<Scenic> scenics = scenicMapper.findByCity(city, null, tag, limit);
        return scenics.stream()
                .sorted(enrichedFirst())
                .limit(limit)
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 搜索景点（本地DB → 腾讯地图API全国搜索回退）
     */
    public List<ScenicVO> search(String cityCode, String keyword, String poiType) {
        List<Scenic> scenics = scenicMapper.search(cityCode, poiType, keyword);
        if (!scenics.isEmpty()) {
            return scenics.stream().map(this::toVO).collect(Collectors.toList());
        }
        // 本地无结果 → 调用腾讯地图全国搜索
        List<AmapService.PoiInfo> pois = amapService.searchNationwide(keyword);
        return pois.stream().map(this::poiToVO).collect(Collectors.toList());
    }

    /**
     * 景点详情
     */
    public ScenicVO getById(Long id) {
        Scenic s = scenicMapper.findById(id);
        return s == null ? null : toVO(s);
    }

    /**
     * 基于GPS的周边热门景点
     */
    public List<ScenicVO> getNearbyByGps(double lng, double lat, Integer limit) {
        if (limit == null || limit <= 0) limit = 10;
        List<AmapService.PoiInfo> pois = amapService.searchAround(lng, lat, "旅游景点");
        return pois.stream()
                .limit(limit)
                .map(this::poiToVO)
                .collect(Collectors.toList());
    }

    /**
     * 富化完整度排序：图片/评分/标签/电话越完整越靠前，其次按评分降序
     */
    private java.util.Comparator<Scenic> enrichedFirst() {
        return (a, b) -> {
            int c = Integer.compare(enrichedScore(b), enrichedScore(a));
            if (c != 0) return c;
            double ra = a.getRating() != null ? a.getRating() : 0;
            double rb = b.getRating() != null ? b.getRating() : 0;
            return Double.compare(rb, ra);
        };
    }

    private int enrichedScore(Scenic s) {
        int score = 0;
        if (s.getImages() != null && !s.getImages().isEmpty()) score++;
        if (s.getRating() != null && s.getRating() > 0) score++;
        if (s.getTag() != null && !s.getTag().isEmpty()) score++;
        if (s.getTel() != null && !s.getTel().isEmpty()) score++;
        return score;
    }

    private ScenicVO poiToVO(AmapService.PoiInfo poi) {
        ScenicVO vo = new ScenicVO();
        vo.setName(poi.getName());
        vo.setPoiType(poi.getPoiType());
        vo.setLongitude(poi.getLongitude());
        vo.setLatitude(poi.getLatitude());
        vo.setAddress(poi.getAddress());
        vo.setCity(poi.getCityName());
        vo.setRating(poi.getRating() != null ? poi.getRating() : 0.0);
        vo.setImages(poi.getImages());
        return vo;
    }

    private ScenicVO toVO(Scenic s) {
        ScenicVO vo = new ScenicVO();
        vo.setId(s.getId());
        vo.setName(s.getName());
        vo.setPoiType(s.getPoiType());
        vo.setLongitude(s.getLongitude());
        vo.setLatitude(s.getLatitude());
        vo.setAddress(s.getAddress());
        vo.setCity(s.getCity());
        vo.setCityCode(s.getCityCode());
        vo.setRating(s.getRating());
        vo.setImages(s.getImages());
        vo.setOpenTime(s.getOpenTime());
        vo.setPriceInfo(s.getPriceInfo());
        vo.setTel(s.getTel());
        vo.setTag(s.getTag());
        return vo;
    }
}
