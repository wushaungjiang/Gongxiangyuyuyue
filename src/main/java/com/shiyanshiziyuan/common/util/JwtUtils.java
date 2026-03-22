package com.shiyanshiziyuan.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JWT工具类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成密钥
     */
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT令牌（单个角色）
     *
     * @param userId   用户ID
     * @param userName 用户名
     * @param roleKey  角色标识
     * @return JWT令牌
     */
    public String generateToken(Long userId, String userName, String roleKey) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("userName", userName);
        claims.put("roleKey", roleKey);
        return createToken(claims, userName);
    }

    /**
     * 生成JWT令牌（多个角色）
     *
     * @param userId    用户ID
     * @param userName  用户名
     * @param roleKeys  角色标识列表
     * @return JWT令牌
     */
    public String generateToken(Long userId, String userName, List<String> roleKeys) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("userName", userName);
        claims.put("roleKeys", roleKeys);
        // 兼容旧逻辑：同时存储第一个角色到 roleKey
        if (roleKeys != null && !roleKeys.isEmpty()) {
            claims.put("roleKey", roleKeys.get(0));
        }
        return createToken(claims, userName);
    }

    /**
     * 创建JWT令牌
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 从JWT令牌中获取用户名
     */
    public String getUserNameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 从JWT令牌中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从JWT令牌中获取角色标识（兼容旧版本）
     */
    public String getRoleKeyFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("roleKey", String.class);
    }

    /**
     * 从JWT令牌中获取角色标识列表
     */
    @SuppressWarnings("unchecked")
    public List<String> getRoleKeysFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        List<String> roleKeys = claims.get("roleKeys", List.class);
        if (roleKeys != null) {
            return roleKeys;
        }
        // 兼容旧版本：如果没有 roleKeys，尝试从 roleKey 获取
        String roleKey = claims.get("roleKey", String.class);
        if (roleKey != null) {
            return List.of(roleKey);
        }
        return List.of();
    }

    /**
     * 从JWT令牌中获取所有声明
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证JWT令牌是否有效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.error("JWT令牌验证失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断JWT令牌是否过期
     */
    private boolean isTokenExpired(String token) {
        Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * 从JWT令牌中获取过期时间
     */
    private Date getExpirationDateFromToken(String token) {
        return getClaimsFromToken(token).getExpiration();
    }

    /**
     * 刷新JWT令牌
     */
    public String refreshToken(String token) {
        Claims claims = getClaimsFromToken(token);
        claims.put("iat", new Date());
        return createToken(claims, claims.getSubject());
    }

    /**
     * 从请求中获取当前用户ID
     */
    public Long getCurrentUserId(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (StringUtils.hasText(token)) {
            return getUserIdFromToken(token);
        }
        return null;
    }

    /**
     * 从当前请求上下文中获取用户ID
     * 无需传入HttpServletRequest参数，自动从RequestContextHolder获取
     */
    public Long getCurrentUserId() {
        String token = getTokenFromCurrentRequest();
        if (StringUtils.hasText(token)) {
            return getUserIdFromToken(token);
        }
        return null;
    }

    /**
     * 从当前请求上下文中获取Token
     */
    public String getTokenFromCurrentRequest() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return getTokenFromRequest(attributes.getRequest());
            }
        } catch (Exception e) {
            log.error("从当前请求获取Token失败：{}", e.getMessage());
        }
        return null;
    }

    /**
     * 从请求头中获取Token
     */
    public String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 解析Token
     */
    public Claims parseToken(String token) {
        return getClaimsFromToken(token);
    }

}