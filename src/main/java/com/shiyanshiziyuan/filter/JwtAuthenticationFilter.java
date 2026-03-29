package com.shiyanshiziyuan.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.common.util.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;
    
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    
    // 白名单路径，不需要认证
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/users/register",
            "/api/users/login",
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/logout",
            "/api/captcha",
            "/api/public/**",
            "/api/safety-knowledge/public/**",
            "/api/announcements/public/**",
            "/api/files/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/webjars/**",
            "/doc.html",
            "/favicon.ico",
            "/error"
    );
    
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // 获取请求路径（去掉context-path）
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = requestURI;
        if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            path = requestURI.substring(contextPath.length());
        }
        log.debug("请求路径: {}, contextPath: {}, 实际路径: {}", requestURI, contextPath, path);
        
        // 检查是否是白名单路径
        if (isWhiteListed(path)) {
            log.debug("白名单路径，跳过认证: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // 从请求头中获取Token
        String token = resolveToken(request);

        if (!StringUtils.hasText(token)) {
            log.warn("请求未携带Token，拒绝访问: {}", requestURI);
            sendErrorResponse(response, "未登录或登录已过期，请重新登录", HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            // 验证Token并解析Claims
            if (!jwtUtils.validateToken(token)) {
                log.warn("Token无效或已过期，拒绝访问: {}", requestURI);
                sendErrorResponse(response, "登录已过期，请重新登录", HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            
            Claims claims = jwtUtils.getClaimsFromToken(token);

            // 从Claims中获取用户信息
            Long userId = claims.get("userId", Long.class);
            String userName = claims.get("userName", String.class);
            
            // 获取角色列表（支持多角色）
            List<String> roleKeys = jwtUtils.getRoleKeysFromToken(token);

            // 将用户信息存入请求属性，供后续使用
            request.setAttribute("claims", claims);
            request.setAttribute("userId", userId);
            request.setAttribute("userName", userName);
            request.setAttribute("roleKeys", roleKeys);

            // 创建认证对象并存入SecurityContext（支持多角色）
            List<SimpleGrantedAuthority> authorities = roleKeys.stream()
                    .map(roleKey -> new SimpleGrantedAuthority("ROLE_" + roleKey))
                    .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("JWT认证成功，用户ID：{}，用户名：{}，角色：{}", userId, userName, roleKeys);
        } catch (Exception e) {
            log.error("JWT认证失败：{}", e.getMessage());
            SecurityContextHolder.clearContext();
            sendErrorResponse(response, "认证失败，请重新登录", HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        filterChain.doFilter(request, response);
    }
    
    /**
     * 判断路径是否在白名单中
     */
    private boolean isWhiteListed(String path) {
        // 确保 path 以 / 开头
        if (path == null) {
            return false;
        }
        
        // 标准化路径：移除末尾的斜杠
        String normalizedPath = path.endsWith("/") && path.length() > 1 
                ? path.substring(0, path.length() - 1) 
                : path;
        
        // 检查是否匹配白名单
        for (String whitePath : WHITE_LIST) {
            if (pathMatcher.match(whitePath, normalizedPath)) {
                log.debug("路径 {} 匹配白名单规则: {}", normalizedPath, whitePath);
                return true;
            }
        }
        
        log.debug("路径 {} 不在白名单中", normalizedPath);
        return false;
    }
    
    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message, int status) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.error(status, message);
        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 从请求头中解析Token
     * 
     * @param request HTTP请求
     * @return Token字符串
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }

}