package com.huantu.controller;

import com.huantu.common.Result;
import com.huantu.entity.DeveloperProfile;
import com.huantu.mapper.DeveloperProfileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 开发者信息控制器
 * GET  公开（开发者介绍页展示）
 * PUT  仅管理员（登录拦截器校验 role=1）
 */
@RestController
@RequestMapping("/api/developer")
public class DeveloperController {

    private static final Long PROFILE_ID = 1L;

    @Autowired
    private DeveloperProfileMapper developerProfileMapper;

    /**
     * 获取开发者信息（公开）
     */
    @GetMapping("/info")
    public Result<DeveloperProfile> info() {
        DeveloperProfile profile = developerProfileMapper.findById(PROFILE_ID);
        if (profile == null) {
            // 未初始化时返回占位数据
            DeveloperProfile fallback = new DeveloperProfile();
            fallback.setId(PROFILE_ID);
            fallback.setName("寰途开发者");
            fallback.setEmail("developer@huantu.com");
            fallback.setTitle("全栈开发者 · 旅行爱好者");
            fallback.setIntro("你好，我是寰途的开发者。我热爱旅行，也热爱用代码把旅途中的美好装进这款应用。");
            return Result.success(fallback);
        }
        return Result.success(profile);
    }

    /**
     * 更新开发者信息（仅管理员，由 LoginInterceptor 校验角色）
     */
    @PutMapping("/info")
    public Result<Void> updateInfo(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String intro,
            @RequestParam(required = false) String avatarUrl,
            @RequestParam(required = false) String backgroundImages) {

        DeveloperProfile profile = new DeveloperProfile();
        profile.setId(PROFILE_ID);
        profile.setName(name);
        profile.setEmail(email);
        profile.setTitle(title);
        profile.setIntro(intro);
        profile.setAvatarUrl(avatarUrl);
        profile.setBackgroundImages(backgroundImages);

        DeveloperProfile exist = developerProfileMapper.findById(PROFILE_ID);
        if (exist == null) {
            developerProfileMapper.insert(profile);
        } else {
            developerProfileMapper.update(profile);
        }
        return Result.success("开发者信息已更新", null);
    }
}
