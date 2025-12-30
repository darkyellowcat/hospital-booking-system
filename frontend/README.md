# 飞马星球医院预约挂号系统 - 前端

## 项目简介

飞马星球医院预约挂号系统前端应用，基于 Vue 3 + TypeScript + Vuetify 开发，采用 Composition API 和 Vite 构建。

## 技术栈

- **Vue**: 3.4.15
- **TypeScript**: 5.4.2
- **Vite**: 5.2.0（构建工具）
- **Vuetify**: 3.5.10（UI 框架）
- **Vue Router**: 4.2.5（路由）
- **Pinia**: 2.1.7（状态管理）
- **Axios**: 1.6.5（HTTP 客户端）
- **Day.js**: 1.11.10（日期处理）
- **Sass**: 1.71.1（样式预处理）

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API 接口定义
│   ├── assets/           # 静态资源
│   ├── components/       # 公共组件
│   ├── plugins/          # 插件配置（Vuetify等）
│   ├── router/           # 路由配置
│   ├── stores/           # Pinia 状态管理
│   ├── styles/           # 全局样式
│   ├── types/            # TypeScript 类型定义
│   ├── views/            # 页面组件
│   │   ├── patient/      # 患者相关页面
│   │   └── admin/        # 管理员相关页面
│   ├── App.vue           # 根组件
│   └── main.ts           # 入口文件
├── index.html            # HTML 模板
├── package.json          # 依赖配置
├── tsconfig.json         # TypeScript 配置
└── vite.config.ts        # Vite 配置
```

## 环境要求

- Node.js: 20.x LTS
- npm: 10.x

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 开发环境运行

```bash
npm run dev
```

访问：http://localhost:5173

### 3. 生产环境构建

```bash
npm run build
```

构建产物在 `dist` 目录。

### 4. 预览构建结果

```bash
npm run preview
```

## 核心功能

### 1. 用户认证
- 患者注册
- 用户登录（患者/医生）
- JWT Token 认证
- 自动 Token 刷新

### 2. 患者功能
- **我的预约**：查看和管理预约记录
- **预约挂号**：选择科室、医生和时间段进行预约
- **个人信息**：修改个人信息、注销账号

### 3. 管理员功能
- **预约管理**：查看所有预约记录
- **数据导出**：导出预约记录为 Excel
- **统计报告**：生成月度统计报告 PDF
- **医生管理**：批量导入医生和排班信息

## 页面路由

- `/login` - 登录页
- `/register` - 注册页
- `/patient/dashboard` - 我的预约（患者）
- `/patient/appointment` - 预约挂号（患者）
- `/patient/profile` - 个人信息（患者）
- `/admin/appointments` - 预约管理（管理员）
- `/admin/doctors` - 医生管理（管理员）

## 状态管理

使用 Pinia 管理全局状态：

- **authStore**: 用户认证状态（token、用户信息等）

## API 请求

使用 Axios 进行 HTTP 请求，配置了请求/响应拦截器：

- 自动添加 JWT Token
- 401 自动跳转登录
- 统一错误处理

## 样式方案

- **Vuetify**: Material Design 组件库
- **Sass**: CSS 预处理器
- **CSS Modules**: 组件样式隔离（可选）

## 开发规范

### TypeScript 使用
- 强制使用 TypeScript 5.4+
- 禁用 Options API，全量使用 Composition API
- 严格类型检查

### 代码规范
- 使用 ESLint 进行代码检查
- 遵循 Vue 3 Composition API 最佳实践
- 组件命名使用 PascalCase
- 文件命名使用 kebab-case

## 构建优化

- Vite 5.2.0 提供极速构建（比 vue-cli 快 300%）
- 代码分割和懒加载
- 生产环境自动压缩

## 浏览器支持

- Chrome（最新版）
- Firefox（最新版）
- Safari（最新版）
- Edge（最新版）

## 注意事项

1. 确保后端服务运行在 `http://localhost:8080`
2. 前端代理配置在 `vite.config.ts` 中
3. Token 存储在 localStorage 中
4. 路由守卫会自动检查认证状态

## 开发说明

### 添加新页面
1. 在 `src/views` 创建页面组件
2. 在 `src/router/index.ts` 添加路由配置
3. 如需 API，在 `src/api` 中添加接口定义

### 添加新 API
1. 在 `src/api` 目录创建或修改对应文件
2. 在 `src/types` 中定义 TypeScript 类型
3. 在组件中使用

## 许可证

本项目仅用于学习交流。

