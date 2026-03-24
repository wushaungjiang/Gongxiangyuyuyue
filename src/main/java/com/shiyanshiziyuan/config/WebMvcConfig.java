package com.shiyanshiziyuan.config;

import com.shiyanshiziyuan.interceptor.RolePermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private RolePermissionInterceptor rolePermissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册角色权限拦截器，拦截所有API请求
        registry.addInterceptor(rolePermissionInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/logout",
                        "/api/users/login",
                        "/api/users/register",
                        "/api/captcha",
                        "/api/public/**",
                        "/api/safety-knowledge/public/**",
                        "/api/announcements/public/**"
                );
    }
}