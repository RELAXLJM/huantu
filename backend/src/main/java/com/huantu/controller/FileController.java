package com.huantu.controller;

import com.huantu.common.Result;
import com.huantu.service.ImageUploadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器（仅管理员可用，由 LoginInterceptor 校验 /api/admin/* 角色）
 */
@RestController
@RequestMapping("/api/admin/upload")
public class FileController {

    @Autowired
    private ImageUploadService imageUploadService;

    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return Result.success(imageUploadService.storeImage(file, request));
    }
}
