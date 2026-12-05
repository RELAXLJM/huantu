package com.huantu.service;

import com.huantu.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

/**
 * 图片上传公共服务：供管理员上传与普通用户发帖上传共用
 * 校验类型/扩展名，UUID 命名，存储到本地 uploads 目录，返回可访问 URL
 */
@Service
public class ImageUploadService {

    private static final Logger log = LoggerFactory.getLogger(ImageUploadService.class);

    @Value("${huantu.upload-dir:uploads}")
    private String uploadDir;

    /**
     * 存储图片并返回访问 URL
     */
    public String storeImage(MultipartFile file, HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件为空");
        }

        // 仅允许图片类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(400, "仅支持图片文件");
        }

        String original = file.getOriginalFilename();
        String ext = ".jpg";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.')).toLowerCase();
        }
        // 限制扩展名
        if (!ext.matches("\\.(jpg|jpeg|png|gif|webp|bmp)")) {
            ext = ".jpg";
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        // 用绝对路径，避免 Tomcat 将相对路径解析到临时 work 目录
        File dir = new File(uploadDir).getAbsoluteFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            File dest = new File(dir, filename);
            file.transferTo(dest);
        } catch (Exception e) {
            log.error("文件上传失败: uploadDir={}, original={}, err={}", dir.getAbsolutePath(), original, e.toString(), e);
            throw new BusinessException(500, "上传失败，请稍后重试");
        }

        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        return baseUrl + "/uploads/" + filename;
    }
}
