-- 飞马星球医院预约挂号系统数据库脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `hospital_booking` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `hospital_booking`;

-- 科室表
CREATE TABLE IF NOT EXISTS `department` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '科室ID',
    `department_name` VARCHAR(30) NOT NULL COMMENT '科室名称',
    `description` VARCHAR(500) COMMENT '科室描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
    UNIQUE KEY `uk_department_name` (`department_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='科室表';

-- 患者表
CREATE TABLE IF NOT EXISTS `patient` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `patient_id` VARCHAR(10) NOT NULL COMMENT '患者ID（10位数字）',
    `name` VARCHAR(20) NOT NULL COMMENT '姓名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    `identity_id` VARCHAR(18) NOT NULL COMMENT '身份证号（18位数字）',
    `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
    `gender` CHAR(1) NOT NULL COMMENT '性别：M-男，F-女',
    `birth_date` DATE COMMENT '出生日期（用于年龄验证）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
    UNIQUE KEY `uk_patient_id` (`patient_id`),
    UNIQUE KEY `uk_identity_id` (`identity_id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='患者表';

-- 医生表
CREATE TABLE IF NOT EXISTS `doctor` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `doctor_id` VARCHAR(8) NOT NULL COMMENT '医生ID（8位数字）',
    `name` VARCHAR(20) NOT NULL COMMENT '姓名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    `department_id` BIGINT NOT NULL COMMENT '科室ID',
    `specialty` VARCHAR(200) COMMENT '专长描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
    UNIQUE KEY `uk_doctor_id` (`doctor_id`),
    KEY `idx_department_id` (`department_id`),
    CONSTRAINT `fk_doctor_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='医生表';

-- 排班表
CREATE TABLE IF NOT EXISTS `schedule` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `schedule_date` DATE NOT NULL COMMENT '排班日期',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `max_appointments` INT DEFAULT 1 COMMENT '最大预约数',
    `current_appointments` INT DEFAULT 0 COMMENT '当前预约数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_schedule_date` (`schedule_date`),
    CONSTRAINT `fk_schedule_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='排班表';

-- 预约表
CREATE TABLE IF NOT EXISTS `appointment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `appointment_no` VARCHAR(12) NOT NULL COMMENT '预约号（12位数字，唯一）',
    `patient_id` BIGINT NOT NULL COMMENT '患者ID',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `schedule_id` BIGINT NOT NULL COMMENT '排班ID',
    `appointment_time` DATETIME NOT NULL COMMENT '预约时间段（具体到分钟）',
    `status` VARCHAR(20) NOT NULL DEFAULT '已预约' COMMENT '状态：已预约、已取消、已完成',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
    UNIQUE KEY `uk_appointment_no` (`appointment_no`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_schedule_id` (`schedule_id`),
    KEY `idx_appointment_time` (`appointment_time`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_appointment_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
    CONSTRAINT `fk_appointment_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`),
    CONSTRAINT `fk_appointment_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `schedule` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- 插入初始科室数据
INSERT INTO `department` (`department_name`, `description`) VALUES
('内科', '内科疾病诊疗'),
('外科', '外科手术及疾病诊疗'),
('儿科', '儿童疾病诊疗'),
('妇科', '妇科疾病诊疗'),
('骨科', '骨科疾病诊疗'),
('眼科', '眼科疾病诊疗'),
('耳鼻喉科', '耳鼻喉科疾病诊疗'),
('皮肤科', '皮肤科疾病诊疗');

