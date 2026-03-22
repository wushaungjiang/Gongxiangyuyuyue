package com.shiyanshiziyuan.filter;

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
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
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

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 从请求头中获取Token
        String token = resolveToken(request);

        if (StringUtils.hasText(token)) {
            try {
                // 验证Token并解析Claims
                if (jwtUtils.validateToken(token)) {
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

                    log.info("JWT认证成功，用户ID：{}，用户名：{}，角色：{}，权限：{}", userId, userName, roleKeys, authorities);
                }
            } catch (Exception e) {
                log.error("JWT认证失败：{}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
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