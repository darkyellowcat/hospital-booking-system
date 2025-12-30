package com.flyinghorse.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flyinghorse.hospital.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生Mapper
 * 
 * @author 开发团队
 */
@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {
}

