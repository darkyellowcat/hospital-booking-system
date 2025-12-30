-- 添加管理员字段到医生表
-- 执行此脚本前请备份数据库

USE `hospital_booking`;

-- 添加 is_admin 字段
ALTER TABLE `doctor` 
ADD COLUMN `is_admin` TINYINT DEFAULT 0 COMMENT '是否管理员：0-普通医生，1-管理员' AFTER `specialty`;

-- 如果需要将某个医生设置为管理员，执行以下SQL（替换医生ID）
-- UPDATE `doctor` SET `is_admin` = 1 WHERE `doctor_id` = '00000001';

