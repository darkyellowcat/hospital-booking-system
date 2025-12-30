package com.flyinghorse.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flyinghorse.hospital.entity.Department;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.entity.Schedule;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Excel服务类
 * 
 * @author 开发团队
 */
@Service
@RequiredArgsConstructor
public class ExcelService {
    
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final ScheduleService scheduleService;
    private final com.flyinghorse.hospital.util.PasswordUtil passwordUtil;
    
    /**
     * 导入医生和排班信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void importDoctorsAndSchedules(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
            throw new RuntimeException("文件格式错误，请上传Excel文件（.xlsx或.xls格式）");
        }
        
        Workbook workbook;
        try {
            if (fileName.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(file.getInputStream());
            } else {
                workbook = new HSSFWorkbook(file.getInputStream());
            }
        } catch (Exception e) {
            throw new RuntimeException("无法读取Excel文件，请确保文件格式正确: " + e.getMessage());
        }
        
        Sheet sheet = workbook.getSheetAt(0);
        if (sheet == null) {
            workbook.close();
            throw new RuntimeException("Excel文件没有工作表");
        }
        
        Iterator<Row> rowIterator = sheet.iterator();
        
        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }
        
        List<Doctor> doctors = new ArrayList<>();
        Map<String, List<Map<String, Object>>> scheduleMap = new HashMap<>();
        int rowNumber = 2; // 从第2行开始（第1行是表头）
        
        try {
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                rowNumber++;
                
                // 读取医生信息
                String doctorId = getCellValueAsString(row.getCell(0));
                String doctorName = getCellValueAsString(row.getCell(1));
                String password = getCellValueAsString(row.getCell(2));
                String departmentName = getCellValueAsString(row.getCell(3));
                String specialty = getCellValueAsString(row.getCell(4));
                
                // 跳过空行
                if (doctorId == null || doctorId.trim().isEmpty()) {
                    System.out.println("跳过空行（第" + rowNumber + "行）");
                    continue;
                }
                
                // 清理医生ID（去除可能的科学计数法格式和小数点）
                String cleanedDoctorId = doctorId.trim();
                if (cleanedDoctorId.contains(".") && !cleanedDoctorId.contains("E")) {
                    // 如果是小数格式的数字，转换为整数
                    try {
                        double num = Double.parseDouble(cleanedDoctorId);
                        if (num == (long) num) {
                            cleanedDoctorId = String.valueOf((long) num);
                        }
                    } catch (NumberFormatException e) {
                        // 忽略，保持原值
                    }
                }
                
                // 将清理后的doctorId赋值回原变量，并声明为final用于lambda表达式
                final String finalDoctorId = cleanedDoctorId;
                
                System.out.println("处理第" + rowNumber + "行: 医生ID=" + finalDoctorId + ", 姓名=" + doctorName);
                
                // 验证必填字段
                if (doctorName == null || doctorName.trim().isEmpty()) {
                    throw new RuntimeException("第" + rowNumber + "行：医生姓名不能为空");
                }
                if (password == null || password.trim().isEmpty()) {
                    throw new RuntimeException("第" + rowNumber + "行：密码不能为空");
                }
                if (departmentName == null || departmentName.trim().isEmpty()) {
                    throw new RuntimeException("第" + rowNumber + "行：科室名称不能为空");
                }
            
            // 查找科室
            final String finalDepartmentName = departmentName;
            Department department = departmentService.getAllDepartments().stream()
                    .filter(d -> d.getDepartmentName().equals(finalDepartmentName))
                    .findFirst()
                    .orElse(null);
            
            if (department == null) {
                // 如果科室不存在，创建新科室
                department = new Department();
                department.setDepartmentName(finalDepartmentName);
                department.setDeleted(0);
                departmentService.save(department);
            }
            
            // 检查医生是否已存在（使用查询条件，更准确）
            LambdaQueryWrapper<Doctor> doctorWrapper = new LambdaQueryWrapper<>();
            doctorWrapper.eq(Doctor::getDoctorId, finalDoctorId);
            doctorWrapper.eq(Doctor::getDeleted, 0);
            Doctor existingDoctor = doctorService.getOne(doctorWrapper);
            
            if (existingDoctor == null) {
                Doctor doctor = new Doctor();
                doctor.setDoctorId(finalDoctorId);
                doctor.setName(doctorName);
                doctor.setPassword(passwordUtil.encode(password));
                doctor.setDepartmentId(department.getId());
                doctor.setSpecialty(specialty);
                doctor.setDeleted(0);
                doctors.add(doctor);
                System.out.println("准备添加新医生: " + finalDoctorId + " - " + doctorName);
            } else {
                System.out.println("医生已存在，跳过: " + finalDoctorId + " - " + existingDoctor.getName() + " (ID: " + existingDoctor.getId() + ")");
            }
            
            // 读取排班信息（如果有）
            Cell dateCell = row.getCell(5);
            Cell startTimeCell = row.getCell(6);
            Cell endTimeCell = row.getCell(7);
            Cell maxAppointmentsCell = row.getCell(8);
            
            String scheduleDateStr = getCellValueAsString(dateCell);
            String startTimeStr = getCellValueAsString(startTimeCell);
            String endTimeStr = getCellValueAsString(endTimeCell);
            String maxAppointmentsStr = getCellValueAsString(maxAppointmentsCell);
            
            // 如果日期单元格是日期格式，直接处理
            if (dateCell != null && dateCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(dateCell)) {
                try {
                    java.util.Date date = dateCell.getDateCellValue();
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                    scheduleDateStr = sdf.format(date);
                    System.out.println("从日期单元格读取日期: " + scheduleDateStr);
                } catch (Exception e) {
                    System.err.println("解析日期单元格失败: " + e.getMessage());
                }
            }
            
            // 如果时间单元格是日期格式（包含时间），提取时间部分
            if (startTimeCell != null && startTimeCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(startTimeCell)) {
                try {
                    java.util.Date dateTime = startTimeCell.getDateCellValue();
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm");
                    startTimeStr = sdf.format(dateTime);
                    System.out.println("从日期单元格读取开始时间: " + startTimeStr);
                } catch (Exception e) {
                    System.err.println("解析开始时间单元格失败: " + e.getMessage());
                }
            }
            
            if (endTimeCell != null && endTimeCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(endTimeCell)) {
                try {
                    java.util.Date dateTime = endTimeCell.getDateCellValue();
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm");
                    endTimeStr = sdf.format(dateTime);
                    System.out.println("从日期单元格读取结束时间: " + endTimeStr);
                } catch (Exception e) {
                    System.err.println("解析结束时间单元格失败: " + e.getMessage());
                }
            }
            
            if (scheduleDateStr != null && !scheduleDateStr.isEmpty() 
                && startTimeStr != null && !startTimeStr.isEmpty() 
                && endTimeStr != null && !endTimeStr.isEmpty()) {
                try {
                    // 验证日期格式
                    LocalDate scheduleDate = LocalDate.parse(scheduleDateStr.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    // 检查日期是否合理（不能是1900年之前的日期）
                    if (scheduleDate.getYear() < 2000) {
                        throw new RuntimeException("日期格式错误，日期不能早于2000年: " + scheduleDateStr);
                    }
                    
                    Map<String, Object> scheduleData = new HashMap<>();
                    scheduleData.put("scheduleDate", scheduleDate);
                    scheduleData.put("startTime", LocalTime.parse(startTimeStr.trim(), DateTimeFormatter.ofPattern("HH:mm")));
                    scheduleData.put("endTime", LocalTime.parse(endTimeStr.trim(), DateTimeFormatter.ofPattern("HH:mm")));
                    scheduleData.put("maxAppointments", maxAppointmentsStr == null || maxAppointmentsStr.trim().isEmpty() ? 1 : Integer.parseInt(maxAppointmentsStr.trim()));
                    
                    scheduleMap.computeIfAbsent(finalDoctorId, k -> new ArrayList<>()).add(scheduleData);
                    System.out.println("✅ 添加排班信息: " + finalDoctorId + " - " + scheduleDateStr + " " + startTimeStr + "-" + endTimeStr);
                } catch (Exception e) {
                    System.err.println("❌ 第" + rowNumber + "行排班信息格式错误: " + e.getMessage());
                    System.err.println("   日期: " + scheduleDateStr + ", 开始时间: " + startTimeStr + ", 结束时间: " + endTimeStr);
                    throw new RuntimeException("第" + rowNumber + "行：排班信息格式错误 - " + e.getMessage() + 
                        "（日期格式：yyyy-MM-dd，时间格式：HH:mm）");
                }
            } else {
                System.out.println("第" + rowNumber + "行没有排班信息或排班信息不完整（日期:" + scheduleDateStr + ", 开始:" + startTimeStr + ", 结束:" + endTimeStr + "）");
            }
        }
        
        System.out.println("Excel读取完成，共处理 " + (rowNumber - 2) + " 行数据");
        System.out.println("准备保存的医生数量: " + doctors.size());
        System.out.println("准备保存的排班数量: " + scheduleMap.values().stream().mapToInt(List::size).sum());
        
        } catch (RuntimeException e) {
            System.err.println("❌ 导入过程中发生运行时异常: " + e.getMessage());
            e.printStackTrace();
            workbook.close();
            throw e;
        } catch (Exception e) {
            System.err.println("❌ 导入过程中发生异常: " + e.getMessage());
            e.printStackTrace();
            workbook.close();
            throw new RuntimeException("导入过程中发生错误: " + e.getMessage(), e);
        }
        
        // 批量保存医生
        System.out.println("========================================");
        System.out.println("准备保存 " + doctors.size() + " 位新医生");
        for (Doctor doctor : doctors) {
            try {
                // 保存前再次检查，避免并发问题
                LambdaQueryWrapper<Doctor> checkWrapper = new LambdaQueryWrapper<>();
                checkWrapper.eq(Doctor::getDoctorId, doctor.getDoctorId());
                checkWrapper.eq(Doctor::getDeleted, 0);
                Doctor existing = doctorService.getOne(checkWrapper);
                
                if (existing != null) {
                    System.out.println("⚠️  医生已存在，跳过保存: " + doctor.getDoctorId() + " - " + existing.getName());
                    continue;
                }
                
                doctorService.save(doctor);
                System.out.println("✅ 保存医生成功: " + doctor.getDoctorId() + " - " + doctor.getName());
            } catch (com.baomidou.mybatisplus.core.exceptions.MybatisPlusException e) {
                // 如果是唯一约束冲突，跳过
                if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                    System.out.println("⚠️  医生已存在（唯一约束冲突），跳过: " + doctor.getDoctorId());
                    continue;
                }
                System.err.println("❌ 保存医生失败: " + doctor.getDoctorId() + " - " + e.getMessage());
                throw new RuntimeException("保存医生失败: " + doctor.getDoctorId() + " - " + e.getMessage(), e);
            } catch (Exception e) {
                // 检查是否是SQL唯一约束冲突
                Throwable cause = e.getCause();
                if (cause != null && cause.getMessage() != null && cause.getMessage().contains("Duplicate entry")) {
                    System.out.println("⚠️  医生已存在（唯一约束冲突），跳过: " + doctor.getDoctorId());
                    continue;
                }
                System.err.println("❌ 保存医生失败: " + doctor.getDoctorId() + " - " + e.getMessage());
                throw new RuntimeException("保存医生失败: " + doctor.getDoctorId() + " - " + e.getMessage(), e);
            }
        }
        
        // 保存排班（需要先保存医生，然后根据doctorId查找）
        System.out.println("准备保存排班信息，共 " + scheduleMap.size() + " 位医生的排班");
        int scheduleCount = 0;
        for (Map.Entry<String, List<Map<String, Object>>> entry : scheduleMap.entrySet()) {
            String doctorId = entry.getKey();
            // 使用查询条件查找医生（包括刚保存的和已存在的）
            LambdaQueryWrapper<Doctor> doctorQueryWrapper = new LambdaQueryWrapper<>();
            doctorQueryWrapper.eq(Doctor::getDoctorId, doctorId);
            doctorQueryWrapper.eq(Doctor::getDeleted, 0);
            Doctor doctor = doctorService.getOne(doctorQueryWrapper);
            
            if (doctor == null) {
                System.err.println("⚠️  警告：医生ID " + doctorId + " 不存在，跳过排班信息");
                continue;
            }
            
            System.out.println("为医生 " + doctorId + " 保存 " + entry.getValue().size() + " 条排班记录");
            for (Map<String, Object> scheduleData : entry.getValue()) {
                try {
                    Schedule schedule = new Schedule();
                    schedule.setDoctorId(doctor.getId());
                    schedule.setScheduleDate((LocalDate) scheduleData.get("scheduleDate"));
                    schedule.setStartTime((LocalTime) scheduleData.get("startTime"));
                    schedule.setEndTime((LocalTime) scheduleData.get("endTime"));
                    schedule.setMaxAppointments((Integer) scheduleData.get("maxAppointments"));
                    schedule.setCurrentAppointments(0);
                    schedule.setDeleted(0);
                    scheduleService.save(schedule);
                    scheduleCount++;
                } catch (Exception e) {
                    System.err.println("❌ 保存排班失败: " + e.getMessage());
                    throw new RuntimeException("保存排班失败: " + e.getMessage(), e);
                }
            }
        }
        
        System.out.println("========================================");
        System.out.println("✅ 导入完成！");
        System.out.println("   新医生数量: " + doctors.size());
        System.out.println("   排班记录数量: " + scheduleCount);
        System.out.println("========================================");
        
        workbook.close();
    }
    
    /**
     * 导出预约记录
     */
    public Workbook exportAppointments(List<com.flyinghorse.hospital.dto.AppointmentVO> appointments) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("预约记录");
        
        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"预约号", "患者ID", "患者姓名", "医生ID", "医生姓名", "科室", "预约时间", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(createHeaderStyle(workbook));
        }
        
        // 填充数据
        int rowNum = 1;
        for (com.flyinghorse.hospital.dto.AppointmentVO appointment : appointments) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(appointment.getAppointmentNo());
            row.createCell(1).setCellValue(appointment.getPatientId());
            row.createCell(2).setCellValue(appointment.getPatientName());
            row.createCell(3).setCellValue(appointment.getDoctorId());
            row.createCell(4).setCellValue(appointment.getDoctorName());
            row.createCell(5).setCellValue(appointment.getDepartmentName());
            row.createCell(6).setCellValue(appointment.getAppointmentTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            row.createCell(7).setCellValue(appointment.getStatus());
            row.createCell(8).setCellValue(appointment.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        return workbook;
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        // 处理日期格式
                        try {
                            java.util.Date date = cell.getDateCellValue();
                            // 检查日期是否合理（不能是1900年之前的日期）
                            java.util.Calendar cal = java.util.Calendar.getInstance();
                            cal.setTime(date);
                            int year = cal.get(java.util.Calendar.YEAR);
                            if (year < 2000) {
                                // 可能是Excel日期格式问题，尝试从数字转换
                                double numericValue = cell.getNumericCellValue();
                                // Excel日期从1900-01-01开始计算天数
                                java.util.Date excelEpoch = new java.util.Date(-2208988800000L); // 1900-01-01
                                long days = (long) numericValue - 2; // Excel的1900年bug，需要减2
                                long milliseconds = days * 24 * 60 * 60 * 1000L;
                                date = new java.util.Date(excelEpoch.getTime() + milliseconds);
                            }
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                            return sdf.format(date);
                        } catch (Exception e) {
                            // 如果日期解析失败，尝试作为数字处理
                            double numericValue = cell.getNumericCellValue();
                            if (numericValue == (long) numericValue) {
                                java.text.DecimalFormat df = new java.text.DecimalFormat("#");
                                df.setMaximumFractionDigits(0);
                                return df.format((long) numericValue);
                            }
                            return String.valueOf(numericValue);
                        }
                    } else {
                        // 处理数字格式（医生ID可能是数字）
                        double numericValue = cell.getNumericCellValue();
                        // 如果是整数，去掉小数点，保持原格式（不科学计数法）
                        if (numericValue == (long) numericValue) {
                            long longValue = (long) numericValue;
                            // 使用 DecimalFormat 避免科学计数法
                            java.text.DecimalFormat df = new java.text.DecimalFormat("#");
                            df.setMaximumFractionDigits(0);
                            return df.format(longValue);
                        } else {
                            return String.valueOf(numericValue);
                        }
                    }
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    // 处理公式单元格，获取计算结果
                    try {
                        // 先检查公式结果类型
                        CellType resultType = cell.getCachedFormulaResultType();
                        if (resultType == CellType.STRING) {
                            return cell.getStringCellValue().trim();
                        } else if (resultType == CellType.NUMERIC) {
                            if (DateUtil.isCellDateFormatted(cell)) {
                                // 公式结果是日期
                                java.util.Date date = cell.getDateCellValue();
                                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                                return sdf.format(date);
                            } else {
                                // 公式结果是数字
                                double numValue = cell.getNumericCellValue();
                                if (numValue == (long) numValue) {
                                    java.text.DecimalFormat df = new java.text.DecimalFormat("#");
                                    df.setMaximumFractionDigits(0);
                                    return df.format((long) numValue);
                                }
                                return String.valueOf(numValue);
                            }
                        }
                        return cell.getStringCellValue().trim();
                    } catch (Exception e) {
                        try {
                            double numValue = cell.getNumericCellValue();
                            if (numValue == (long) numValue) {
                                java.text.DecimalFormat df = new java.text.DecimalFormat("#");
                                df.setMaximumFractionDigits(0);
                                return df.format((long) numValue);
                            }
                            return String.valueOf(numValue);
                        } catch (Exception e2) {
                            return "";
                        }
                    }
                case BLANK:
                    return "";
                default:
                    return "";
            }
        } catch (Exception e) {
            System.err.println("读取单元格值失败: " + e.getMessage());
            return "";
        }
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}

