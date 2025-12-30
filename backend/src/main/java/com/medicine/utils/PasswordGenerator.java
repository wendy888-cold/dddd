package com.medicine.utils;

/**
 * 密码生成工具类（用于生成 BCrypt 哈希值）
 * 运行此类的 main 方法可以生成指定密码的 BCrypt 哈希值
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        String password = "admin123";
        String encodedPassword = SecurityUtil.encodePassword(password);
        System.out.println("原始密码: " + password);
        System.out.println("BCrypt 哈希值: " + encodedPassword);
        System.out.println("\n请使用以下 SQL 更新数据库:");
        System.out.println("UPDATE sys_user SET password = '" + encodedPassword + "' WHERE username = 'admin';");
    }
}

