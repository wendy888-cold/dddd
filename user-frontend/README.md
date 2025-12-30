# 智慧医药平台 - 用户前端

这是智慧医药管理平台的用户端前端应用，面向患者/客户使用。

## 功能特性

- ✅ 用户登录认证
- ✅ 药品查询和浏览
- ✅ 我的处方查询
- ✅ 我的订单查询
- ✅ 药品溯源查询
- ✅ 个人信息管理

## 技术栈

- Vue 3
- Element Plus
- Vue Router
- Pinia
- Axios
- Vite

## 快速开始

### 安装依赖

```bash
cd user-frontend
npm install
```

### 启动开发服务器

```bash
npm run dev
```

应用将在 `http://localhost:3001` 启动

### 构建生产版本

```bash
npm run build
```

## 项目结构

```
user-frontend/
├── src/
│   ├── api/              # API接口
│   │   ├── auth.js       # 认证接口
│   │   ├── medicine.js   # 药品接口
│   │   ├── prescription.js # 处方接口
│   │   ├── order.js      # 订单接口
│   │   ├── trace.js      # 溯源接口
│   │   └── request.js    # 请求配置
│   ├── views/            # 页面组件
│   │   ├── Login.vue     # 登录页
│   │   ├── Home.vue      # 首页
│   │   ├── Profile.vue   # 个人信息
│   │   ├── medicine/     # 药品相关页面
│   │   ├── prescription/ # 处方相关页面
│   │   ├── order/        # 订单相关页面
│   │   └── trace/         # 溯源页面
│   ├── layout/           # 布局组件
│   │   └── Index.vue     # 主布局
│   ├── router/           # 路由配置
│   ├── store/            # 状态管理
│   ├── App.vue
│   └── main.js
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

## 配置说明

### API 代理配置

在 `vite.config.js` 中配置了 API 代理，将 `/api` 请求代理到后端服务器：

```javascript
server: {
  port: 3001,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

如果后端运行在不同的地址或端口，请修改 `target` 配置。

## 使用说明

### 登录

1. 访问 `http://localhost:3001`
2. 使用已有的用户账号登录（需要是患者/客户角色）
3. 登录成功后跳转到首页

### 功能使用

- **药品查询**：可以按名称、批准文号、生产厂家搜索药品，查看药品详情
- **我的处方**：查看个人处方记录和详情
- **我的订单**：查看个人订单记录和详情
- **药品溯源**：通过电子监管码查询药品的完整流转历史
- **个人信息**：查看个人账户信息

## 注意事项

1. 确保后端服务已启动并运行在 `http://localhost:8080`
2. 用户需要先在后端系统中创建账号（角色为患者/客户）
3. 登录后，系统会根据用户ID自动过滤显示该用户相关的处方和订单

## 开发说明

### 添加新页面

1. 在 `src/views/` 下创建新的 Vue 组件
2. 在 `src/router/index.js` 中添加路由配置
3. 如需调用 API，在 `src/api/` 下添加相应的接口函数

### 状态管理

使用 Pinia 进行状态管理，用户信息存储在 `src/store/user.js` 中。

## 许可证

MIT License

