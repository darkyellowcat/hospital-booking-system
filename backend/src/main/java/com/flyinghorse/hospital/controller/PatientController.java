package com.flyinghorse.hospital.controller;

import com.flyinghorse.hospital.common.Result;
import com.flyinghorse.hospital.dto.AppointmentVO;
import com.flyinghorse.hospital.entity.Patient;
import com.flyinghorse.hospital.service.AppointmentService;
import com.flyinghorse.hospital.service.PatientService;
import com.flyinghorse.hospital.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 患者控制器
 * 
 * @author 开发团队
 */
@Tag(name = "患者管理", description = "患者相关接口")
@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {
    
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final JwtUtil jwtUtil;
    
    @Operation(summary = "获取当前患者信息")
    @GetMapping("/info")
    public Result<Patient> getInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            Patient patient = patientService.getById(userId);
            patient.setPassword(null); // 不返回密码
            return Result.success(patient);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "更新患者信息")
    @PutMapping("/info")
    public Result<String> updateInfo(@RequestBody Patient patient, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            patientService.updatePatient(userId, patient);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "患者注销")
    @DeleteMapping("/delete")
    public Result<String> delete(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            patientService.delete(userId);
            return Result.success("注销成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "查询我的预约")
    @GetMapping("/appointments")
    public Result<java.util.List<AppointmentVO>> getMyAppointments(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            return Result.success(appointmentService.getAppointmentsByPatient(userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

