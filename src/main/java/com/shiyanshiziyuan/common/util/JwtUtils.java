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
import java.util.Collections;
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
     * 从Token中获取角色列表
     * 
     * @param token JWT Token
     * @return 角色列表
     */
    public List<String> getRoleKeysFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Object rolesObj = claims.get("roleKeys");
            
            if (rolesObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> roles = (List<String>) rolesObj;
                log.debug("从Token中解析到角色: {}", roles);
                return roles;
            } else if (rolesObj instanceof String) {
                // 兼容旧版本：单个角色字符串
                String role = (String) rolesObj;
                log.debug("从Token中解析到单个角色: {}", role);
                return Collections.singletonList(role);
            }
            
            // 兼容旧版本：尝试从 roleKey 字段获取
            String singleRole = claims.get("roleKey", String.class);
            if (singleRole != null) {
                log.debug("从Token中解析到单个角色(roleKey): {}", singleRole);
                return Collections.singletonList(singleRole);
            }
            
            log.warn("Token中未找到角色信息");
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("解析Token角色失败: {}", e.getMessage());
            return Collections.emptyList();
        }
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