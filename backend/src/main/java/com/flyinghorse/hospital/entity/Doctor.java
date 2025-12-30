package com.flyinghorse.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医生实体类
 * 
 * @author 开发团队
 */
@Data
@TableName("doctor")
public class Doctor {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 医生ID（8位数字）
     */
    private String doctorId;
    
    /**
     * 姓名
     */
    private String name;
    
    /**
     * 密码（加密）
     */
    private String password;
    
    /**
     * 科室ID
     */
    private Long departmentId;
    
    /**
     * 专长描述
     */
    private String specialty;
    
    /**
     * 是否管理员：0-普通医生，1-管理员
     */
    private Integer isAdmin;
    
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

