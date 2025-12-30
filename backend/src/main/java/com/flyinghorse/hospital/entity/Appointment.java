package com.flyinghorse.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约实体类
 * 
 * @author 开发团队
 */
@Data
@TableName("appointment")
public class Appointment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 预约号（12位数字，唯一）
     */
    private String appointmentNo;
    
    /**
     * 患者ID
     */
    private Long patientId;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 排班ID
     */
    private Long scheduleId;
    
    /**
     * 预约时间段（具体到分钟）
     */
    private LocalDateTime appointmentTime;
    
    /**
     * 状态：已预约、已取消、已完成
     */
    private String status;
    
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

