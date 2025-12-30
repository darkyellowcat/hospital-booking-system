package com.flyinghorse.hospital.controller;

import com.flyinghorse.hospital.common.Result;
import com.flyinghorse.hospital.dto.AppointmentCreateDTO;
import com.flyinghorse.hospital.dto.AppointmentVO;
import com.flyinghorse.hospital.entity.Appointment;
import com.flyinghorse.hospital.service.AppointmentService;
import com.flyinghorse.hospital.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约控制器
 * 
 * @author 开发团队
 */
@Tag(name = "预约管理", description = "预约相关接口")
@RestController
@RequestMapping("/appointment")
@RequiredArgsConstructor
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    private final JwtUtil jwtUtil;
    
    @Operation(summary = "创建预约")
    @PostMapping("/create")
    public Result<String> createAppointment(@Valid @RequestBody AppointmentCreateDTO dto, HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            System.out.println("创建预约 - 从Token获取的用户ID: " + userId);
            System.out.println("创建预约 - DTO: " + dto);
            Appointment appointment = appointmentService.createAppointment(userId, dto);
            System.out.println("创建预约成功 - 预约ID: " + appointment.getId() + ", 预约号: " + appointment.getAppointmentNo());
            return Result.success("预约成功");
        } catch (Exception e) {
            System.err.println("创建预约失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "取消预约")
    @PostMapping("/cancel/{appointmentId}")
    public Result<String> cancelAppointment(@PathVariable Long appointmentId, HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            String token = authHeader.substring(7);
            String userType = jwtUtil.getUserTypeFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);
            
            // 如果是医生，验证是否是自己的预约
            if ("doctor".equals(userType)) {
                appointmentService.cancelAppointmentByDoctor(appointmentId, userId);
            } else {
                // 管理员或患者可以直接取消
                appointmentService.cancelAppointment(appointmentId);
            }
            
            return Result.success("取消成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "完成预约（医生操作）")
    @PostMapping("/complete/{appointmentId}")
    public Result<String> completeAppointment(@PathVariable Long appointmentId, HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            appointmentService.completeAppointment(appointmentId, userId);
            return Result.success("完成成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "查询我的预约")
    @GetMapping("/my")
    public Result<java.util.List<AppointmentVO>> getMyAppointments(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            System.out.println("查询我的预约 - 从Token获取的用户ID: " + userId);
            List<AppointmentVO> appointments = appointmentService.getAppointmentsByPatient(userId);
            System.out.println("查询我的预约 - 返回 " + appointments.size() + " 条记录");
            return Result.success(appointments);
        } catch (Exception e) {
            System.err.println("查询我的预约失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
}

