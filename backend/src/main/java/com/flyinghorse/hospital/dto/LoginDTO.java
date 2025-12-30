package com.flyinghorse.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录DTO
 * 
 * @author 开发团队
 */
@Data
public class LoginDTO {
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 用户类型：patient-患者，doctor-医生
     */
    @NotBlank(message = "用户类型不能为空")
    private String userType;
}

