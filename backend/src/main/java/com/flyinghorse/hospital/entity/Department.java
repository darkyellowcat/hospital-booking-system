package com.flyinghorse.hospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 科室实体类
 * 
 * @author 开发团队
 */
@Data
@TableName("department")
public class Department {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 科室名称
     */
    private String departmentName;
    
    /**
     * 科室描述
     */
    private String description;
    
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

