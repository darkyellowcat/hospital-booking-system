package com.flyinghorse.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flyinghorse.hospital.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预约Mapper
 * 
 * @author 开发团队
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}

