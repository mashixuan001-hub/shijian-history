package com.history.evidence.config;

import com.history.evidence.common.JwtUtil;
import com.history.evidence.common.UserContext;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录鉴权拦截器：解析 JWT 写入用户上下文
 * 放行规则：/api/auth/** 无需登录；/api/admin/** 需要管理员角色
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/auth/")) {
            return true;
        }
        // 允许公开 GET 浏览接口（列表/详情/统计，无需登录）；写操作一律需要登录
        boolean isGet = "GET".equalsIgnoreCase(request.getMethod());
        if (isGet && (uri.startsWith("/api/events")
                || uri.startsWith("/api/materials")
                || uri.startsWith("/api/claims")
                || uri.startsWith("/api/stats/")
                || uri.startsWith("/api/chain/public")
                || uri.startsWith("/api/comments")
                || uri.startsWith("/files/"))) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            write401(response, "未登录");
            return false;
        }
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Claims claims = JwtUtil.parse(token);
            Long userId = Long.valueOf(claims.get("userId").toString());
            String username = claims.get("username").toString();
            Integer role = Integer.valueOf(claims.get("role").toString());
            UserContext.set(userId, username, role);

            if (uri.startsWith("/api/admin/") && role != 3) {
                write401(response, "需要管理员权限");
                return false;
            }
            return true;
        } catch (Exception e) {
            write401(response, "登录已过期，请重新登录");
            return false;
        }
    }

    private void write401(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + msg + "\"}");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
