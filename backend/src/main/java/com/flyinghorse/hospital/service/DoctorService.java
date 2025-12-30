package com.flyinghorse.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flyinghorse.hospital.dto.DoctorVO;
import com.flyinghorse.hospital.entity.Department;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.mapper.DoctorMapper;
import com.flyinghorse.hospital.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 医生服务类
 * 
 * @author 开发团队
 */
@Service
@RequiredArgsConstructor
public class DoctorService extends ServiceImpl<DoctorMapper, Doctor> {
    
    private final PasswordUtil passwordUtil;
    private final DepartmentService departmentService;
    
    /**
     * 医生登录
     */
    public Doctor login(String doctorId, String password) {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Doctor::getDoctorId, doctorId);
        wrapper.eq(Doctor::getDeleted, 0);
        Doctor doctor = this.getOne(wrapper);
        
        if (doctor == null) {
            throw new RuntimeException("医生ID不存在");
        }
        
        if (!passwordUtil.matches(password, doctor.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        return doctor;
    }
    
    /**
     * 按科室查询医生
     */
    public List<DoctorVO> getDoctorsByDepartment(Long departmentId) {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Doctor::getDepartmentId, departmentId);
        wrapper.eq(Doctor::getDeleted, 0);
        List<Doctor> doctors = this.list(wrapper);
        
        return doctors.stream().map(doctor -> {
            DoctorVO vo = new DoctorVO();
            vo.setId(doctor.getId());
            vo.setDoctorId(doctor.getDoctorId());
            vo.setName(doctor.getName());
            vo.setSpecialty(doctor.getSpecialty());
            
            Department department = departmentService.getById(doctor.getDepartmentId());
            if (department != null) {
                vo.setDepartmentName(department.getDepartmentName());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 查询所有医生
     */
    public List<DoctorVO> getAllDoctors() {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Doctor::getDeleted, 0);
        List<Doctor> doctors = this.list(wrapper);
        
        return doctors.stream().map(doctor -> {
            DoctorVO vo = new DoctorVO();
            vo.setId(doctor.getId());
            vo.setDoctorId(doctor.getDoctorId());
            vo.setName(doctor.getName());
            vo.setSpecialty(doctor.getSpecialty());
            
            Department department = departmentService.getById(doctor.getDepartmentId());
            if (department != null) {
                vo.setDepartmentName(department.getDepartmentName());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 根据ID获取医生信息
     */
    public Doctor getDoctorById(Long id) {
        Doctor doctor = this.getById(id);
        if (doctor == null || doctor.getDeleted() == 1) {
            throw new RuntimeException("医生不存在");
        }
        return doctor;
    }
    
    /**
     * 更新医生信息（医生ID和科室ID不可修改）
     */
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void updateDoctor(Long id, Doctor doctor) {
        Doctor existingDoctor = this.getById(id);
        if (existingDoctor == null || existingDoctor.getDeleted() == 1) {
            throw new RuntimeException("医生不存在");
        }
        
        // 医生ID、姓名、科室ID不可修改
        doctor.setId(id);
        doctor.setDoctorId(existingDoctor.getDoctorId());
        doctor.setName(existingDoctor.getName()); // 姓名不可修改
        doctor.setDepartmentId(existingDoctor.getDepartmentId());
        doctor.setIsAdmin(existingDoctor.getIsAdmin()); // 管理员标识不可修改
        
        // 如果密码不为空，则加密密码
        if (doctor.getPassword() != null && !doctor.getPassword().trim().isEmpty()) {
            if (doctor.getPassword().length() < 4) {
                throw new RuntimeException("密码长度至少4位");
            }
            doctor.setPassword(passwordUtil.encode(doctor.getPassword()));
        } else {
            // 如果密码为空，保持原密码
            doctor.setPassword(existingDoctor.getPassword());
        }
        
        this.updateById(doctor);
    }
}

