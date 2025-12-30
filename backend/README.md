# 飞马星球医院预约挂号系统 - 后端

## 项目简介

飞马星球医院预约挂号系统后端服务，基于 Spring Boot 3.2.0 + Java 17 开发，提供完整的预约挂号业务功能。

## 技术栈

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Security**: 6.2（CSRF + CORS 配置）
- **MyBatis-Plus**: 3.5.5
- **MySQL**: 5.7+
- **Knife4j**: 4.4.0（API 文档）
- **JWT**: 0.12.3（认证）
- **Apache POI**: 5.2.5（Excel 导入导出）
- **iTextPDF**: 8.0.5（PDF 报告生成）

## 项目结构

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/flyinghorse/hospital/
│   │   │   ├── common/          # 通用类（Result等）
│   │   │   ├── config/          # 配置类（SecurityConfig等）
│   │   │   ├── controller/      # 控制器层
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── entity/          # 实体类
│   │   │   ├── filter/          # 过滤器（JWT认证）
│   │   │   ├── mapper/          # MyBatis Mapper
│   │   │   ├── service/         # 服务层
│   │   │   └── util/            # 工具类
│   │   └── resources/
│   │       ├── application.yml  # 配置文件
│   │       └── db/
│   │           └── schema.sql    # 数据库脚本
│   └── test/                     # 测试代码
└── pom.xml                       # Maven依赖配置
```

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+

## 快速开始

### 1. 数据库配置

执行 `src/main/resources/db/schema.sql` 脚本创建数据库和表结构。

### 2. 配置文件

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hospital_booking?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 3. 运行项目

```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run

# 或者打包后运行
mvn clean package
java -jar target/hospital-booking-system-1.0.0.jar
```

### 4. 访问 API 文档

启动后访问：http://localhost:8080/doc.html

## 核心功能

### 1. 患者管理
- 患者注册（需年满10岁）
- 患者登录
- 患者信息修改（ID和身份证号不可修改）
- 患者注销

### 2. 科室管理
- 查询所有科室

### 3. 医生管理
- 查询所有医生
- 按科室查询医生
- 批量导入医生和排班（Excel）

### 4. 排班管理
- 查询医生排班
- 查询可预约的排班

### 5. 预约管理
- 创建预约（带并发控制）
- 取消预约（预约时间前2小时内不能取消）
- 查询我的预约
- 查询所有预约（管理员）

### 6. 数据导出
- 导出预约记录为 Excel
- 生成月度统计报告 PDF

## API 接口

### 认证接口
- `POST /api/auth/register` - 患者注册
- `POST /api/auth/login` - 用户登录

### 患者接口
- `GET /api/patient/info` - 获取患者信息
- `PUT /api/patient/info` - 更新患者信息
- `DELETE /api/patient/delete` - 患者注销
- `GET /api/patient/appointments` - 查询我的预约

### 科室接口
- `GET /api/department/list` - 查询所有科室

### 医生接口
- `GET /api/doctor/list` - 查询所有医生
- `GET /api/doctor/list/{departmentId}` - 按科室查询医生

### 排班接口
- `GET /api/schedule/doctor/{doctorId}` - 查询医生的排班
- `GET /api/schedule/available/{doctorId}` - 查询可预约的排班

### 预约接口
- `POST /api/appointment/create` - 创建预约
- `POST /api/appointment/cancel/{appointmentId}` - 取消预约
- `GET /api/appointment/my` - 查询我的预约

### 管理员接口
- `POST /api/admin/import` - 导入医生和排班（Excel）
- `GET /api/admin/export/appointments` - 导出预约记录
- `GET /api/admin/report/monthly` - 生成月度统计报告
- `GET /api/admin/appointments` - 查询所有预约

## 安全配置

- 使用 JWT Token 进行身份认证
- Spring Security 6.2 配置 CSRF 和 CORS
- 密码使用 BCrypt 加密存储
- 接口需要 Bearer Token 认证（除登录、注册外）

## 数据库设计

### 主要表结构

1. **department** - 科室表
2. **patient** - 患者表
3. **doctor** - 医生表
4. **schedule** - 排班表
5. **appointment** - 预约表

详细字段说明请参考 `schema.sql` 文件。

## 并发控制

预约功能使用 `synchronized` 关键字和数据库悲观锁机制，确保同一时间段号源不会超售。

## 注意事项

1. 患者注册时需年满10岁
2. 取消预约需在预约时间前2小时
3. 患者ID和身份证号注册后不可修改
4. Excel 导入格式：医生ID、姓名、密码、科室、专长、排班日期、开始时间、结束时间、最大预约数

## ⚠️ 安全提示

**重要：生产环境部署前必须修改以下配置**

1. **数据库密码**：当前配置文件中硬编码了数据库密码，生产环境必须：
   - 使用环境变量或配置中心管理敏感信息
   - 修改 `application.yml` 和 `application-dev.yml` 中的数据库密码
   - 建议使用 Spring Cloud Config 或 Vault 等配置管理工具

2. **JWT Secret**：生产环境必须修改 `application.yml` 中的 `jwt.secret` 为强随机密钥

3. **CORS 配置**：根据实际部署的前端地址修改 `SecurityConfig.java` 中的 CORS 允许源

## 开发说明

- 代码遵循驼峰命名规范
- 使用 MyBatis-Plus 进行数据库操作
- 统一使用 Result 类封装响应结果
- 使用 Knife4j 生成 API 文档

## 许可证

本项目仅用于学习交流。

