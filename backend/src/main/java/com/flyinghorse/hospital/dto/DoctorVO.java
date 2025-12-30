package com.flyinghorse.hospital.dto;

import lombok.Data;

/**
 * 医生视图对象
 * 
 * @author 开发团队
 */
@Data
public class DoctorVO {
    
    private Long id;
    
    private String doctorId;
    
    private String name;
    
    private String departmentName;
    
    private String specialty;
}

