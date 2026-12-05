package com.huantu.util;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import org.lionsoul.ip2region.service.Config;
import org.lionsoul.ip2region.service.Ip2Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * IP 属地查询工具（基于 ip2region 离线库，仅 IPv4）
 */
@Component
public class IpRegionUtil {

    private static final Logger log = LoggerFactory.getLogger(IpRegionUtil.class);

    private Ip2Region ip2Region;

    @PostConstruct
    public void init() {
        try {
            File xdbFile = resolveXdbFile();
            Config v4Config = Config.custom()
                    .setCachePolicy(Config.VIndexCache) // 只缓存向量索引，低内存
                    .setSearchers(8)
                    .setXdbPath(xdbFile.getAbsolutePath())
                    .asV4();
            ip2Region = Ip2Region.create(v4Config, null);
            log.info("ip2region 初始化成功: {}", xdbFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("ip2region 初始化失败，IP 属地将显示为未知", e);
            ip2Region = null;
        }
    }

    private File resolveXdbFile() throws Exception {
        ClassPathResource resource = new ClassPathResource("ip2region/ip2region_v4.xdb");
        // 开发环境 classpath 为文件目录，可直接取文件；jar 内运行时复制到临时文件
        try {
            return resource.getFile();
        } catch (Exception e) {
            File temp = File.createTempFile("ip2region_v4", ".xdb");
            temp.deleteOnExit();
            try (InputStream is = resource.getInputStream()) {
                Files.copy(is, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return temp;
        }
    }

    /**
     * 获取客户端真实 IP
     */
    public String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int idx = ip.indexOf(',');
            if (idx > 0) ip = ip.substring(0, idx);
            return ip.trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * 根据请求获取省份（如"广东"）；本地/内网返回"本地"，失败返回 null
     */
    public String getProvince(HttpServletRequest request) {
        return getProvince(getClientIp(request));
    }

    public String getProvince(String ip) {
        if (ip2Region == null || ip == null || ip.isEmpty()) return null;
        if (isLocalIp(ip)) return "本地";
        try {
            String region = ip2Region.search(ip);
            if (region == null || region.isEmpty()) return null;
            // 新版返回格式：国家|省份|城市|ISP
            String[] parts = region.split("\\|");
            String province = parts.length >= 2 ? parts[1] : "";
            if (province.isEmpty() || "0".equals(province)) {
                province = parts.length >= 3 ? parts[2] : "";
            }
            if (province.isEmpty() || "0".equals(province)) return null;
            return province;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isLocalIp(String ip) {
        if (ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1") || ip.equals("localhost")) return true;
        if (ip.startsWith("127.") || ip.startsWith("10.") || ip.startsWith("192.168.")) return true;
        if (ip.startsWith("172.")) {
            String[] seg = ip.split("\\.");
            if (seg.length >= 2) {
                try {
                    int second = Integer.parseInt(seg[1]);
                    if (second >= 16 && second <= 31) return true;
                } catch (NumberFormatException ignored) { /* ignore */ }
            }
        }
        return false;
    }

    @PreDestroy
    public void destroy() {
        if (ip2Region != null) {
            try { ip2Region.close(); } catch (Exception e) { /* ignore */ }
        }
    }
}
