package com.huantu.controller;

import com.huantu.common.Result;
import com.huantu.service.ImageUploadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 通用上传控制器：登录用户即可使用（无需管理员），供社区发帖上传图片
 * 路径 /api/common/upload 会被 LoginInterceptor 校验登录态（需携带 sessionId）
 */
@RestController
@RequestMapping("/api/common")
public class CommonUploadController {

    @Autowired
    private ImageUploadService imageUploadService;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return Result.success(imageUploadService.storeImage(file, request));
    }
}
