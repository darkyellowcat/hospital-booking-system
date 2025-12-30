package com.flyinghorse.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 排班实体类
 * 
 * @author 开发团队
 */
@Data
@TableName("schedule")
public class Schedule {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 排班日期
     */
    private LocalDate scheduleDate;
    
    /**
     * 开始时间
     */
    private LocalTime startTime;
    
    /**
     * 结束时间
     */
    private LocalTime endTime;
    
    /**
     * 最大预约数
     */
    private Integer maxAppointments;
    
    /**
     * 当前预约数
     */
    private Integer currentAppointments;
    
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

