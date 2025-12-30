-- 删除药品表中的字段：通用名称、国药准字、进价、换算率（安全版本，兼容所有MySQL版本）
-- 执行前请备份数据库
-- 如果字段不存在，会报错但不会影响其他字段的删除

USE medicine_db;

-- 方法1：直接删除（如果字段不存在会报错，可以忽略）
-- 删除通用名称字段
ALTER TABLE `medicine` DROP COLUMN `generic_name`;

-- 删除国药准字字段
ALTER TABLE `medicine` DROP COLUMN `national_standard`;

-- 删除进价字段
ALTER TABLE `medicine` DROP COLUMN `purchase_price`;

-- 删除换算率字段
ALTER TABLE `medicine` DROP COLUMN `conversion_rate`;

-- 方法2：如果上面的方法报错，可以使用存储过程（适用于MySQL 5.5+）
-- 取消下面的注释来使用存储过程方式

/*
DELIMITER $$

DROP PROCEDURE IF EXISTS drop_column_if_exists$$

CREATE PROCEDURE drop_column_if_exists(
    IN tableName VARCHAR(128),
    IN columnName VARCHAR(128)
)
BEGIN
    DECLARE columnExists INT DEFAULT 0;
    
    SELECT COUNT(*) INTO columnExists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = tableName
      AND COLUMN_NAME = columnName;
    
    IF columnExists > 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', tableName, '` DROP COLUMN `', columnName, '`');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$

DELIMITER ;

-- 使用存储过程删除字段
CALL drop_column_if_exists('medicine', 'generic_name');
CALL drop_column_if_exists('medicine', 'national_standard');
CALL drop_column_if_exists('medicine', 'purchase_price');
CALL drop_column_if_exists('medicine', 'conversion_rate');

-- 删除存储过程
DROP PROCEDURE IF EXISTS drop_column_if_exists;
*/

