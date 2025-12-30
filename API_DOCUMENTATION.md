# 飞马星球医院预约挂号系统 API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **认证方式**: JWT Bearer Token
- **Token 格式**: `Bearer {token}`

## 统一响应格式

所有接口返回统一的 `Result` 格式：

```json
{
  "code": 200,           // 响应码：200-成功，其他-失败
  "message": "操作成功",  // 响应消息
  "data": {}             // 响应数据（可选）
}
```

---

## 1. 认证管理

### 1.1 患者注册

**接口地址**: `POST /auth/register`

**接口描述**: 患者注册账号

**请求头**: 无需认证

**请求参数**:

```json
{
  "patientId": "1234567890",      // 患者ID（10位数字，必填）
  "name": "张三",                  // 姓名（最多20个字符，必填）
  "password": "123456",            // 密码（至少4位，必填）
  "identityId": "123456789012345678",  // 身份证号（18位数字，必填）
  "phone": "13800138000",          // 手机号（11位，必填）
  "gender": "M",                    // 性别：M-男，F-女（必填）
  "birthDate": "1990-01-01"        // 出生日期（必填，必须是过去的日期，且年满10岁）
}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

**错误响应**:

```json
{
  "code": 500,
  "message": "患者ID已存在",
  "data": null
}
```

**业务规则**:
- 患者必须年满10岁才能注册
- 患者ID、身份证号、手机号必须唯一
- 患者ID和身份证号注册后不可修改

---

### 1.2 用户登录

**接口地址**: `POST /auth/login`

**接口描述**: 患者或医生登录

**请求头**: 无需认证

**请求参数**:

```json
{
  "username": "1234567890",    // 用户名（患者ID或医生ID，必填）
  "password": "123456",         // 密码（必填）
  "userType": "patient"         // 用户类型：patient-患者，doctor-医生（必填）
}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "1234567890",
    "userType": "patient"
  }
}
```

---

## 2. 患者管理

### 2.1 获取当前患者信息

**接口地址**: `GET /patient/info`

**接口描述**: 获取当前登录患者的信息

**请求头**: 
```
Authorization: Bearer {token}
```

**请求参数**: 无

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "patientId": "1234567890",
    "name": "张三",
    "identityId": "123456789012345678",
    "phone": "13800138000",
    "gender": "M",
    "birthDate": "1990-01-01",
    "createTime": "2024-01-01T10:00:00",
    "updateTime": "2024-01-01T10:00:00",
    "deleted": 0
  }
}
```

**注意**: 响应中不包含密码字段

---

### 2.2 更新患者信息

**接口地址**: `PUT /patient/info`

**接口描述**: 更新当前登录患者的信息

**请求头**: 
```
Authorization: Bearer {token}
```

**请求参数**:

```json
{
  "name": "李四",              // 姓名（可选）
  "password": "newpass",       // 新密码（可选，如果提供则会被加密）
  "phone": "13900139000",      // 手机号（可选）
  "gender": "F",               // 性别（可选）
  "birthDate": "1991-01-01"    // 出生日期（可选）
}
```

**注意**: 
- 患者ID和身份证号不可修改
- 如果密码为空，则保持原密码不变

**响应示例**:

```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

### 2.3 患者注销

**接口地址**: `DELETE /patient/delete`

**接口描述**: 注销当前登录的患者账号（逻辑删除）

**请求头**: 
```
Authorization: Bearer {token}
```

**请求参数**: 无

**响应示例**:

```json
{
  "code": 200,
  "message": "注销成功",
  "data": null
}
```

---

### 2.4 查询我的预约

**接口地址**: `GET /patient/appointments`

**接口描述**: 查询当前登录患者的所有预约记录

**请求头**: 
```
Authorization: Bearer {token}
```

**请求参数**: 无

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "appointmentNo": "202401010001",
      "patientName": "张三",
      "doctorName": "李医生",
      "departmentName": "内科",
      "appointmentTime": "2024-01-15T10:00:00",
      "status": "已预约"
    }
  ]
}
```

---

## 3. 科室管理

### 3.1 查询所有科室

**接口地址**: `GET /department/list`

**接口描述**: 查询所有科室列表

**请求头**: 无需认证

**请求参数**: 无

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "departmentName": "内科",
      "description": "内科疾病诊疗",
      "createTime": "2024-01-01T10:00:00",
      "updateTime": "2024-01-01T10:00:00",
      "deleted": 0
    },
    {
      "id": 2,
      "departmentName": "外科",
      "description": "外科手术及疾病诊疗",
      "createTime": "2024-01-01T10:00:00",
      "updateTime": "2024-01-01T10:00:00",
      "deleted": 0
    }
  ]
}
```

---

## 4. 医生管理

### 4.1 查询所有医生

**接口地址**: `GET /doctor/list`

**接口描述**: 查询所有医生列表

**请求头**: 无需认证

**请求参数**: 无

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "doctorId": "12345678",
      "name": "李医生",
      "departmentId": 1,
      "departmentName": "内科",
      "specialty": "心血管疾病"
    }
  ]
}
```

---

### 4.2 按科室查询医生

**接口地址**: `GET /doctor/list/{departmentId}`

**接口描述**: 根据科室ID查询该科室下的所有医生

**请求头**: 无需认证

**路径参数**:
- `departmentId` (Long): 科室ID

**响应示例**: 同 4.1

---

## 5. 排班管理

### 5.1 查询医生的排班

**接口地址**: `GET /schedule/doctor/{doctorId}`

**接口描述**: 查询指定医生的所有排班信息

**请求头**: 无需认证

**路径参数**:
- `doctorId` (Long): 医生ID

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "doctorId": 1,
      "doctorName": "李医生",
      "scheduleDate": "2024-01-15",
      "startTime": "09:00:00",
      "endTime": "12:00:00",
      "maxAppointments": 10,
      "currentAppointments": 5
    }
  ]
}
```

---

### 5.2 查询可预约的排班

**接口地址**: `GET /schedule/available/{doctorId}`

**接口描述**: 查询指定医生可预约的排班（未满员）

**请求头**: 无需认证

**路径参数**:
- `doctorId` (Long): 医生ID

**响应示例**: 同 5.1（只返回 `currentAppointments < maxAppointments` 的排班）

---

## 6. 预约管理

### 6.1 创建预约

**接口地址**: `POST /appointment/create`

**接口描述**: 创建新的预约记录

**请求头**: 
```
Authorization: Bearer {token}
```

**请求参数**:

```json
{
  "doctorId": 1,                              // 医生ID（必填）
  "scheduleId": 1,                            // 排班ID（必填）
  "appointmentTime": "2024-01-15T10:00:00"    // 预约时间（必填）
}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "预约成功",
  "data": null
}
```

**业务规则**:
- 同一时间段号源不会超售（带并发控制）
- 预约时间必须在排班时间范围内

---

### 6.2 取消预约

**接口地址**: `POST /appointment/cancel/{appointmentId}`

**接口描述**: 取消指定的预约

**请求头**: 无需认证（建议添加认证）

**路径参数**:
- `appointmentId` (Long): 预约ID

**响应示例**:

```json
{
  "code": 200,
  "message": "取消成功",
  "data": null
}
```

**业务规则**:
- 预约时间前2小时内不能取消

---

### 6.3 查询我的预约

**接口地址**: `GET /appointment/my`

**接口描述**: 查询当前登录患者的所有预约记录

**请求头**: 
```
Authorization: Bearer {token}
```

**请求参数**: 无

**响应示例**: 同 2.4

---

## 7. 管理员管理

### 7.1 导入医生和排班信息

**接口地址**: `POST /admin/import`

**接口描述**: 通过Excel文件批量导入医生和排班信息

**请求头**: 
```
Content-Type: multipart/form-data
```

**请求参数**:
- `file` (MultipartFile): Excel文件

**Excel格式**:
| 医生ID | 姓名 | 密码 | 科室 | 专长 | 排班日期 | 开始时间 | 结束时间 | 最大预约数 |
|--------|------|------|------|------|----------|----------|----------|------------|
| 12345678 | 李医生 | 123456 | 内科 | 心血管 | 2024-01-15 | 09:00 | 12:00 | 10 |

**响应示例**:

```json
{
  "code": 200,
  "message": "导入成功",
  "data": null
}
```

---

### 7.2 导出预约记录

**接口地址**: `GET /admin/export/appointments`

**接口描述**: 导出所有预约记录为Excel文件

**请求头**: 无需认证（建议添加认证）

**请求参数**: 无

**响应**: Excel文件下载

**Content-Type**: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`

---

### 7.3 生成月度统计报告PDF

**接口地址**: `GET /admin/report/monthly`

**接口描述**: 生成指定月份的统计报告PDF

**请求头**: 无需认证（建议添加认证）

**请求参数**:
- `year` (int): 年份，例如：2024
- `month` (int): 月份，例如：1

**响应**: PDF文件下载

**Content-Type**: `application/pdf`

**报告内容**:
- 各科室预约量统计
- 医生工作量统计
- 预约状态统计

---

### 7.4 查询所有预约

**接口地址**: `GET /admin/appointments`

**接口描述**: 查询所有预约记录（管理员）

**请求头**: 无需认证（建议添加认证）

**请求参数**: 无

**响应示例**: 同 2.4（返回所有患者的预约记录）

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 服务器错误（业务异常） |

## 常见错误信息

- `患者必须年满10岁才能注册`
- `患者ID已存在`
- `身份证号已存在`
- `手机号已存在`
- `患者ID不存在`
- `密码错误`
- `未授权访问`
- `预约时间前2小时内不能取消`

---

## 注意事项

1. 所有需要认证的接口必须在请求头中携带 `Authorization: Bearer {token}`
2. Token 有效期为 24 小时
3. 日期格式：`yyyy-MM-dd`（如：2024-01-15）
4. 时间格式：`yyyy-MM-ddTHH:mm:ss`（如：2024-01-15T10:00:00）
5. 所有时间使用服务器时区（Asia/Shanghai）

---

## 在线API文档

项目已集成 Knife4j，启动后端服务后可通过以下地址访问在线API文档：

**访问地址**: `http://localhost:8080/doc.html`

在线文档支持：
- 接口在线测试
- 参数说明
- 响应示例
- 数据模型查看

---

**文档版本**: v1.0.0  
**最后更新**: 2024年

