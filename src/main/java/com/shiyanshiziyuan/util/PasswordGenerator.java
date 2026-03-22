package com.shiyanshiziyuan.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码生成工具类
 * 用于生成BCrypt加密的密码
 * 
 * @author deqi1
 * @since 2026-03-12
 */
public class PasswordGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成admin123的BCrypt密码
        String password = "admin123";
        String encodedPassword = encoder.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("加密后密码: " + encodedPassword);
        System.out.println();
        System.out.println("请在SQL脚本中使用以下密码值：");
        System.out.println(encodedPassword);
        
        // 验证密码是否正确
        boolean matches = encoder.matches(password, encodedPassword);
        System.out.println();
        System.out.println("密码验证结果: " + matches);
    }
}
