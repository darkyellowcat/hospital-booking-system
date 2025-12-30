-- 插入管理员医生账号
-- 医生ID: admin
-- 密码: admin123
-- 
-- 注意：请先确认科室ID，这里使用科室ID=1（内科）
-- 如果科室ID不同，请修改 department_id 的值
-- 
-- 使用方法：
-- 1. 连接到MySQL数据库
-- 2. 选择数据库: USE hospital_booking;
-- 3. 执行此SQL文件: SOURCE insert_admin_doctor.sql;
--    或者直接复制SQL语句执行

-- 检查并插入管理员医生
-- 如果医生ID已存在，则更新密码和相关信息
INSERT INTO `doctor` (`doctor_id`, `name`, `password`, `department_id`, `specialty`, `deleted`) 
VALUES ('admin', '系统管理员', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '系统管理', 0)
ON DUPLICATE KEY UPDATE 
    `name` = '系统管理员',
    `password` = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    `specialty` = '系统管理',
    `deleted` = 0;

-- 验证插入结果
SELECT `id`, `doctor_id`, `name`, `department_id`, `specialty`, `deleted` 
FROM `doctor` 
WHERE `doctor_id` = 'admin';


