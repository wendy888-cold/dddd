-- 删除药品表中的字段：通用名称、国药准字、进价、换算率
-- 执行前请备份数据库
-- 注意：如果字段不存在，会报错，可以忽略继续执行

USE medicine_db;

-- 删除通用名称字段
ALTER TABLE `medicine` DROP COLUMN `generic_name`;

-- 删除国药准字字段
ALTER TABLE `medicine` DROP COLUMN `national_standard`;

-- 删除进价字段
ALTER TABLE `medicine` DROP COLUMN `purchase_price`;

-- 删除换算率字段
ALTER TABLE `medicine` DROP COLUMN `conversion_rate`;

