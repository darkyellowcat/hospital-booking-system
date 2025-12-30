package com.flyinghorse.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flyinghorse.hospital.entity.Patient;
import org.apache.ibatis.annotations.Mapper;

/**
 * 患者Mapper
 * 
 * @author 开发团队
 */
@Mapper
public interface PatientMapper extends BaseMapper<Patient> {
}

