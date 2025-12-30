-- 智慧医药管理平台扩展功能数据库脚本

USE medicine_db;

-- 24. 客户表（患者/合作机构）
CREATE TABLE IF NOT EXISTS `customer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `customer_code` VARCHAR(50) NOT NULL COMMENT '客户编码',
  `customer_name` VARCHAR(100) NOT NULL COMMENT '客户名称',
  `customer_type` VARCHAR(20) NOT NULL COMMENT '客户类型：PATIENT-患者，INSTITUTION-合作机构',
  `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号（患者）',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `is_member` TINYINT DEFAULT 0 COMMENT '是否会员：0-否，1-是',
  `member_level` VARCHAR(20) DEFAULT NULL COMMENT '会员等级',
  `member_discount` DECIMAL(5,2) DEFAULT 1.00 COMMENT '会员折扣',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_code` (`customer_code`),
  KEY `idx_customer_type` (`customer_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 25. 处方表
CREATE TABLE IF NOT EXISTS `prescription` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `prescription_no` VARCHAR(50) NOT NULL COMMENT '处方编号',
  `customer_id` BIGINT NOT NULL COMMENT '患者ID',
  `doctor_name` VARCHAR(50) DEFAULT NULL COMMENT '医生姓名',
  `hospital_name` VARCHAR(100) DEFAULT NULL COMMENT '医院名称',
  `diagnosis` VARCHAR(500) DEFAULT NULL COMMENT '诊断',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待审核，APPROVED-已审核，REJECTED-已拒绝，CANCELLED-已作废',
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核药师ID',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_prescription_no` (`prescription_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

-- 26. 处方明细表
CREATE TABLE IF NOT EXISTS `prescription_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `prescription_id` BIGINT NOT NULL COMMENT '处方ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `quantity` INT NOT NULL COMMENT '数量',
  `usage` VARCHAR(200) DEFAULT NULL COMMENT '用法用量',
  `frequency` VARCHAR(100) DEFAULT NULL COMMENT '频次',
  `duration` VARCHAR(100) DEFAULT NULL COMMENT '疗程',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_prescription_id` (`prescription_id`),
  KEY `idx_medicine_id` (`medicine_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方明细表';

-- 27. 销售单表
CREATE TABLE IF NOT EXISTS `sale_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '销售单号',
  `customer_id` BIGINT NOT NULL COMMENT '客户ID',
  `prescription_id` BIGINT DEFAULT NULL COMMENT '处方ID',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '折扣金额',
  `actual_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '实付金额',
  `price_type` VARCHAR(20) DEFAULT 'RETAIL' COMMENT '价格类型：RETAIL-零售价，MEMBER-会员价',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待出库，OUTBOUND-已出库，RETURNED-已退货，CANCELLED-已取消',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID（药师）',
  `outbound_user_id` BIGINT DEFAULT NULL COMMENT '出库人ID（仓库管理员）',
  `outbound_time` DATETIME DEFAULT NULL COMMENT '出库时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_prescription_id` (`prescription_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售单表';

-- 28. 销售单明细表
CREATE TABLE IF NOT EXISTS `sale_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '销售单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `stock_id` BIGINT NOT NULL COMMENT '库存ID',
  `quantity` INT NOT NULL COMMENT '销售数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
  `batch_number` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
  `electronic_code` VARCHAR(100) DEFAULT NULL COMMENT '电子监管码',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_medicine_id` (`medicine_id`),
  KEY `idx_stock_id` (`stock_id`),
  KEY `idx_electronic_code` (`electronic_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售单明细表';

-- 29. 销售退货单表
CREATE TABLE IF NOT EXISTS `sale_return` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `return_no` VARCHAR(50) NOT NULL COMMENT '退货单号',
  `sale_order_id` BIGINT NOT NULL COMMENT '原销售单ID',
  `customer_id` BIGINT NOT NULL COMMENT '客户ID',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待审核，APPROVED-已审核，REJECTED-已拒绝，COMPLETED-已完成',
  `reason` VARCHAR(500) DEFAULT NULL COMMENT '退货原因',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_return_no` (`return_no`),
  KEY `idx_sale_order_id` (`sale_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货单表';

-- 30. 销售退货明细表
CREATE TABLE IF NOT EXISTS `sale_return_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `return_id` BIGINT NOT NULL COMMENT '退货单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `quantity` INT NOT NULL COMMENT '退货数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
  `electronic_code` VARCHAR(100) DEFAULT NULL COMMENT '电子监管码',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_return_id` (`return_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货明细表';

-- 31. 系统字典表
CREATE TABLE IF NOT EXISTS `sys_dict` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dict_type` VARCHAR(50) NOT NULL COMMENT '字典类型',
  `dict_code` VARCHAR(50) NOT NULL COMMENT '字典编码',
  `dict_name` VARCHAR(100) NOT NULL COMMENT '字典名称',
  `dict_value` VARCHAR(200) DEFAULT NULL COMMENT '字典值',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dict_type_code` (`dict_type`, `dict_code`),
  KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典表';

-- 32. 系统参数表
CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '参数键',
  `config_value` VARCHAR(500) NOT NULL COMMENT '参数值',
  `config_desc` VARCHAR(255) DEFAULT NULL COMMENT '参数描述',
  `config_type` VARCHAR(20) DEFAULT 'STRING' COMMENT '参数类型：STRING-字符串，NUMBER-数字，BOOLEAN-布尔',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统参数表';

-- 33. 药品溯源记录表
CREATE TABLE IF NOT EXISTS `medicine_trace` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `electronic_code` VARCHAR(100) NOT NULL COMMENT '电子监管码',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `trace_type` VARCHAR(20) NOT NULL COMMENT '流转类型：PURCHASE_IN-采购入库，SALE_OUT-销售出库，RETURN_IN-退货入库，TRANSFER-调拨，ADJUSTMENT-调整',
  `from_node` VARCHAR(100) DEFAULT NULL COMMENT '来源节点',
  `to_node` VARCHAR(100) DEFAULT NULL COMMENT '目标节点',
  `warehouse_id` BIGINT DEFAULT NULL COMMENT '仓库ID',
  `batch_number` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
  `quantity` INT DEFAULT NULL COMMENT '数量',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
  `operation_time` DATETIME NOT NULL COMMENT '操作时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_electronic_code` (`electronic_code`),
  KEY `idx_medicine_id` (`medicine_id`),
  KEY `idx_trace_type` (`trace_type`),
  KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品溯源记录表';

-- 初始化系统字典数据
INSERT INTO `sys_dict` (`dict_type`, `dict_code`, `dict_name`, `dict_value`, `sort_order`, `status`) VALUES
('UNIT', 'BOX', '盒', '盒', 1, 1),
('UNIT', 'BOTTLE', '瓶', '瓶', 2, 1),
('UNIT', 'PIECE', '片', '片', 3, 1),
('UNIT', 'CAPSULE', '粒', '粒', 4, 1),
('UNIT', 'BAG', '袋', '袋', 5, 1),
('MEMBER_LEVEL', 'NORMAL', '普通会员', '普通会员', 1, 1),
('MEMBER_LEVEL', 'SILVER', '银卡会员', '银卡会员', 2, 1),
('MEMBER_LEVEL', 'GOLD', '金卡会员', '金卡会员', 3, 1),
('MEMBER_LEVEL', 'PLATINUM', '白金会员', '白金会员', 4, 1);

-- 初始化系统参数数据
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_desc`, `config_type`, `status`) VALUES
('expiry.warning.days', '90', '临期预警天数（天）', 'NUMBER', 1),
('stock.safety.value', '100', '库存安全值', 'NUMBER', 1),
('member.discount.normal', '0.95', '普通会员折扣', 'NUMBER', 1),
('member.discount.silver', '0.90', '银卡会员折扣', 'NUMBER', 1),
('member.discount.gold', '0.85', '金卡会员折扣', 'NUMBER', 1),
('member.discount.platinum', '0.80', '白金会员折扣', 'NUMBER', 1);

