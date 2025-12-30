#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
创建管理员医生账号
生成BCrypt加密密码和SQL插入语句
"""

try:
    import bcrypt
except ImportError:
    print("正在安装 bcrypt 库...")
    import subprocess
    import sys
    subprocess.check_call([sys.executable, "-m", "pip", "install", "bcrypt"])
    import bcrypt

# 生成BCrypt密码
password = "admin123"
hashed = bcrypt.hashpw(password.encode('utf-8'), bcrypt.gensalt())
hashed_str = hashed.decode('utf-8')

print("=" * 60)
print("管理员医生账号信息")
print("=" * 60)
print(f"医生ID: admin")
print(f"密码: {password}")
print(f"BCrypt加密后: {hashed_str}")
print("=" * 60)

# 生成SQL插入语句
# 注意：department_id需要根据实际数据库中的科室ID来设置，这里假设使用第一个科室（ID=1）
sql = f"""
-- 插入管理员医生账号
-- 注意：请先确认科室ID，这里使用科室ID=1（内科）
-- 如果科室ID不同，请修改 department_id 的值

INSERT INTO `doctor` (`doctor_id`, `name`, `password`, `department_id`, `specialty`, `deleted`) 
VALUES ('admin', '系统管理员', '{hashed_str}', 1, '系统管理', 0)
ON DUPLICATE KEY UPDATE 
    `name` = '系统管理员',
    `password` = '{hashed_str}',
    `specialty` = '系统管理',
    `deleted` = 0;
"""

print("\nSQL插入语句：")
print(sql)

# 保存SQL到文件
with open('insert_admin_doctor.sql', 'w', encoding='utf-8') as f:
    f.write("-- 插入管理员医生账号\n")
    f.write("-- 医生ID: admin\n")
    f.write("-- 密码: admin123\n")
    f.write("-- 生成时间: " + __import__('datetime').datetime.now().strftime('%Y-%m-%d %H:%M:%S') + "\n\n")
    f.write(sql)

print("\n✅ SQL文件已保存: insert_admin_doctor.sql")
print("\n💡 使用方法：")
print("1. 连接到MySQL数据库")
print("2. 选择数据库: USE hospital_booking;")
print("3. 执行SQL文件: SOURCE insert_admin_doctor.sql;")
print("   或者直接复制SQL语句执行")
print("\n⚠️  注意：请确认科室ID是否正确（默认使用ID=1，即内科）")


