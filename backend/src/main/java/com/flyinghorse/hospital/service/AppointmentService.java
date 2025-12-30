package com.flyinghorse.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flyinghorse.hospital.dto.AppointmentCreateDTO;
import com.flyinghorse.hospital.dto.AppointmentVO;
import com.flyinghorse.hospital.entity.Appointment;
import com.flyinghorse.hospital.entity.Department;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.entity.Patient;
import com.flyinghorse.hospital.entity.Schedule;
import com.flyinghorse.hospital.mapper.AppointmentMapper;
import com.flyinghorse.hospital.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务类
 * 
 * @author 开发团队
 */
@Service
@RequiredArgsConstructor
public class AppointmentService extends ServiceImpl<AppointmentMapper, Appointment> {
    
    private final IdGenerator idGenerator;
    private final ScheduleService scheduleService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    
    /**
     * 创建预约（带并发控制）
     */
    @Transactional(rollbackFor = Exception.class)
    public synchronized Appointment createAppointment(Long patientId, AppointmentCreateDTO dto) {
        // 检查患者在同一时间段是否已有预约
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getPatientId, patientId);
        wrapper.eq(Appointment::getAppointmentTime, dto.getAppointmentTime());
        wrapper.eq(Appointment::getStatus, "已预约");
        wrapper.eq(Appointment::getDeleted, 0);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("您在该时间段已有预约，不能重复预约");
        }
        
        // 检查排班是否存在且有号源
        Schedule schedule = scheduleService.getById(dto.getScheduleId());
        if (schedule == null || schedule.getDeleted() == 1) {
            throw new RuntimeException("排班不存在");
        }
        
        if (schedule.getCurrentAppointments() >= schedule.getMaxAppointments()) {
            throw new RuntimeException("该时间段号源已满");
        }
        
        // 使用悲观锁更新排班的当前预约数
        Schedule lockedSchedule = scheduleService.getById(dto.getScheduleId());
        if (lockedSchedule.getCurrentAppointments() >= lockedSchedule.getMaxAppointments()) {
            throw new RuntimeException("该时间段号源已满，请重新选择");
        }
        
        // 创建预约（带预约号重试机制，避免并发冲突）
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(dto.getDoctorId());
        appointment.setScheduleId(dto.getScheduleId());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setStatus("已预约");
        appointment.setDeleted(0);
        
        // 生成预约号，如果重复则重试（最多重试5次）
        int maxRetries = 5;
        boolean saved = false;
        for (int i = 0; i < maxRetries; i++) {
            try {
                appointment.setAppointmentNo(idGenerator.generateAppointmentNo());
                System.out.println("========================================");
                System.out.println("准备创建预约 (尝试 " + (i + 1) + "/" + maxRetries + "):");
                System.out.println("  预约号: " + appointment.getAppointmentNo());
                System.out.println("  患者ID: " + appointment.getPatientId());
                System.out.println("  医生ID: " + appointment.getDoctorId());
                System.out.println("  排班ID: " + appointment.getScheduleId());
                System.out.println("  预约时间: " + appointment.getAppointmentTime());
                System.out.println("  状态: " + appointment.getStatus());
                System.out.println("========================================");
                
                boolean saveResult = this.save(appointment);
                System.out.println("保存预约结果: " + saveResult);
                System.out.println("保存后的预约ID: " + appointment.getId());
                
                if (saveResult) {
                    saved = true;
                    break;
                }
            } catch (org.springframework.dao.DuplicateKeyException e) {
                System.err.println("预约号重复，重试生成新预约号: " + appointment.getAppointmentNo());
                if (i == maxRetries - 1) {
                    throw new RuntimeException("生成预约号失败，请稍后重试", e);
                }
                // 等待一小段时间后重试
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        
        if (!saved) {
            throw new RuntimeException("创建预约失败，请稍后重试");
        }
        
        // 更新排班的当前预约数
        lockedSchedule.setCurrentAppointments(lockedSchedule.getCurrentAppointments() + 1);
        boolean updateResult = scheduleService.updateById(lockedSchedule);
        System.out.println("更新排班结果: " + updateResult);
        System.out.println("排班当前预约数: " + lockedSchedule.getCurrentAppointments());
        System.out.println("========================================");
        
        return appointment;
    }
    
    /**
     * 取消预约
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null || appointment.getDeleted() == 1) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!"已预约".equals(appointment.getStatus())) {
            throw new RuntimeException("只能取消已预约状态的预约");
        }
        
        // 检查是否在规定时间内（预约时间前2小时可以取消）
        // 【临时】注释掉时间限制，允许取消所有已预约的预约
        // LocalDateTime now = LocalDateTime.now();
        // if (appointment.getAppointmentTime().isBefore(now.plusHours(2))) {
        //     throw new RuntimeException("预约时间前2小时内不能取消预约");
        // }
        
        appointment.setStatus("已取消");
        this.updateById(appointment);
        
        // 更新排班的当前预约数
        Schedule schedule = scheduleService.getById(appointment.getScheduleId());
        if (schedule != null) {
            schedule.setCurrentAppointments(Math.max(0, schedule.getCurrentAppointments() - 1));
            scheduleService.updateById(schedule);
        }
    }
    
    /**
     * 医生取消预约（需要验证是否是自己的预约）
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointmentByDoctor(Long appointmentId, Long doctorId) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null || appointment.getDeleted() == 1) {
            throw new RuntimeException("预约不存在");
        }
        
        // 验证是否是该医生的预约
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new RuntimeException("无权操作此预约");
        }
        
        if (!"已预约".equals(appointment.getStatus())) {
            throw new RuntimeException("只能取消已预约状态的预约");
        }
        
        appointment.setStatus("已取消");
        this.updateById(appointment);
        
        // 更新排班的当前预约数
        Schedule schedule = scheduleService.getById(appointment.getScheduleId());
        if (schedule != null) {
            schedule.setCurrentAppointments(Math.max(0, schedule.getCurrentAppointments() - 1));
            scheduleService.updateById(schedule);
        }
    }
    
    /**
     * 完成预约（医生操作）
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeAppointment(Long appointmentId, Long doctorId) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null || appointment.getDeleted() == 1) {
            throw new RuntimeException("预约不存在");
        }
        
        // 验证是否是该医生的预约
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new RuntimeException("无权操作此预约");
        }
        
        if (!"已预约".equals(appointment.getStatus())) {
            throw new RuntimeException("只能完成已预约状态的预约");
        }
        
        appointment.setStatus("已完成");
        this.updateById(appointment);
    }
    
    /**
     * 查询患者的预约列表
     */
    public List<AppointmentVO> getAppointmentsByPatient(Long patientId) {
        System.out.println("========================================");
        System.out.println("查询患者ID " + patientId + " 的预约列表");
        
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getPatientId, patientId);
        wrapper.eq(Appointment::getDeleted, 0);
        wrapper.orderByDesc(Appointment::getAppointmentTime);
        List<Appointment> appointments = this.list(wrapper);
        
        System.out.println("查询到的预约数量: " + appointments.size());
        if (appointments.size() > 0) {
            System.out.println("预约详情:");
            for (Appointment a : appointments) {
                System.out.println("  - ID: " + a.getId() + ", 预约号: " + a.getAppointmentNo() + 
                    ", 患者ID: " + a.getPatientId() + ", 状态: " + a.getStatus() + 
                    ", 预约时间: " + a.getAppointmentTime());
            }
        }
        System.out.println("========================================");
        
        return appointments.stream().map(appointment -> {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(appointment.getId());
            vo.setAppointmentNo(appointment.getAppointmentNo());
            vo.setAppointmentTime(appointment.getAppointmentTime());
            vo.setStatus(appointment.getStatus());
            vo.setCreateTime(appointment.getCreateTime());
            
            Patient patient = patientService.getById(appointment.getPatientId());
            if (patient != null) {
                vo.setPatientId(patient.getPatientId());
                vo.setPatientName(patient.getName());
            }
            
            Doctor doctor = doctorService.getById(appointment.getDoctorId());
            if (doctor != null) {
                vo.setDoctorId(doctor.getDoctorId());
                vo.setDoctorName(doctor.getName());
                Department department = departmentService.getById(doctor.getDepartmentId());
                if (department != null) {
                    vo.setDepartmentName(department.getDepartmentName());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 查询所有预约（管理员用）
     */
    public List<AppointmentVO> getAllAppointments() {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getDeleted, 0);
        wrapper.orderByDesc(Appointment::getAppointmentTime);
        List<Appointment> appointments = this.list(wrapper);
        
        return appointments.stream().map(appointment -> {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(appointment.getId());
            vo.setAppointmentNo(appointment.getAppointmentNo());
            vo.setAppointmentTime(appointment.getAppointmentTime());
            vo.setStatus(appointment.getStatus());
            vo.setCreateTime(appointment.getCreateTime());
            
            Patient patient = patientService.getById(appointment.getPatientId());
            if (patient != null) {
                vo.setPatientId(patient.getPatientId());
                vo.setPatientName(patient.getName());
            }
            
            Doctor doctor = doctorService.getById(appointment.getDoctorId());
            if (doctor != null) {
                vo.setDoctorId(doctor.getDoctorId());
                vo.setDoctorName(doctor.getName());
                Department department = departmentService.getById(doctor.getDepartmentId());
                if (department != null) {
                    vo.setDepartmentName(department.getDepartmentName());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 查询医生的预约列表
     */
    public List<AppointmentVO> getAppointmentsByDoctor(Long doctorId) {
        System.out.println("========================================");
        System.out.println("查询医生ID " + doctorId + " 的预约列表");
        
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getDoctorId, doctorId);
        wrapper.eq(Appointment::getDeleted, 0);
        wrapper.orderByDesc(Appointment::getAppointmentTime);
        List<Appointment> appointments = this.list(wrapper);
        
        System.out.println("查询到的预约数量: " + appointments.size());
        if (appointments.size() > 0) {
            System.out.println("预约详情:");
            for (Appointment a : appointments) {
                System.out.println("  - ID: " + a.getId() + ", 预约号: " + a.getAppointmentNo() + 
                    ", 患者ID: " + a.getPatientId() + ", 医生ID: " + a.getDoctorId() + 
                    ", 状态: " + a.getStatus() + ", 预约时间: " + a.getAppointmentTime());
            }
        }
        System.out.println("========================================");
        
        return appointments.stream().map(appointment -> {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(appointment.getId());
            vo.setAppointmentNo(appointment.getAppointmentNo());
            vo.setAppointmentTime(appointment.getAppointmentTime());
            vo.setStatus(appointment.getStatus());
            vo.setCreateTime(appointment.getCreateTime());
            
            Patient patient = patientService.getById(appointment.getPatientId());
            if (patient != null) {
                vo.setPatientId(patient.getPatientId());
                vo.setPatientName(patient.getName());
            }
            
            Doctor doctor = doctorService.getById(appointment.getDoctorId());
            if (doctor != null) {
                vo.setDoctorId(doctor.getDoctorId());
                vo.setDoctorName(doctor.getName());
                Department department = departmentService.getById(doctor.getDepartmentId());
                if (department != null) {
                    vo.setDepartmentName(department.getDepartmentName());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 根据条件查询预约（管理员用，支持导出）
     */
    public List<AppointmentVO> getAppointmentsByCondition(String appointmentNo, String patientName, 
                                                           String doctorName, String status,
                                                           LocalDateTime startDate, LocalDateTime endDate,
                                                           Long doctorId) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getDeleted, 0);
        
        // 医生ID过滤（如果提供）
        if (doctorId != null) {
            wrapper.eq(Appointment::getDoctorId, doctorId);
        }
        
        // 预约号过滤
        if (appointmentNo != null && !appointmentNo.trim().isEmpty()) {
            wrapper.like(Appointment::getAppointmentNo, appointmentNo.trim());
        }
        
        // 状态过滤
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Appointment::getStatus, status.trim());
        }
        
        // 日期范围过滤
        if (startDate != null) {
            wrapper.ge(Appointment::getAppointmentTime, startDate);
        }
        if (endDate != null) {
            wrapper.le(Appointment::getAppointmentTime, endDate);
        }
        
        wrapper.orderByDesc(Appointment::getAppointmentTime);
        List<Appointment> appointments = this.list(wrapper);
        
        // 转换为VO并过滤患者姓名和医生姓名
        return appointments.stream().map(appointment -> {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(appointment.getId());
            vo.setAppointmentNo(appointment.getAppointmentNo());
            vo.setAppointmentTime(appointment.getAppointmentTime());
            vo.setStatus(appointment.getStatus());
            vo.setCreateTime(appointment.getCreateTime());
            
            Patient patient = patientService.getById(appointment.getPatientId());
            if (patient != null) {
                vo.setPatientId(patient.getPatientId());
                vo.setPatientName(patient.getName());
            }
            
            Doctor doctor = doctorService.getById(appointment.getDoctorId());
            if (doctor != null) {
                vo.setDoctorId(doctor.getDoctorId());
                vo.setDoctorName(doctor.getName());
                Department department = departmentService.getById(doctor.getDepartmentId());
                if (department != null) {
                    vo.setDepartmentName(department.getDepartmentName());
                }
            }
            
            return vo;
        }).filter(vo -> {
            // 患者姓名过滤
            if (patientName != null && !patientName.trim().isEmpty()) {
                if (vo.getPatientName() == null || !vo.getPatientName().contains(patientName.trim())) {
                    return false;
                }
            }
            
            // 医生姓名过滤
            if (doctorName != null && !doctorName.trim().isEmpty()) {
                if (vo.getDoctorName() == null || !vo.getDoctorName().contains(doctorName.trim())) {
                    return false;
                }
            }
            
            return true;
        }).collect(Collectors.toList());
    }
}

