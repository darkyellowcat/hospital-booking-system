package com.flyinghorse.hospital.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约视图对象
 * 
 * @author 开发团队
 */
@Data
public class AppointmentVO {
    
    private Long id;
    
    private String appointmentNo;
    
    private String patientName;
    
    private String patientId;
    
    private String doctorName;
    
    private String doctorId;
    
    private String departmentName;
    
    private LocalDateTime appointmentTime;
    
    private String status;
    
    private LocalDateTime createTime;
}

