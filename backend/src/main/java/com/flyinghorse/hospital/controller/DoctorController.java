package com.flyinghorse.hospital.controller;

import com.flyinghorse.hospital.common.Result;
import com.flyinghorse.hospital.dto.DoctorVO;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.entity.Department;
import com.flyinghorse.hospital.service.DoctorService;
import com.flyinghorse.hospital.service.DepartmentService;
import com.flyinghorse.hospital.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生控制器
 * 
 * @author 开发团队
 */
@Tag(name = "医生管理", description = "医生查询接口")
@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {
    
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final JwtUtil jwtUtil;
    
    @Operation(summary = "查询所有医生")
    @GetMapping("/list")
    public Result<List<DoctorVO>> getAllDoctors() {
        return Result.success(doctorService.getAllDoctors());
    }
    
    @Operation(summary = "按科室查询医生")
    @GetMapping("/list/{departmentId}")
    public Result<List<DoctorVO>> getDoctorsByDepartment(@PathVariable Long departmentId) {
        return Result.success(doctorService.getDoctorsByDepartment(departmentId));
    }
    
    @Operation(summary = "获取我的医生信息")
    @GetMapping("/my")
    public Result<DoctorVO> getMyDoctorInfo(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            Doctor doctor = doctorService.getDoctorById(userId);
            
            // 转换为VO并包含科室名称
            DoctorVO vo = new DoctorVO();
            vo.setId(doctor.getId());
            vo.setDoctorId(doctor.getDoctorId());
            vo.setName(doctor.getName());
            vo.setSpecialty(doctor.getSpecialty());
            
            Department department = departmentService.getById(doctor.getDepartmentId());
            if (department != null) {
                vo.setDepartmentName(department.getDepartmentName());
            }
            
            return Result.success(vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "更新我的医生信息")
    @PutMapping("/my")
    public Result<String> updateMyDoctorInfo(@RequestBody Doctor doctor, HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            doctorService.updateDoctor(userId, doctor);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

