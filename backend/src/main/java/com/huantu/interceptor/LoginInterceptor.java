package com.huantu.interceptor;

import com.huantu.common.Result;
import com.huantu.common.ResultCode;
import com.huantu.entity.User;
import com.huantu.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * 登录拦截器：校验 Session 是否有效
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoginInterceptor.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // GET 请求的公开接口无需强制登录（草稿列表除外，需登录），
        // 但如果携带了有效 session，仍需解析 userId 存入 request，
        // 否则"帖子详情"等接口拿不到 currentUserId，会导致草稿（status=3，仅作者可见）被误判为不存在
        String path = request.getRequestURI();
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            if (path.startsWith("/api/explore")
                    || path.startsWith("/api/developer")
                    || path.startsWith("/api/comment")
                    || (path.startsWith("/api/post") && !path.equals("/api/post/drafts"))) {
                attachOptionalUser(request);
                return true;
            }
        }

        String sessionId = resolveSessionId(request);

        // 未提供 sessionId
        if (sessionId == null || sessionId.isEmpty()) {
            writeUnauthorized(response, "未登录");
            return false;
        }

        // 校验 Redis 中的 Session
        String sessionKey = "session:" + sessionId;
        Object userId = redisTemplate.opsForValue().get(sessionKey);
        if (userId == null) {
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }

        // 续期 Session（7天）
        redisTemplate.expire(sessionKey, 7, TimeUnit.DAYS);

        // 管理员接口需校验角色（登录接口除外，由 AdminController 自行校验）
        // 开发者信息的写入接口同样仅管理员可用
        if ((path.startsWith("/api/admin") && !path.equals("/api/admin/login"))
                || (path.startsWith("/api/developer") && !"GET".equalsIgnoreCase(request.getMethod()))) {
            User user = userMapper.findById(toLong(userId));
            if (user == null || user.getRole() == null || user.getRole() != 1) {
                writeForbidden(response, "无管理员权限");
                return false;
            }
        }

        // 将 userId 存入 request 属性，方便后续使用
        request.setAttribute("userId", userId);
        return true;
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.error(ResultCode.UNAUTHORIZED, message);
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(result));
    }

    private void writeForbidden(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.error(ResultCode.FORBIDDEN, message);
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(result));
    }

    /** 从 Header 或 Cookie 中获取 sessionId */
    private String resolveSessionId(HttpServletRequest request) {
        String sessionId = request.getHeader("X-Session-Id");
        if (sessionId == null || sessionId.isEmpty()) {
            jakarta.servlet.http.Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (jakarta.servlet.http.Cookie cookie : cookies) {
                    if ("sessionId".equals(cookie.getName())) {
                        sessionId = cookie.getValue();
                        break;
                    }
                }
            }
        }
        return sessionId;
    }

    /**
     * 公开 GET 接口的可选登录解析：
     * 带有效 session 时把 userId 存入 request 属性；未登录或 session 失效时静默放行
     */
    private void attachOptionalUser(HttpServletRequest request) {
        try {
            String sessionId = resolveSessionId(request);
            if (sessionId == null || sessionId.isEmpty()) return;
            Object userId = redisTemplate.opsForValue().get("session:" + sessionId);
            if (userId != null) {
                request.setAttribute("userId", userId);
            }
        } catch (Exception e) {
            // 可选鉴权失败不影响公开接口访问
            log.debug("公开接口可选登录解析失败: {}", e.getMessage());
        }
    }

    private Long toLong(Object userId) {
        if (userId instanceof Long) {
            return (Long) userId;
        }
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return Long.valueOf(userId.toString());
    }
}
