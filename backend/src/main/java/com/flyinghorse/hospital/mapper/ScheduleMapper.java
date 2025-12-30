package com.flyinghorse.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flyinghorse.hospital.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 排班Mapper
 * 
 * @author 开发团队
 */
@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
}

