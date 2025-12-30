# 飞马星球医院预约挂号微系统

## 项目概述

飞马星球医院预约挂号系统是一个基于 Spring Boot 3 + Vue 3 开发的现代化医疗预约挂号平台，提供完整的患者注册、医生管理、预约挂号、数据统计等功能。

## 技术架构

### 后端技术栈
- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Security**: 6.2（JWT 认证）
- **MyBatis-Plus**: 3.5.5
- **MySQL**: 5.7+
- **Knife4j**: 4.4.0（API 文档）
- **Apache POI**: 5.2.5（Excel 处理）
- **iTextPDF**: 8.0.2（PDF 生成）

### 前端技术栈
- **Vue**: 3.4.15
- **TypeScript**: 5.4.2
- **Vite**: 5.2.0
- **Vuetify**: 3.5.10
- **Pinia**: 2.1.7
- **Axios**: 1.6.5

## 功能特性

### 患者功能
- ✅ 患者注册（需年满10岁）
- ✅ 患者登录
- ✅ 查询科室信息
- ✅ 按科室查询医生
- ✅ 预约挂号（并发控制）
- ✅ 取消预约（预约时间前2小时内不能取消）
- ✅ 修改个人信息（ID和身份证号不可修改）
- ✅ 患者注销

### 管理员功能
- ✅ 批量导入医生和排班（Excel）
- ✅ 导出预约记录（Excel）
- ✅ 生成月度统计报告（PDF）
- ✅ 查看所有预约记录

## 项目结构

```
hospital-booking-system/
├── backend/              # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/    # Java 源码
│   │   │   └── resources/  # 配置文件
│   │   └── test/        # 测试代码
│   └── pom.xml          # Maven 配置
├── frontend/            # 前端项目
│   ├── src/             # Vue 源码
│   ├── package.json     # npm 配置
│   └── vite.config.ts   # Vite 配置
└── README.md            # 项目说明
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+
- Node.js 20.x LTS
- npm 10.x

### 数据库配置

1. 创建 MySQL 数据库
2. 执行 `backend/src/main/resources/db/schema.sql` 脚本

### 后端启动

```bash
cd backend

# 修改 application.yml 中的数据库配置

# 运行项目
mvn spring-boot:run

# 或打包后运行
mvn clean package
java -jar target/hospital-booking-system-1.0.0.jar
```

后端服务运行在：http://localhost:8080

API 文档访问：http://localhost:8080/doc.html

### 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发环境运行
npm run dev

# 生产环境构建
npm run build
```

前端服务运行在：http://localhost:5173

## 核心功能实现

### 1. 患者注册
- 验证年龄（需年满10岁）
- 验证患者ID、身份证号、手机号唯一性
- 密码 BCrypt 加密存储

### 2. 预约挂号
- 使用 `synchronized` 和数据库悲观锁确保并发安全
- 检查患者同一时间段是否已有预约
- 实时更新号源数量

### 3. 取消预约
- 预约时间前2小时内不能取消
- 自动释放号源

### 4. Excel 导入导出
- 支持批量导入医生和排班信息
- 导出预约记录为 Excel 格式

### 5. PDF 报告生成
- 生成月度统计报告
- 包含科室预约量、医生工作量、状态统计等

## API 接口文档

启动后端服务后，访问 http://localhost:8080/doc.html 查看完整的 API 文档。

主要接口：

- **认证**: `/api/auth/login`, `/api/auth/register`
- **患者**: `/api/patient/**`
- **科室**: `/api/department/**`
- **医生**: `/api/doctor/**`
- **排班**: `/api/schedule/**`
- **预约**: `/api/appointment/**`
- **管理员**: `/api/admin/**`

## 数据库设计

### 主要表结构

1. **department** - 科室表
2. **patient** - 患者表
3. **doctor** - 医生表
4. **schedule** - 排班表
5. **appointment** - 预约表

详细字段说明请参考 `backend/src/main/resources/db/schema.sql`。

## 安全特性

- JWT Token 认证
- Spring Security 6.2 配置
- CSRF 和 CORS 防护
- 密码 BCrypt 加密
- 接口权限控制

## 开发规范

### 后端
- 驼峰命名规范
- 统一响应结果封装
- 异常统一处理
- 代码注释完整

### 前端
- TypeScript 严格模式
- Composition API 规范
- 组件化开发
- 类型安全

## 项目分工

本项目为课程作业，具体分工和权重请参考项目说明文档。

## 注意事项

1. 确保 MySQL 数据库已启动
2. 修改配置文件中的数据库连接信息
3. 前端需要后端服务运行才能正常工作
4. Excel 导入格式需符合要求
5. 预约时间前2小时内不能取消预约

## 许可证

本项目仅用于学习交流。

## 联系方式

如有问题，请联系开发团队。

