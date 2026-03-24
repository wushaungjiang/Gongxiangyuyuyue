package com.shiyanshiziyuan.interceptor;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色权限拦截器
 * 动态校验用户角色权限
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
public class RolePermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.debug("===== RolePermissionInterceptor 开始 =====");
        log.debug("请求URI: {}", request.getRequestURI());
        log.debug("请求方法: {}", request.getMethod());
        log.debug("请求路径: {}", request.getRequestURI());
        
        // 如果不是映射到方法，直接通过
        if (!(handler instanceof HandlerMethod)) {
            log.debug("不是HandlerMethod，直接通过");
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        log.debug("目标方法: {}.{}", handlerMethod.getBeanType().getSimpleName(), handlerMethod.getMethod().getName());

        // 获取方法上的注解
        RequireRole methodAnnotation = handlerMethod.getMethodAnnotation(RequireRole.class);
        log.debug("方法上的注解: {}", methodAnnotation);

        // 如果方法上没有注解，获取类上的注解
        RequireRole classAnnotation = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        log.debug("类上的注解: {}", classAnnotation);

        // 如果都没有注解，直接通过
        if (methodAnnotation == null && classAnnotation == null) {
            log.debug("没有@RequireRole注解，直接通过");
            return true;
        }

        // 优先使用方法上的注解
        RequireRole annotation = methodAnnotation != null ? methodAnnotation : classAnnotation;

        // 获取当前用户的认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("用户未认证，拒绝访问: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"用户未认证，请先登录\"}");
            return false;
        }

        // 获取用户拥有的角色
        Set<String> userRoles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        
        log.debug("用户角色: {}", userRoles);

        // 超级管理员拥有所有权限，直接通过
        if (userRoles.contains("ROLE_super_admin")) {
            log.debug("超级管理员绕过权限检查");
            return true;
        }

        // 获取注解中要求的角色
        String[] requiredRoles = annotation.value();
        boolean requireAll = annotation.requireAll();

        // 如果没有指定角色要求，直接通过
        if (requiredRoles.length == 0) {
            return true;
        }

        // 校验角色权限
        boolean hasPermission;
        if (requireAll) {
            // 需要拥有所有指定角色（添加ROLE_前缀进行匹配）
            Set<String> requiredRolesWithPrefix = Arrays.stream(requiredRoles)
                    .map(role -> "ROLE_" + role)
                    .collect(Collectors.toSet());
            hasPermission = userRoles.containsAll(requiredRolesWithPrefix);
        } else {
            // 只需拥有其中一个角色（添加ROLE_前缀进行匹配）
            hasPermission = Arrays.stream(requiredRoles)
                    .anyMatch(role -> userRoles.contains("ROLE_" + role));
        }

        if (!hasPermission) {
            log.warn("用户权限不足，所需角色：{}，用户角色：{}，请求路径：{}", Arrays.toString(requiredRoles), userRoles, request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"权限不足，无法访问该资源\"}");
            return false;
        }

        log.debug("权限校验通过，用户角色：{}", userRoles);
        return true;
    }

}
