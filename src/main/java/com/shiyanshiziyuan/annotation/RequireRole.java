package com.shiyanshiziyuan.annotation;

import java.lang.annotation.*;

/**
 * 角色权限注解
 * 用于标注接口所需的角色权限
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
     * 支持多个角色，满足其中一个即可访问
     * 
     * @return 角色列表
     */
    String[] value() default {};

    /**
     * 是否需要满足所有角色
     * true: 需要拥有所有指定角色
     * false: 只需拥有其中一个角色
     * 
     * @return 是否需要所有角色
     */
    boolean requireAll() default false;

}