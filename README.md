# 智慧医药管理平台

## 项目简介

智慧医药管理平台是一个集药品管理、采购、库存、销售、处方管理于一体的综合性医药管理系统。系统支持多角色权限管理，包含超级管理员、药师、仓库管理员、患者/客户等核心角色。

## 技术栈

### 后端
- Spring Boot 2.7.x
- MyBatis Plus
- Spring Security + JWT
- MySQL 8.0
- Redis（缓存）
- Maven

### 前端
- Vue 3
- Element Plus
- Axios
- Vue Router
- Pinia（状态管理）
- Vite

## 核心功能

### 1. 用户与权限管理
- ✅ 多角色账号管理（超级管理员、药师、仓库管理员、患者/客户）
- ✅ 密码加密存储（BCrypt）
- ✅ 菜单/按钮级权限分配
- ✅ 登录日志记录与查询

### 2. 药品基础管理
- ✅ 药品CRUD（批准文号、国药准字、剂型、厂家、进价/售价等）
- ✅ 分类标签管理（处方药/非处方药、冷链药品等）
- ⏳ Excel批量导入导出（待完善）
- ✅ 多条件模糊搜索（名称/批准文号/厂家）

### 3. 采购管理
- ✅ 采购单录入（仓库管理员）
- ✅ 药师审核
- ✅ 药品入库登记
- ⏳ 供应商资质管理（营业执照、药品经营许可证备案）
- ⏳ 采购退货处理
- ✅ 采购记录按时间/供应商/药品查询

### 4. 库存管理
- ✅ 实时库存查询
- ⏳ 库存盘点（盘盈/盘亏登记与处理）
- ✅ 临期药品预警（效期<3个月自动提醒）
- ✅ 过期药品自动锁定（禁止销售）
- ⏳ 冷链药品温湿度记录
- ⏳ 库存调拨（多仓库场景）
- ⏳ 报损报溢管理

### 5. 销售管理
- ✅ 销售单录入（药师）
- ✅ 处方关联校验（处方药必填）
- ✅ 仓库管理员出库确认
- ✅ 客户信息管理（患者/合作机构基础信息）
- ⏳ 销售退货处理
- ✅ 价格策略（会员价/零售价）
- ✅ 销售记录查询

### 6. 处方管理
- ✅ 处方录入（手动/扫码）
- ✅ 药师审核（合规性基础校验）
- ✅ 处方状态跟踪（待审核/已审核/已作废）
- ✅ 处方查询与追溯（按患者/时间/药师）

### 7. 基础数据与报表
- ✅ 系统字典维护（药品分类、计量单位、仓库信息等）
- ✅ 系统参数配置（效期预警阈值、库存安全值）
- ⏳ 核心报表统计（销售日报/月报、库存清单、临期药品报表）
- ⏳ 基础数据可视化（柱状图/折线图）

### 8. 药品溯源
- ✅ 基于药品电子监管码，记录药品从采购入库→销售出库→患者的全链路流转信息（操作人、时间、节点）
- ✅ 支持溯源查询

## 项目结构

```
medicine-project/
├── backend/              # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/medicine/
│   │       │       ├── controller/    # 控制器
│   │       │       ├── service/       # 服务层
│   │       │       ├── mapper/        # 数据访问层
│   │       │       ├── entity/        # 实体类
│   │       │       ├── dto/           # 数据传输对象
│   │       │       ├── vo/            # 视图对象
│   │       │       ├── config/        # 配置类
│   │       │       ├── security/      # 安全配置
│   │       │       └── utils/         # 工具类
│   │       └── resources/
│   │           ├── mapper/            # MyBatis映射文件
│   │           └── application.yml    # 配置文件
│   └── pom.xml
├── frontend/            # 前端项目
│   ├── src/
│   │   ├── api/         # API接口
│   │   ├── views/       # 页面组件
│   │   ├── components/  # 公共组件
│   │   ├── router/      # 路由配置
│   │   ├── store/       # 状态管理
│   │   ├── utils/       # 工具函数
│   │   └── App.vue
│   └── package.json
├── database/            # 数据库脚本
│   └── init.sql
└── README.md
```

## 快速开始

### 环境要求
- JDK 1.8+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+（可选）
- Maven 3.6+

### 数据库初始化

1. 创建MySQL数据库：
```sql
CREATE DATABASE medicine_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本：
```bash
mysql -u root -p medicine_db < database/init.sql
```

### 后端启动

1. 修改数据库配置（`backend/src/main/resources/application.yml`）：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/medicine_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

2. 编译并启动：
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

## 默认账号

- **超级管理员**：admin / admin123
- **药师**：pharmacist / pharmacist123（需手动创建）
- **仓库管理员**：warehouse / warehouse123（需手动创建）

## API接口文档

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出

### 用户管理接口
- `GET /api/system/user/list` - 获取用户列表
- `GET /api/system/user/{id}` - 获取用户详情
- `POST /api/system/user` - 新增用户
- `PUT /api/system/user` - 更新用户
- `DELETE /api/system/user/{id}` - 删除用户
- `POST /api/system/user/{id}/reset-password` - 重置密码

### 药品管理接口
- `GET /api/medicine/list` - 获取药品列表
- `GET /api/medicine/{id}` - 获取药品详情
- `POST /api/medicine` - 新增药品
- `PUT /api/medicine` - 更新药品
- `DELETE /api/medicine/{id}` - 删除药品

### 采购管理接口
- `GET /api/purchase/order/list` - 获取采购单列表
- `GET /api/purchase/order/{id}` - 获取采购单详情
- `POST /api/purchase/order` - 新增采购单
- `PUT /api/purchase/order` - 更新采购单
- `DELETE /api/purchase/order/{id}` - 删除采购单
- `POST /api/purchase/order/{id}/audit` - 审核采购单
- `POST /api/purchase/order/{id}/receive` - 采购单入库

### 库存管理接口
- `GET /api/stock/list` - 获取库存列表
- `GET /api/stock/{id}` - 获取库存详情
- `GET /api/stock/near-expiry` - 获取临期药品
- `GET /api/stock/expired` - 获取过期药品
- `POST /api/stock/update-expiry-status` - 更新过期状态

### 销售管理接口
- `GET /api/sale/order/list` - 获取销售单列表
- `GET /api/sale/order/{id}` - 获取销售单详情
- `POST /api/sale/order` - 新增销售单
- `PUT /api/sale/order` - 更新销售单
- `DELETE /api/sale/order/{id}` - 删除销售单
- `POST /api/sale/order/{id}/outbound` - 销售单出库

### 处方管理接口
- `GET /api/prescription/list` - 获取处方列表
- `GET /api/prescription/{id}` - 获取处方详情
- `POST /api/prescription` - 新增处方
- `PUT /api/prescription` - 更新处方
- `DELETE /api/prescription/{id}` - 删除处方
- `POST /api/prescription/{id}/audit` - 审核处方

### 客户管理接口
- `GET /api/customer/list` - 获取客户列表
- `GET /api/customer/{id}` - 获取客户详情
- `POST /api/customer` - 新增客户
- `PUT /api/customer` - 更新客户
- `DELETE /api/customer/{id}` - 删除客户

### 系统字典接口
- `GET /api/system/dict/list` - 获取字典列表
- `GET /api/system/dict/type/{dictType}` - 根据类型获取字典
- `POST /api/system/dict` - 新增字典
- `PUT /api/system/dict` - 更新字典
- `DELETE /api/system/dict/{id}` - 删除字典

### 系统参数接口
- `GET /api/system/config/list` - 获取参数列表
- `GET /api/system/config/key/{key}` - 根据键获取参数
- `POST /api/system/config` - 新增参数
- `PUT /api/system/config` - 更新参数
- `DELETE /api/system/config/{id}` - 删除参数

### 药品溯源接口
- `GET /api/medicine/trace/list` - 获取溯源记录列表
- `GET /api/medicine/trace/code/{electronicCode}` - 根据电子监管码获取溯源记录

## 功能说明

### 采购流程
1. 仓库管理员创建采购单
2. 药师审核采购单（通过/拒绝）
3. 审核通过后，仓库管理员执行入库操作
4. 系统自动更新库存，并检查药品是否过期或临期

### 销售流程
1. 药师创建销售单，可选择关联处方（处方药必须关联）
2. 系统根据客户会员等级自动计算价格（会员价/零售价）
3. 仓库管理员确认出库，系统自动减少库存
4. 系统自动生成电子监管码并记录溯源信息

### 处方流程
1. 手动录入或扫码录入处方信息
2. 药师审核处方（合规性校验）
3. 审核通过后可用于销售单关联
4. 支持处方状态跟踪和查询追溯

### 库存预警
- 系统每天凌晨1点自动检查所有库存的过期状态
- 有效期小于3个月的药品会被标记为临期
- 已过期的药品会被自动锁定，禁止销售

### 药品溯源
- 系统自动记录药品从采购入库到销售出库的全链路流转信息
- 每个药品都有唯一的电子监管码
- 支持通过电子监管码查询完整的流转历史

## 数据库初始化

执行以下SQL脚本初始化数据库：

1. 基础表结构：
```bash
mysql -u root -p medicine_db < database/init.sql
```

2. 扩展功能表结构：
```bash
mysql -u root -p medicine_db < database/init_extension.sql
```

## 开发计划

- [ ] 完善Excel导入导出功能
- [ ] 实现供应商资质管理
- [ ] 实现采购退货功能
- [ ] 实现销售退货功能
- [ ] 实现库存盘点功能
- [ ] 实现库存调拨功能
- [ ] 实现报损报溢功能
- [ ] 实现冷链药品温湿度记录
- [ ] 实现报表统计功能
- [ ] 实现数据可视化功能
- [ ] 完善前端页面功能

## 许可证

MIT License
