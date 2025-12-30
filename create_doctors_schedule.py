#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
创建医生信息和排班情况的Excel表格
用于导入到医院预约挂号系统
"""

import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment
from datetime import datetime, timedelta

# 创建工作簿
wb = openpyxl.Workbook()
ws = wb.active
ws.title = "医生排班表"

# 设置表头
headers = ["医生ID", "姓名", "密码", "科室", "专长", "排班日期", "开始时间", "结束时间", "最大预约数"]
header_row = ws[1]

# 设置表头样式
header_fill = PatternFill(start_color="CCCCCC", end_color="CCCCCC", fill_type="solid")
header_font = Font(bold=True, size=12)

for col_idx, header in enumerate(headers, start=1):
    cell = ws.cell(row=1, column=col_idx)
    cell.value = header
    cell.fill = header_fill
    cell.font = header_font
    cell.alignment = Alignment(horizontal="center", vertical="center")

# 示例医生数据
doctors_data = [
    {
        "doctor_id": "10000001",
        "name": "张内科",
        "password": "123456",
        "department": "内科",
        "specialty": "心血管疾病、高血压、糖尿病",
        "schedules": [
            {"date": "2024-12-20", "start": "09:00", "end": "12:00", "max": 10},
            {"date": "2024-12-21", "start": "09:00", "end": "12:00", "max": 10},
            {"date": "2024-12-22", "start": "14:00", "end": "17:00", "max": 8},
        ]
    },
    {
        "doctor_id": "10000002",
        "name": "李外科",
        "password": "123456",
        "department": "外科",
        "specialty": "普外科手术、微创手术",
        "schedules": [
            {"date": "2024-12-20", "start": "08:00", "end": "12:00", "max": 5},
            {"date": "2024-12-22", "start": "08:00", "end": "12:00", "max": 5},
            {"date": "2024-12-23", "start": "14:00", "end": "18:00", "max": 6},
        ]
    },
    {
        "doctor_id": "10000003",
        "name": "王儿科",
        "password": "123456",
        "department": "儿科",
        "specialty": "儿童常见病、生长发育",
        "schedules": [
            {"date": "2024-12-20", "start": "09:00", "end": "11:30", "max": 15},
            {"date": "2024-12-21", "start": "09:00", "end": "11:30", "max": 15},
            {"date": "2024-12-22", "start": "14:30", "end": "17:00", "max": 12},
            {"date": "2024-12-23", "start": "09:00", "end": "11:30", "max": 15},
        ]
    },
    {
        "doctor_id": "10000004",
        "name": "赵妇科",
        "password": "123456",
        "department": "妇科",
        "specialty": "妇科常见病、产前检查",
        "schedules": [
            {"date": "2024-12-20", "start": "08:30", "end": "12:00", "max": 8},
            {"date": "2024-12-21", "start": "14:00", "end": "17:30", "max": 8},
            {"date": "2024-12-23", "start": "08:30", "end": "12:00", "max": 8},
        ]
    },
    {
        "doctor_id": "10000005",
        "name": "刘骨科",
        "password": "123456",
        "department": "骨科",
        "specialty": "骨折、关节疾病、脊柱疾病",
        "schedules": [
            {"date": "2024-12-20", "start": "09:00", "end": "12:00", "max": 6},
            {"date": "2024-12-22", "start": "09:00", "end": "12:00", "max": 6},
            {"date": "2024-12-23", "start": "14:00", "end": "17:00", "max": 5},
        ]
    },
    {
        "doctor_id": "10000006",
        "name": "陈眼科",
        "password": "123456",
        "department": "眼科",
        "specialty": "近视、白内障、眼底疾病",
        "schedules": [
            {"date": "2024-12-21", "start": "08:00", "end": "12:00", "max": 10},
            {"date": "2024-12-22", "start": "14:00", "end": "17:00", "max": 8},
            {"date": "2024-12-23", "start": "08:00", "end": "12:00", "max": 10},
        ]
    },
    {
        "doctor_id": "10000007",
        "name": "周耳鼻喉",
        "password": "123456",
        "department": "耳鼻喉科",
        "specialty": "鼻炎、咽喉炎、听力障碍",
        "schedules": [
            {"date": "2024-12-20", "start": "09:00", "end": "12:00", "max": 12},
            {"date": "2024-12-21", "start": "14:00", "end": "17:00", "max": 10},
            {"date": "2024-12-23", "start": "09:00", "end": "12:00", "max": 12},
        ]
    },
    {
        "doctor_id": "10000008",
        "name": "吴皮肤",
        "password": "123456",
        "department": "皮肤科",
        "specialty": "皮肤病、过敏性疾病、皮肤美容",
        "schedules": [
            {"date": "2024-12-20", "start": "08:30", "end": "12:00", "max": 15},
            {"date": "2024-12-21", "start": "14:00", "end": "17:30", "max": 15},
            {"date": "2024-12-22", "start": "08:30", "end": "12:00", "max": 15},
        ]
    },
]

# 填充数据
row_num = 2
for doctor in doctors_data:
    for schedule in doctor["schedules"]:
        ws.cell(row=row_num, column=1).value = doctor["doctor_id"]
        ws.cell(row=row_num, column=2).value = doctor["name"]
        ws.cell(row=row_num, column=3).value = doctor["password"]
        ws.cell(row=row_num, column=4).value = doctor["department"]
        ws.cell(row=row_num, column=5).value = doctor["specialty"]
        ws.cell(row=row_num, column=6).value = schedule["date"]
        ws.cell(row=row_num, column=7).value = schedule["start"]
        ws.cell(row=row_num, column=8).value = schedule["end"]
        ws.cell(row=row_num, column=9).value = schedule["max"]
        row_num += 1

# 调整列宽
column_widths = {
    "A": 12,  # 医生ID
    "B": 12,  # 姓名
    "C": 10,  # 密码
    "D": 12,  # 科室
    "E": 30,  # 专长
    "F": 12,  # 排班日期
    "G": 10,  # 开始时间
    "H": 10,  # 结束时间
    "I": 12,  # 最大预约数
}

for col, width in column_widths.items():
    ws.column_dimensions[col].width = width

# 设置数据行对齐方式
for row in ws.iter_rows(min_row=2, max_row=ws.max_row):
    for cell in row:
        cell.alignment = Alignment(horizontal="center", vertical="center")

# 保存文件
import os
import sys

filename = "医生排班表.xlsx"
filepath = os.path.abspath(filename)

try:
    wb.save(filepath)
    print("=" * 60)
    print("✅ Excel文件已创建成功！")
    print(f"📁 文件路径: {filepath}")
    print(f"📊 共创建 {len(doctors_data)} 位医生，{row_num - 2} 条排班记录")
    print("=" * 60)
    print("\n文件格式说明:")
    print("列1: 医生ID（8位数字）")
    print("列2: 姓名")
    print("列3: 密码")
    print("列4: 科室名称（必须与数据库中的科室名称一致）")
    print("列5: 专长描述")
    print("列6: 排班日期（格式：yyyy-MM-dd）")
    print("列7: 开始时间（格式：HH:mm）")
    print("列8: 结束时间（格式：HH:mm）")
    print("列9: 最大预约数（可选，默认为1）")
    print(f"\n💡 提示：请在后端管理界面使用此文件导入医生和排班信息")
    print("=" * 60)
except Exception as e:
    print(f"❌ 创建文件失败: {e}", file=sys.stderr)
    sys.exit(1)

