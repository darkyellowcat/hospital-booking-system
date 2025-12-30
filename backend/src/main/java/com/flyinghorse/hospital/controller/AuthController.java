package com.flyinghorse.hospital.controller;

import com.flyinghorse.hospital.common.Result;
import com.flyinghorse.hospital.dto.LoginDTO;
import com.flyinghorse.hospital.dto.PatientRegisterDTO;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.entity.Patient;
import com.flyinghorse.hospital.service.DoctorService;
import com.flyinghorse.hospital.service.PatientService;
import com.flyinghorse.hospital.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 
 * @author 开发团队
 */
@Tag(name = "认证管理", description = "用户登录、注册接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final JwtUtil jwtUtil;
    
    @Operation(summary = "患者注册")
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody PatientRegisterDTO dto) {
        try {
            patientService.register(dto);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        try {
            String token;
            Long userId;
            String username;
            String actualUserType;
            
            String name = null;
            if ("patient".equals(dto.getUserType())) {
                Patient patient = patientService.login(dto.getUsername(), dto.getPassword());
                token = jwtUtil.generateToken(patient.getPatientId(), "patient", patient.getId());
                userId = patient.getId();
                username = patient.getPatientId();
                name = patient.getName(); // 获取患者姓名
                actualUserType = "patient";
            } else if ("doctor".equals(dto.getUserType())) {
                Doctor doctor = doctorService.login(dto.getUsername(), dto.getPassword());
                // 根据 isAdmin 字段判断是管理员还是普通医生
                actualUserType = (doctor.getIsAdmin() != null && doctor.getIsAdmin() == 1) ? "admin" : "doctor";
                token = jwtUtil.generateToken(doctor.getDoctorId(), actualUserType, doctor.getId());
                userId = doctor.getId();
                username = doctor.getDoctorId();
                name = doctor.getName(); // 获取医生姓名
            } else {
                return Result.error("用户类型错误");
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userId", userId);
            data.put("username", username);
            data.put("userType", actualUserType);
            if (name != null) {
                data.put("name", name); // 返回用户姓名
            }
            
            return Result.success("登录成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

