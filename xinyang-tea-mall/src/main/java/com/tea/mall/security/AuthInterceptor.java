package com.tea.mall.security;

import com.tea.mall.entity.User;
import com.tea.mall.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final TokenService tokenService;

    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if ("OPTIONS".equals(method) || isPublicProductRead(path, method)) {
            return true;
        }

        String token = extractToken(request);
        User user = tokenService.verify(token);
        CurrentUser.set(user);

        boolean adminApi = path.startsWith("/api/admin")
                || ("GET".equals(method) && path.equals("/api/users"))
                || ("DELETE".equals(method) && path.startsWith("/api/users/"))
                || (path.startsWith("/api/products") && !"GET".equals(method));
        if (adminApi && !CurrentUser.isAdmin()) {
            throw new BusinessException("没有管理员权限");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        CurrentUser.clear();
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return request.getHeader("X-Auth-Token");
    }

    private boolean isPublicProductRead(String path, String method) {
        // 商品列表和详情允许未登录浏览，商品新增/修改/删除仍需要管理员权限
        return "GET".equals(method) && (path.equals("/api/products") || path.matches("/api/products/\\d+"));
    }
}
