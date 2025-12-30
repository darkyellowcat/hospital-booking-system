package com.flyinghorse.hospital.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * 患者注册DTO
 * 
 * @author 开发团队
 */
@Data
public class PatientRegisterDTO {
    
    @NotBlank(message = "患者ID不能为空")
    @Pattern(regexp = "^\\d{10}$", message = "患者ID必须是10位数字")
    private String patientId;
    
    @NotBlank(message = "姓名不能为空")
    @Size(max = 20, message = "姓名最多20个字符")
    private String name;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 4, message = "密码至少4位")
    private String password;
    
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^\\d{18}$", message = "身份证号必须是18位数字")
    private String identityId;
    
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^[MF]$", message = "性别必须是M(男)或F(女)")
    private String gender;
    
    @NotNull(message = "出生日期不能为空")
    @Past(message = "出生日期必须是过去的日期")
    private LocalDate birthDate;
}

