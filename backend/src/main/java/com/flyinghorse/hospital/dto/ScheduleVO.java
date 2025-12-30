package com.flyinghorse.hospital.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 排班视图对象
 * 
 * @author 开发团队
 */
@Data
public class ScheduleVO {
    
    private Long id;
    
    private Long doctorId;
    
    private String doctorName;
    
    private String departmentName;
    
    private LocalDate scheduleDate;
    
    private LocalTime startTime;
    
    private LocalTime endTime;
    
    private Integer maxAppointments;
    
    private Integer currentAppointments;
    
    private Integer availableSlots;
}

