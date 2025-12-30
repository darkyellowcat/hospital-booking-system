package com.flyinghorse.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者实体类
 * 
 * @author 开发团队
 */
@Data
@TableName("patient")
public class Patient {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 患者ID（10位数字）
     */
    private String patientId;
    
    /**
     * 姓名
     */
    private String name;
    
    /**
     * 密码（加密）
     */
    private String password;
    
    /**
     * 身份证号（18位数字）
     */
    private String identityId;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 性别：M-男，F-女
     */
    private String gender;
    
    /**
     * 出生日期（用于年龄验证）
     */
    private LocalDate birthDate;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 删除标志：0-未删除，1-已删除
     */
    private Integer deleted;
}

