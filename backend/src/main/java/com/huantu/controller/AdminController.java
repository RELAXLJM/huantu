package com.huantu.controller;

import com.huantu.common.Result;
import com.huantu.common.ResultCode;
import com.huantu.dto.request.LoginRequest;
import com.huantu.entity.Scenic;
import com.huantu.mapper.PostMapper;
import com.huantu.mapper.RouteMapper;
import com.huantu.mapper.ScenicMapper;
import com.huantu.mapper.UserMapper;
import com.huantu.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private ScenicMapper scenicMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RouteMapper routeMapper;

    @Autowired
    private UserService userService;

    /**
     * 管理员登录（仅允许 role=1 账号）
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        Map<String, Object> data = userService.adminLogin(req);
        return Result.success("登录成功", data);
    }

    /**
     * 数据看板
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.countAll());
        data.put("postCount", postMapper.countAll());
        data.put("scenicCount", scenicMapper.countAll());
        data.put("routeCount", routeMapper.countAll());
        // 景点城市分布
        data.put("scenicByCity", scenicMapper.countByCity());
        // 景点类型占比
        data.put("scenicByType", scenicMapper.countByType());
        // 内容增长趋势（近6个月）
        data.put("growth", buildGrowth());
        return Result.success(data);
    }

    /**
     * 构建近6个月用户/路线/帖子增长趋势
     */
    private Map<String, Object> buildGrowth() {
        Map<String, Integer> userM = toMonthMap(userMapper.countByMonth());
        Map<String, Integer> routeM = toMonthMap(routeMapper.countByMonth());
        Map<String, Integer> postM = toMonthMap(postMapper.countByMonth());

        YearMonth now = YearMonth.now();
        List<String> months = new ArrayList<>();
        List<Integer> user = new ArrayList<>();
        List<Integer> route = new ArrayList<>();
        List<Integer> post = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = now.minusMonths(i);
            String key = ym.toString(); // YYYY-MM
            months.add(ym.getMonthValue() + "月");
            user.add(userM.getOrDefault(key, 0));
            route.add(routeM.getOrDefault(key, 0));
            post.add(postM.getOrDefault(key, 0));
        }

        Map<String, Object> growth = new HashMap<>();
        growth.put("months", months);
        growth.put("user", user);
        growth.put("route", route);
        growth.put("post", post);
        return growth;
    }

    /** 把 [{month,cnt}] 转成 {month:cnt} */
    private Map<String, Integer> toMonthMap(List<Map<String, Object>> rows) {
        Map<String, Integer> m = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                Object mo = r.get("month");
                Object c = r.get("cnt");
                if (mo != null) {
                    m.put(mo.toString(), c == null ? 0 : ((Number) c).intValue());
                }
            }
        }
        return m;
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        postMapper.deleteById(id);
        return Result.success("帖子已删除", null);
    }

    /**
     * 管理端帖子分页列表（帖子审核用，始终排除草稿）
     * @param status pending=待审核(1) / reviewed=已审核(0通过,2驳回) / all=全部
     */
    @GetMapping("/post/list")
    public Result<Map<String, Object>> postList(
            @RequestParam(defaultValue = "pending") String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
        if (page < 1) page = 1;

        List<Integer> statusList = switch (status) {
            case "pending" -> List.of(1);        // 待审核
            case "reviewed" -> List.of(0, 2);    // 已审核（通过/驳回）
            case "all" -> null;                  // 全部（不含草稿）
            default -> List.of(1);
        };

        Map<String, Object> data = new HashMap<>();
        data.put("list", postMapper.findPageAdmin(statusList, (page - 1) * pageSize, pageSize));
        data.put("total", postMapper.countPageAdmin(statusList));
        return Result.success(data);
    }

    /**
     * 审核通过：帖子置为正常状态，正式发布到社区
     */
    @PostMapping("/post/{id}/approve")
    public Result<Void> approvePost(@PathVariable Long id) {
        int rows = postMapper.approve(id);
        if (rows == 0) {
            return Result.error(ResultCode.POST_NOT_FOUND, "帖子不存在或不在待审核状态");
        }
        return Result.success("审核通过，帖子已发布到社区", null);
    }

    /**
     * 审核驳回：帖子置为下架状态，不在社区展示
     */
    @PostMapping("/post/{id}/reject")
    public Result<Void> rejectPost(@PathVariable Long id) {
        int rows = postMapper.reject(id);
        if (rows == 0) {
            return Result.error(ResultCode.POST_NOT_FOUND, "帖子不存在或不在待审核状态");
        }
        return Result.success("已驳回，帖子不会展示在社区", null);
    }

    /**
     * 添加景点
     */
    @PostMapping("/scenic")
    public Result<Void> addScenic(@RequestBody Scenic scenic) {
        scenicMapper.insert(scenic);
        return Result.success("景点已添加", null);
    }

    /**
     * 删除景点
     */
    @DeleteMapping("/scenic/{id}")
    public Result<Void> deleteScenic(@PathVariable Long id) {
        scenicMapper.deleteById(id);
        return Result.success("景点已删除", null);
    }

    /**
     * 管理端分页用户列表（不含密码等敏感字段）
     */
    @GetMapping("/user/list")
    public Result<Map<String, Object>> userList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
        if (page < 1) page = 1;
        Map<String, Object> data = new HashMap<>();
        data.put("list", userMapper.findPage((page - 1) * pageSize, pageSize, keyword));
        data.put("total", userMapper.countFiltered(keyword));
        return Result.success(data);
    }

    /**
     * 管理端分页路线列表（含用户昵称）
     */
    @GetMapping("/route/list")
    public Result<Map<String, Object>> routeList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
        if (page < 1) page = 1;
        Map<String, Object> data = new HashMap<>();
        data.put("list", routeMapper.findPageAdmin((page - 1) * pageSize, pageSize, keyword));
        data.put("total", routeMapper.countAdmin(keyword));
        return Result.success(data);
    }

    /**
     * 景点列表（管理用，返回全部匹配数据）
     */
    @GetMapping("/scenic/list")
    public Result<java.util.List<Scenic>> scenicList(
            @RequestParam(required = false) String keyword) {
        java.util.List<Scenic> list = scenicMapper.adminList(keyword);
        return Result.success(list);
    }
}
