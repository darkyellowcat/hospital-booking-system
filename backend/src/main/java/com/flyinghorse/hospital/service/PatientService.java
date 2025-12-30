package com.flyinghorse.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flyinghorse.hospital.dto.PatientRegisterDTO;
import com.flyinghorse.hospital.entity.Patient;
import com.flyinghorse.hospital.mapper.PatientMapper;
import com.flyinghorse.hospital.util.AgeUtil;
import com.flyinghorse.hospital.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 患者服务类
 * 
 * @author 开发团队
 */
@Service
@RequiredArgsConstructor
public class PatientService extends ServiceImpl<PatientMapper, Patient> {
    
    private final PasswordUtil passwordUtil;
    private final AgeUtil ageUtil;
    
    /**
     * 患者注册
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(PatientRegisterDTO dto) {
        // 验证年龄（年满10岁）
        if (!ageUtil.isAtLeastTenYearsOld(dto.getBirthDate())) {
            throw new RuntimeException("患者必须年满10岁才能注册");
        }
        
        // 检查患者ID是否已存在
        LambdaQueryWrapper<Patient> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Patient::getPatientId, dto.getPatientId());
        wrapper.eq(Patient::getDeleted, 0);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("患者ID已存在");
        }
        
        // 检查身份证号是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Patient::getIdentityId, dto.getIdentityId());
        wrapper.eq(Patient::getDeleted, 0);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("身份证号已存在");
        }
        
        // 检查手机号是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Patient::getPhone, dto.getPhone());
        wrapper.eq(Patient::getDeleted, 0);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("手机号已存在");
        }
        
        // 创建患者
        Patient patient = new Patient();
        patient.setPatientId(dto.getPatientId());
        patient.setName(dto.getName());
        patient.setPassword(passwordUtil.encode(dto.getPassword()));
        patient.setIdentityId(dto.getIdentityId());
        patient.setPhone(dto.getPhone());
        patient.setGender(dto.getGender());
        patient.setBirthDate(dto.getBirthDate());
        patient.setDeleted(0);
        
        this.save(patient);
    }
    
    /**
     * 患者登录
     */
    public Patient login(String patientId, String password) {
        LambdaQueryWrapper<Patient> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Patient::getPatientId, patientId);
        wrapper.eq(Patient::getDeleted, 0);
        Patient patient = this.getOne(wrapper);
        
        if (patient == null) {
            throw new RuntimeException("患者ID不存在");
        }
        
        if (!passwordUtil.matches(password, patient.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        return patient;
    }
    
    /**
     * 患者注销
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Patient patient = this.getById(id);
        if (patient == null) {
            throw new RuntimeException("患者不存在");
        }
        patient.setDeleted(1);
        this.updateById(patient);
    }
    
    /**
     * 更新患者信息（ID和身份证号不可修改）
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePatient(Long id, Patient patient) {
        Patient existingPatient = this.getById(id);
        if (existingPatient == null) {
            throw new RuntimeException("患者不存在");
        }
        
        // 检查手机号是否与其他用户重复
        if (patient.getPhone() != null && !patient.getPhone().equals(existingPatient.getPhone())) {
            LambdaQueryWrapper<Patient> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Patient::getPhone, patient.getPhone());
            wrapper.eq(Patient::getDeleted, 0);
            wrapper.ne(Patient::getId, id); // 排除当前用户
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("手机号已被其他用户使用");
            }
        }
        
        // ID和身份证号不可修改
        patient.setId(id);
        patient.setPatientId(existingPatient.getPatientId());
        patient.setIdentityId(existingPatient.getIdentityId());
        
        // 如果密码不为空，则加密密码
        if (patient.getPassword() != null && !patient.getPassword().isEmpty()) {
            patient.setPassword(passwordUtil.encode(patient.getPassword()));
        } else {
            patient.setPassword(existingPatient.getPassword());
        }
        
        // 如果某些字段为空，保持原值
        if (patient.getName() == null) {
            patient.setName(existingPatient.getName());
        }
        if (patient.getPhone() == null) {
            patient.setPhone(existingPatient.getPhone());
        }
        if (patient.getGender() == null) {
            patient.setGender(existingPatient.getGender());
        }
        if (patient.getBirthDate() == null) {
            patient.setBirthDate(existingPatient.getBirthDate());
        }
        patient.setDeleted(existingPatient.getDeleted());
        
        this.updateById(patient);
    }
}

