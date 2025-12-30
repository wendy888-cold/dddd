-- 智慧医药管理平台数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS medicine_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medicine_db;

-- 1. 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 2. 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 菜单表
CREATE TABLE IF NOT EXISTS `sys_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `menu_type` VARCHAR(10) NOT NULL COMMENT '菜单类型：M-目录，C-菜单，B-按钮',
  `path` VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
  `component` VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
  `perms` VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
  `icon` VARCHAR(50) DEFAULT NULL COMMENT '图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 4. 角色菜单关联表
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 5. 登录日志表
CREATE TABLE IF NOT EXISTS `sys_login_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `location` VARCHAR(100) DEFAULT NULL COMMENT '登录地点',
  `browser` VARCHAR(50) DEFAULT NULL COMMENT '浏览器',
  `os` VARCHAR(50) DEFAULT NULL COMMENT '操作系统',
  `status` TINYINT DEFAULT 1 COMMENT '登录状态：0-失败，1-成功',
  `message` VARCHAR(255) DEFAULT NULL COMMENT '提示信息',
  `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 6. 药品分类表
CREATE TABLE IF NOT EXISTS `medicine_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `category_code` VARCHAR(50) NOT NULL COMMENT '分类编码',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品分类表';

-- 7. 药品标签表
CREATE TABLE IF NOT EXISTS `medicine_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称',
  `tag_code` VARCHAR(50) NOT NULL COMMENT '标签编码',
  `tag_type` VARCHAR(20) DEFAULT NULL COMMENT '标签类型：PRESCRIPTION-处方药，OTC-非处方药，COLD_CHAIN-冷链药品',
  `color` VARCHAR(20) DEFAULT NULL COMMENT '标签颜色',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品标签表';

-- 8. 药品表
CREATE TABLE IF NOT EXISTS `medicine` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `medicine_code` VARCHAR(50) NOT NULL COMMENT '药品编码',
  `medicine_name` VARCHAR(100) NOT NULL COMMENT '药品名称',
  `generic_name` VARCHAR(100) DEFAULT NULL COMMENT '通用名称',
  `approval_number` VARCHAR(100) DEFAULT NULL COMMENT '批准文号',
  `national_standard` VARCHAR(100) DEFAULT NULL COMMENT '国药准字',
  `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格',
  `dosage_form` VARCHAR(50) DEFAULT NULL COMMENT '剂型',
  `manufacturer` VARCHAR(200) DEFAULT NULL COMMENT '生产厂家',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `purchase_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '进价',
  `sale_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '售价',
  `unit` VARCHAR(20) DEFAULT '盒' COMMENT '单位',
  `stock_unit` VARCHAR(20) DEFAULT '盒' COMMENT '库存单位',
  `conversion_rate` INT DEFAULT 1 COMMENT '换算率（库存单位与销售单位的换算）',
  `description` TEXT DEFAULT NULL COMMENT '药品描述',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '药品图片',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_medicine_code` (`medicine_code`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_medicine_name` (`medicine_name`),
  KEY `idx_approval_number` (`approval_number`),
  KEY `idx_manufacturer` (`manufacturer`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- 9. 药品标签关联表
CREATE TABLE IF NOT EXISTS `medicine_tag_relation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `tag_id` BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_medicine_tag` (`medicine_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品标签关联表';

-- 10. 仓库表
CREATE TABLE IF NOT EXISTS `warehouse` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `warehouse_code` VARCHAR(50) NOT NULL COMMENT '仓库编码',
  `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '仓库地址',
  `manager_id` BIGINT DEFAULT NULL COMMENT '管理员ID',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- 11. 库存表
CREATE TABLE IF NOT EXISTS `stock` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `batch_number` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
  `production_date` DATE DEFAULT NULL COMMENT '生产日期',
  `expiry_date` DATE NOT NULL COMMENT '有效期至',
  `quantity` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `available_quantity` INT NOT NULL DEFAULT 0 COMMENT '可用数量',
  `locked_quantity` INT NOT NULL DEFAULT 0 COMMENT '锁定数量',
  `is_expired` TINYINT DEFAULT 0 COMMENT '是否过期：0-否，1-是',
  `is_near_expiry` TINYINT DEFAULT 0 COMMENT '是否临期：0-否，1-是',
  `temperature` DECIMAL(5,2) DEFAULT NULL COMMENT '温度（冷链药品）',
  `humidity` DECIMAL(5,2) DEFAULT NULL COMMENT '湿度（冷链药品）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_medicine_batch` (`warehouse_id`, `medicine_id`, `batch_number`),
  KEY `idx_medicine_id` (`medicine_id`),
  KEY `idx_expiry_date` (`expiry_date`),
  KEY `idx_is_expired` (`is_expired`),
  KEY `idx_is_near_expiry` (`is_near_expiry`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 12. 供应商表
CREATE TABLE IF NOT EXISTS `supplier` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
  `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `contact_person` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `business_license` VARCHAR(100) DEFAULT NULL COMMENT '营业执照号',
  `business_license_file` VARCHAR(255) DEFAULT NULL COMMENT '营业执照文件',
  `drug_license` VARCHAR(100) DEFAULT NULL COMMENT '药品经营许可证号',
  `drug_license_file` VARCHAR(255) DEFAULT NULL COMMENT '药品经营许可证文件',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_code` (`supplier_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 13. 采购单表
CREATE TABLE IF NOT EXISTS `purchase_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '采购单号',
  `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待审核，APPROVED-已审核，REJECTED-已拒绝，RECEIVED-已入库，CANCELLED-已取消',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `receive_time` DATETIME DEFAULT NULL COMMENT '入库时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

-- 14. 采购单明细表
CREATE TABLE IF NOT EXISTS `purchase_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '采购单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `quantity` INT NOT NULL COMMENT '采购数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
  `batch_number` VARCHAR(50) DEFAULT NULL COMMENT '批次号',
  `production_date` DATE DEFAULT NULL COMMENT '生产日期',
  `expiry_date` DATE DEFAULT NULL COMMENT '有效期至',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_medicine_id` (`medicine_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单明细表';

-- 15. 采购退货单表
CREATE TABLE IF NOT EXISTS `purchase_return` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `return_no` VARCHAR(50) NOT NULL COMMENT '退货单号',
  `purchase_order_id` BIGINT NOT NULL COMMENT '原采购单ID',
  `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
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
  KEY `idx_purchase_order_id` (`purchase_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购退货单表';

-- 16. 采购退货明细表
CREATE TABLE IF NOT EXISTS `purchase_return_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `return_id` BIGINT NOT NULL COMMENT '退货单ID',
  `medicine_id` BIGINT NOT NULL COMMENT '药品ID',
  `stock_id` BIGINT NOT NULL COMMENT '库存ID',
  `quantity` INT NOT NULL COMMENT '退货数量',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_return_id` (`return_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购退货明细表';

-- 17. 库存盘点表
CREATE TABLE IF NOT EXISTS `stock_check` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `check_no` VARCHAR(50) NOT NULL COMMENT '盘点单号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `check_date` DATE NOT NULL COMMENT '盘点日期',
  `check_type` VARCHAR(20) NOT NULL COMMENT '盘点类型：FULL-全盘，PARTIAL-抽盘',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：DRAFT-草稿，CONFIRMED-已确认',
  `total_profit` INT DEFAULT 0 COMMENT '盘盈总数',
  `total_loss` INT DEFAULT 0 COMMENT '盘亏总数',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_check_no` (`check_no`),
  KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点表';

-- 18. 库存盘点明细表
CREATE TABLE IF NOT EXISTS `stock_check_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `check_id` BIGINT NOT NULL COMMENT '盘点单ID',
  `stock_id` BIGINT NOT NULL COMMENT '库存ID',
  `book_quantity` INT NOT NULL COMMENT '账面数量',
  `actual_quantity` INT NOT NULL COMMENT '实际数量',
  `difference` INT NOT NULL COMMENT '差异数量（正数为盘盈，负数为盘亏）',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_check_id` (`check_id`),
  KEY `idx_stock_id` (`stock_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点明细表';

-- 19. 库存调拨表
CREATE TABLE IF NOT EXISTS `stock_transfer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `transfer_no` VARCHAR(50) NOT NULL COMMENT '调拨单号',
  `from_warehouse_id` BIGINT NOT NULL COMMENT '调出仓库ID',
  `to_warehouse_id` BIGINT NOT NULL COMMENT '调入仓库ID',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待审核，APPROVED-已审核，REJECTED-已拒绝，COMPLETED-已完成',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transfer_no` (`transfer_no`),
  KEY `idx_from_warehouse_id` (`from_warehouse_id`),
  KEY `idx_to_warehouse_id` (`to_warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存调拨表';

-- 20. 库存调拨明细表
CREATE TABLE IF NOT EXISTS `stock_transfer_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `transfer_id` BIGINT NOT NULL COMMENT '调拨单ID',
  `stock_id` BIGINT NOT NULL COMMENT '库存ID',
  `quantity` INT NOT NULL COMMENT '调拨数量',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_transfer_id` (`transfer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存调拨明细表';

-- 21. 报损报溢表
CREATE TABLE IF NOT EXISTS `stock_adjustment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `adjustment_no` VARCHAR(50) NOT NULL COMMENT '调整单号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `adjustment_type` VARCHAR(20) NOT NULL COMMENT '调整类型：LOSS-报损，PROFIT-报溢',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：PENDING-待审核，APPROVED-已审核，REJECTED-已拒绝',
  `reason` VARCHAR(500) DEFAULT NULL COMMENT '调整原因',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_adjustment_no` (`adjustment_no`),
  KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报损报溢表';

-- 22. 报损报溢明细表
CREATE TABLE IF NOT EXISTS `stock_adjustment_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `adjustment_id` BIGINT NOT NULL COMMENT '调整单ID',
  `stock_id` BIGINT NOT NULL COMMENT '库存ID',
  `quantity` INT NOT NULL COMMENT '调整数量（正数为报溢，负数为报损）',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_adjustment_id` (`adjustment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报损报溢明细表';

-- 23. 冷链药品温湿度记录表
CREATE TABLE IF NOT EXISTS `cold_chain_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stock_id` BIGINT NOT NULL COMMENT '库存ID',
  `temperature` DECIMAL(5,2) NOT NULL COMMENT '温度',
  `humidity` DECIMAL(5,2) NOT NULL COMMENT '湿度',
  `record_time` DATETIME NOT NULL COMMENT '记录时间',
  `recorder_id` BIGINT DEFAULT NULL COMMENT '记录人ID',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_stock_id` (`stock_id`),
  KEY `idx_record_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='冷链药品温湿度记录表';

-- 初始化角色数据
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`, `status`) VALUES
('SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1),
('PHARMACIST', '药师', '负责药品审核、处方管理等', 1),
('WAREHOUSE_MANAGER', '仓库管理员', '负责采购、库存管理等', 1),
('PATIENT', '患者/客户', '普通患者或客户', 1);

-- 初始化菜单数据
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort_order`, `status`) VALUES
(0, '系统管理', 'M', '/system', 'Layout', NULL, 'system', 1, 1),
(1, '用户管理', 'C', 'user', 'system/user/index', 'system:user:list', 'user', 1, 1),
(1, '角色管理', 'C', 'role', 'system/role/index', 'system:role:list', 'peoples', 2, 1),
(1, '菜单管理', 'C', 'menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3, 1),
(1, '登录日志', 'C', 'loginLog', 'system/loginLog/index', 'system:log:list', 'log', 4, 1),
(0, '药品管理', 'M', '/medicine', 'Layout', NULL, 'medicine', 2, 1),
(6, '药品列表', 'C', 'list', 'medicine/list/index', 'medicine:list', 'list', 1, 1),
(6, '分类管理', 'C', 'category', 'medicine/category/index', 'medicine:category:list', 'tree', 2, 1),
(6, '标签管理', 'C', 'tag', 'medicine/tag/index', 'medicine:tag:list', 'tag', 3, 1),
(0, '采购管理', 'M', '/purchase', 'Layout', NULL, 'shopping', 3, 1),
(10, '采购单', 'C', 'order', 'purchase/order/index', 'purchase:order:list', 'shopping-cart', 1, 1),
(10, '供应商管理', 'C', 'supplier', 'purchase/supplier/index', 'purchase:supplier:list', 'peoples', 2, 1),
(10, '采购退货', 'C', 'return', 'purchase/return/index', 'purchase:return:list', 'return', 3, 1),
(0, '库存管理', 'M', '/stock', 'Layout', NULL, 'warehouse', 4, 1),
(14, '库存查询', 'C', 'query', 'stock/query/index', 'stock:query:list', 'search', 1, 1),
(14, '库存盘点', 'C', 'check', 'stock/check/index', 'stock:check:list', 'edit', 2, 1),
(14, '库存调拨', 'C', 'transfer', 'stock/transfer/index', 'stock:transfer:list', 'switch', 3, 1),
(14, '报损报溢', 'C', 'adjustment', 'stock/adjustment/index', 'stock:adjustment:list', 'money', 4, 1),
(14, '临期预警', 'C', 'expiry', 'stock/expiry/index', 'stock:expiry:list', 'warning', 5, 1),
(14, '温湿度记录', 'C', 'temperature', 'stock/temperature/index', 'stock:temperature:list', 'temperature', 6, 1);

-- 初始化超级管理员角色菜单权限（所有菜单）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, `id` FROM `sys_menu` WHERE `deleted` = 0;

-- 初始化默认管理员账号（密码：admin123）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `role_id`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJp2C', '超级管理员', '13800138000', 1, 1);

-- 初始化默认仓库
INSERT INTO `warehouse` (`warehouse_code`, `warehouse_name`, `address`, `status`) VALUES
('WH001', '主仓库', '北京市朝阳区xxx路xxx号', 1);

-- 初始化药品分类
INSERT INTO `medicine_category` (`category_name`, `category_code`, `parent_id`, `sort_order`, `status`) VALUES
('西药', 'WESTERN', 0, 1, 1),
('中药', 'CHINESE', 0, 2, 1),
('中成药', 'CHINESE_PATENT', 0, 3, 1),
('抗生素', 'ANTIBIOTIC', 1, 1, 1),
('心血管', 'CARDIOVASCULAR', 1, 2, 1);

-- 初始化药品标签
INSERT INTO `medicine_tag` (`tag_name`, `tag_code`, `tag_type`, `color`, `status`) VALUES
('处方药', 'PRESCRIPTION', 'PRESCRIPTION', 'red', 1),
('非处方药', 'OTC', 'OTC', 'green', 1),
('冷链药品', 'COLD_CHAIN', 'COLD_CHAIN', 'blue', 1),
('精神药品', 'PSYCHOTROPIC', 'PSYCHOTROPIC', 'orange', 1),
('麻醉药品', 'NARCOTIC', 'NARCOTIC', 'purple', 1);


