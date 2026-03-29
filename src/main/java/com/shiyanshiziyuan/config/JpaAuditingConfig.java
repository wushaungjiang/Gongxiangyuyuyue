package com.shiyanshiziyuan.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/**
 * JPA审计配置类
 * 用于自动填充创建人、更新人、创建时间、更新时间等字段
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {

    /**
     * 审计提供者
     * 从请求上下文中获取当前操作用户
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

    /**
     * 审计提供者实现类
     */
    public static class AuditorAwareImpl implements AuditorAware<String> {

        @Override
        public Optional<String> getCurrentAuditor() {
            try {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    // 从请求头中获取当前用户名
                    String userName = attributes.getRequest().getHeader("X-User-Name");
                    if (userName != null && !userName.isEmpty()) {
                        return Optional.of(userName);
                    }
                }
            } catch (Exception e) {
                // 忽略异常，返回空
            }
            return Optional.of("system");
        }
    }

}