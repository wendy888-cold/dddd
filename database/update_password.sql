-- 更新管理员密码为 BCrypt 加密后的密码（原始密码：admin123）
-- 这个 BCrypt 哈希值由系统自动生成，对应密码：admin123
UPDATE `sys_user` 
SET `password` = '$2a$10$WCqPU9JVKt1WsYdTavBMkeWMbwvxNznmYEneQFEZCsd.xYBIbuGSK'
WHERE `username` = 'admin';

