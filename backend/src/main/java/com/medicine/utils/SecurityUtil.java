package com.medicine.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 安全工具类
 */
public class SecurityUtil {
    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 加密密码（明文模式下直接返回原密码）
     */
    public static String encodePassword(String rawPassword) {
        // 明文模式：直接返回原密码
        return rawPassword;
        // 如果需要 BCrypt 加密，取消下面的注释
        // return passwordEncoder.encode(rawPassword);
    }

    /**
     * 验证密码（支持明文和 BCrypt 两种方式）
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        
        // 如果存储的密码是 BCrypt 格式（以 $2a$, $2b$, $2y$ 开头），使用 BCrypt 验证
        if (encodedPassword.startsWith("$2a$") || 
            encodedPassword.startsWith("$2b$") || 
            encodedPassword.startsWith("$2y$")) {
            try {
                return passwordEncoder.matches(rawPassword, encodedPassword);
            } catch (Exception e) {
                // BCrypt 验证失败，尝试明文比较
                return rawPassword.equals(encodedPassword);
            }
        }
        
        // 否则进行明文比较
        return rawPassword.equals(encodedPassword);
    }
}


