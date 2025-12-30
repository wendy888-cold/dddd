-- 将管理员密码更新为明文（密码：admin123）
-- 注意：明文密码仅用于开发环境，生产环境应使用加密密码
UPDATE `sys_user` 
SET `password` = 'admin123'
WHERE `username` = 'admin';

