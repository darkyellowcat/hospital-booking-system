package com.flyinghorse.hospital.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.service.DoctorService;
import com.flyinghorse.hospital.service.DepartmentService;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * 创建管理员医生账号的工具类
 * 启动时自动创建（如果不存在）
 * 
 * 使用方法：取消下面的 @Component 注释，启动应用后会自动创建
 * 创建完成后，建议重新注释掉 @Component，避免每次启动都检查
 */
// @Component
@RequiredArgsConstructor
public class CreateAdminDoctor implements CommandLineRunner {
    
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    
    @Override
    public void run(String... args) throws Exception {
        // 检查admin医生是否已存在
        List<Doctor> existingDoctors = doctorService.list();
        boolean adminExists = existingDoctors.stream()
                .anyMatch(d -> "admin".equals(d.getDoctorId()) && d.getDeleted() == 0);
        
        if (!adminExists) {
            // 获取第一个科室（或指定科室ID）
            Long departmentId = 1L; // 默认使用ID=1的科室（内科）
            
            // 创建管理员医生
            Doctor adminDoctor = new Doctor();
            adminDoctor.setDoctorId("admin");
            adminDoctor.setName("系统管理员");
            
            // 加密密码 admin123
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            adminDoctor.setPassword(encoder.encode("admin123"));
            
            adminDoctor.setDepartmentId(departmentId);
            adminDoctor.setSpecialty("系统管理");
            adminDoctor.setDeleted(0);
            
            doctorService.save(adminDoctor);
            System.out.println("✅ 管理员医生账号创建成功！");
            System.out.println("   医生ID: admin");
            System.out.println("   密码: admin123");
        } else {
            System.out.println("ℹ️  管理员医生账号已存在");
        }
    }
}


