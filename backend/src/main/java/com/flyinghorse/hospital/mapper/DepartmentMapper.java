package com.flyinghorse.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flyinghorse.hospital.entity.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * 科室Mapper
 * 
 * @author 开发团队
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}

