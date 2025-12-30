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
 * 创建管理员医生账号
 * 应用启动时自动执行
 * 
 * 使用方法：
 * 1. 确保此类有 @Component 注解（已启用）
 * 2. 启动Spring Boot应用
 * 3. 应用启动后会自动创建admin医生账号
 * 4. 创建完成后，如果不想每次启动都检查，可以注释掉 @Component
 */
@Component
@RequiredArgsConstructor
public class AdminDoctorCreator implements CommandLineRunner {
    
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    
    @Override
    public void run(String... args) throws Exception {
        createAdminDoctor();
    }
    
    /**
     * 创建管理员医生账号
     */
    public void createAdminDoctor() {
        try {
            // 检查admin医生是否已存在
            List<Doctor> existingDoctors = doctorService.list();
            boolean adminExists = existingDoctors.stream()
                    .anyMatch(d -> "admin".equals(d.getDoctorId()) && d.getDeleted() == 0);
            
            if (!adminExists) {
                // 获取第一个科室（默认使用ID=1的科室）
                Long departmentId = 1L;
                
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
                System.out.println("========================================");
                System.out.println("✅ 管理员医生账号创建成功！");
                System.out.println("   医生ID: admin");
                System.out.println("   密码: admin123");
                System.out.println("   科室ID: " + departmentId);
                System.out.println("========================================");
            } else {
                System.out.println("ℹ️  管理员医生账号已存在，跳过创建");
            }
        } catch (Exception e) {
            System.err.println("❌ 创建管理员医生账号失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

