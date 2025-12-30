package com.flyinghorse.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flyinghorse.hospital.entity.Department;
import com.flyinghorse.hospital.mapper.DepartmentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 科室服务类
 * 
 * @author 开发团队
 */
@Service
public class DepartmentService extends ServiceImpl<DepartmentMapper, Department> {
    
    /**
     * 查询所有科室
     */
    public List<Department> getAllDepartments() {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getDeleted, 0);
        wrapper.orderByAsc(Department::getId);
        return this.list(wrapper);
    }
}

