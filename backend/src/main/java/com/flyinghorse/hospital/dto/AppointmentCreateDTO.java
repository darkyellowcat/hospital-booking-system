package com.flyinghorse.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约创建DTO
 * 
 * @author 开发团队
 */
@Data
public class AppointmentCreateDTO {
    
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    
    @NotNull(message = "排班ID不能为空")
    private Long scheduleId;
    
    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointmentTime;
}

