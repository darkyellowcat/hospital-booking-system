package com.flyinghorse.hospital.controller;

import com.flyinghorse.hospital.common.Result;
import com.flyinghorse.hospital.dto.AppointmentVO;
import com.flyinghorse.hospital.service.AppointmentService;
import com.flyinghorse.hospital.service.ExcelService;
import com.flyinghorse.hospital.service.ReportService;
import com.flyinghorse.hospital.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 管理员控制器
 * 
 * @author 开发团队
 */
@Tag(name = "管理员管理", description = "管理员相关接口")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final ExcelService excelService;
    private final AppointmentService appointmentService;
    private final ReportService reportService;
    private final JwtUtil jwtUtil;
    
    @Operation(summary = "导入医生和排班信息")
    @PostMapping("/import")
    public Result<String> importDoctorsAndSchedules(@RequestParam("file") MultipartFile file) {
        try {
            excelService.importDoctorsAndSchedules(file);
            return Result.success("导入成功");
        } catch (Exception e) {
            return Result.error("导入失败：" + e.getMessage());
        }
    }
    
    @Operation(summary = "导出预约记录")
    @GetMapping("/export/appointments")
    public void exportAppointments(
            @RequestParam(required = false) String appointmentNo,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) String doctorName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        try {
            // 获取用户信息
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("未授权访问");
                return;
            }
            
            String token = authHeader.substring(7);
            String userType = jwtUtil.getUserTypeFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            // 解析日期参数
            java.time.LocalDateTime startDateTime = null;
            java.time.LocalDateTime endDateTime = null;
            
            if (startDate != null && !startDate.trim().isEmpty()) {
                try {
                    startDateTime = java.time.LocalDate.parse(startDate.trim()).atStartOfDay();
                } catch (Exception e) {
                    // 日期格式错误，忽略
                }
            }
            
            if (endDate != null && !endDate.trim().isEmpty()) {
                try {
                    endDateTime = java.time.LocalDate.parse(endDate.trim()).atTime(23, 59, 59);
                } catch (Exception e) {
                    // 日期格式错误，忽略
                }
            }
            
            // 根据用户类型决定是否过滤医生ID
            Long doctorId = null;
            if ("doctor".equals(userType)) {
                // 普通医生只能导出自己的预约
                doctorId = userId;
            } else if ("admin".equals(userType)) {
                // 管理员可以导出所有预约，不设置doctorId过滤
                doctorId = null;
            } else {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("无权限访问");
                return;
            }
            
            List<AppointmentVO> appointments = appointmentService.getAppointmentsByCondition(
                    appointmentNo, patientName, doctorName, status, startDateTime, endDateTime, doctorId);
            Workbook workbook = excelService.exportAppointments(appointments);
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = URLEncoder.encode("预约记录_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            workbook.write(response.getOutputStream());
            workbook.close();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("导出失败：" + e.getMessage());
        }
    }
    
    @Operation(summary = "生成月度统计报告PDF")
    @GetMapping("/report/monthly")
    public void generateMonthlyReport(@RequestParam int year, @RequestParam int month, 
                                      HttpServletRequest request, HttpServletResponse response) {
        try {
            // 验证用户身份（仅管理员可以生成报告）
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("未授权访问");
                return;
            }
            
            String token = authHeader.substring(7);
            String userType = jwtUtil.getUserTypeFromToken(token);
            
            if (!"admin".equals(userType)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("无权限访问，仅管理员可以生成月度报告");
                return;
            }
            
            System.out.println("开始生成月度报告 - " + year + "年" + month + "月");
            System.out.println("用户类型: " + userType);
            byte[] pdfBytes = reportService.generateMonthlyReport(year, month);
            System.out.println("月度报告生成成功，PDF大小: " + pdfBytes.length + " 字节");
            
            response.setContentType("application/pdf");
            String fileName = URLEncoder.encode(String.format("月度统计报告_%d年%d月.pdf", year, month), StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            
            response.getOutputStream().write(pdfBytes);
            response.getOutputStream().flush();
            System.out.println("月度报告已发送到客户端");
        } catch (Exception e) {
            System.err.println("生成月度报告失败: " + e.getMessage());
            e.printStackTrace();
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write("生成报告失败：" + e.getMessage());
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }
    
    @Operation(summary = "查询所有预约")
    @GetMapping("/appointments")
    public Result<List<AppointmentVO>> getAllAppointments(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            
            String token = authHeader.substring(7);
            String userType = jwtUtil.getUserTypeFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            List<AppointmentVO> appointments;
            
            if ("admin".equals(userType)) {
                // 管理员可以看到所有预约
                System.out.println("管理员查询所有预约 - 用户ID: " + userId);
                appointments = appointmentService.getAllAppointments();
            } else if ("doctor".equals(userType)) {
                // 普通医生只能看到自己的预约
                System.out.println("医生查询自己的预约 - 医生ID: " + userId);
                appointments = appointmentService.getAppointmentsByDoctor(userId);
            } else {
                return Result.error("无权限访问");
            }
            
            return Result.success(appointments);
        } catch (Exception e) {
            System.err.println("查询预约失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}

