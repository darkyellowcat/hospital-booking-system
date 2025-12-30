#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
将CSV文件转换为Excel文件
"""

import csv
import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment

# 读取CSV文件
csv_file = '医生排班表.csv'
excel_file = '医生排班表.xlsx'

# 创建工作簿
wb = openpyxl.Workbook()
ws = wb.active
ws.title = "医生排班表"

# 设置表头样式
header_fill = PatternFill(start_color="CCCCCC", end_color="CCCCCC", fill_type="solid")
header_font = Font(bold=True, size=12)

# 读取CSV并写入Excel
with open(csv_file, 'r', encoding='utf-8') as f:
    reader = csv.reader(f)
    for row_idx, row in enumerate(reader, start=1):
        for col_idx, value in enumerate(row, start=1):
            cell = ws.cell(row=row_idx, column=col_idx)
            cell.value = value
            if row_idx == 1:  # 表头
                cell.fill = header_fill
                cell.font = header_font
                cell.alignment = Alignment(horizontal="center", vertical="center")
            else:
                cell.alignment = Alignment(horizontal="center", vertical="center")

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

# 保存Excel文件
wb.save(excel_file)
print(f"✅ 成功将 {csv_file} 转换为 {excel_file}")
print(f"📊 文件已创建，可以直接用于导入")


