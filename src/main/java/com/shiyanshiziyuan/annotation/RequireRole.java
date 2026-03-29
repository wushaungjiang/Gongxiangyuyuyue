package com.shiyanshiziyuan.annotation;

import java.lang.annotation.*;

/**
 * 角色权限注解
 * 用于标记接口所需的角色权限
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    
    /**
     * 允许访问的角色列表
     * @return 角色数组
     */
    String[] value() default {};
    
    /**
     * 是否需要满足所有角色（AND逻辑），默认为false（OR逻辑）
     * @return true表示需要满足所有角色，false表示满足任一角色即可
     */
    boolean requireAll() default false;
}