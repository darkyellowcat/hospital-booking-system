package com.flyinghorse.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flyinghorse.hospital.dto.ScheduleVO;
import com.flyinghorse.hospital.entity.Department;
import com.flyinghorse.hospital.entity.Doctor;
import com.flyinghorse.hospital.entity.Schedule;
import com.flyinghorse.hospital.mapper.ScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 排班服务类
 * 
 * @author 开发团队
 */
@Service
@RequiredArgsConstructor
public class ScheduleService extends ServiceImpl<ScheduleMapper, Schedule> {
    
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    
    /**
     * 查询医生的排班
     */
    public List<ScheduleVO> getSchedulesByDoctor(Long doctorId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getDoctorId, doctorId);
        wrapper.eq(Schedule::getDeleted, 0);
        // 【临时】移除日期过滤，显示所有排班（包括过去的）
        // LocalDate today = LocalDate.now();
        // wrapper.ge(Schedule::getScheduleDate, today);
        wrapper.orderByAsc(Schedule::getScheduleDate, Schedule::getStartTime);
        
        LocalDate today = LocalDate.now();
        List<Schedule> schedules = this.list(wrapper);
        
        System.out.println("========================================");
        System.out.println("查询医生ID " + doctorId + " 的排班");
        System.out.println("当前日期: " + today);
        System.out.println("【临时】已移除日期过滤，显示所有排班");
        System.out.println("数据库中的排班总数: " + schedules.size());
        
        if (schedules.size() > 0) {
            System.out.println("所有排班详情:");
            for (Schedule s : schedules) {
                boolean isPast = s.getScheduleDate().isBefore(today);
                System.out.println("  - ID: " + s.getId() + ", 日期: " + s.getScheduleDate() + 
                    ", 时间: " + s.getStartTime() + "-" + s.getEndTime() + 
                    ", 最大: " + s.getMaxAppointments() + ", 当前: " + s.getCurrentAppointments() +
                    ", 可用号源: " + (s.getMaxAppointments() - s.getCurrentAppointments()) +
                    ", 是否过期: " + isPast);
            }
        }
        System.out.println("========================================");
        
        return schedules.stream().map(schedule -> {
            ScheduleVO vo = new ScheduleVO();
            vo.setId(schedule.getId());
            vo.setDoctorId(schedule.getDoctorId());
            vo.setScheduleDate(schedule.getScheduleDate());
            vo.setStartTime(schedule.getStartTime());
            vo.setEndTime(schedule.getEndTime());
            vo.setMaxAppointments(schedule.getMaxAppointments());
            vo.setCurrentAppointments(schedule.getCurrentAppointments());
            vo.setAvailableSlots(schedule.getMaxAppointments() - schedule.getCurrentAppointments());
            
            Doctor doctor = doctorService.getById(schedule.getDoctorId());
            if (doctor != null) {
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
     * 查询可预约的排班（有空余号源）
     */
    public List<ScheduleVO> getAvailableSchedules(Long doctorId) {
        List<ScheduleVO> schedules = getSchedulesByDoctor(doctorId);
        
        System.out.println("过滤前（今天及以后）的排班数: " + schedules.size());
        if (schedules.size() > 0) {
            System.out.println("过滤前的排班详情:");
            for (ScheduleVO s : schedules) {
                System.out.println("  - 日期: " + s.getScheduleDate() + ", 时间: " + s.getStartTime() + 
                    "-" + s.getEndTime() + ", 可用号源: " + s.getAvailableSlots());
            }
        }
        
        List<ScheduleVO> availableSchedules = schedules.stream()
                .filter(s -> {
                    boolean available = s.getAvailableSlots() != null && s.getAvailableSlots() > 0;
                    if (!available) {
                        System.out.println("排班被过滤（无可用号源）: " + s.getScheduleDate() + " " + 
                            s.getStartTime() + ", 可用号源: " + s.getAvailableSlots());
                    }
                    return available;
                })
                .collect(Collectors.toList());
        
        System.out.println("医生ID " + doctorId + " 可预约的排班数量: " + availableSchedules.size());
        System.out.println("========================================");
        
        return availableSchedules;
    }
}

