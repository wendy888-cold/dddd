-- 为药品表添加适用症字段
USE medicine_db;

ALTER TABLE `medicine` 
ADD COLUMN `indication` VARCHAR(500) DEFAULT NULL COMMENT '适用症' 
AFTER `description`;

