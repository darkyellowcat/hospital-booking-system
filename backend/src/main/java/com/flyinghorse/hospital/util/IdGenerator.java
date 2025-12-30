package com.flyinghorse.hospital.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flyinghorse.hospital.entity.Appointment;
import com.flyinghorse.hospital.mapper.AppointmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ID生成器工具类
 * 
 * @author 开发团队
 */
@Component
@RequiredArgsConstructor
public class IdGenerator {
    
    private final AppointmentMapper appointmentMapper;
    
    /**
     * 生成12位预约号
     * 格式：年月日(8位) + 序号(4位)
     * 基于数据库查询当天最大预约号，避免重复
     */
    public String generateAppointmentNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询当天最大的预约号
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Appointment::getAppointmentNo, dateStr);
        wrapper.eq(Appointment::getDeleted, 0);
        wrapper.orderByDesc(Appointment::getAppointmentNo);
        wrapper.last("LIMIT 1");
        
        Appointment lastAppointment = appointmentMapper.selectOne(wrapper);
        
        int sequence = 1;
        if (lastAppointment != null && lastAppointment.getAppointmentNo() != null) {
            String lastNo = lastAppointment.getAppointmentNo();
            // 提取序号部分（后4位）
            if (lastNo.length() >= 4) {
                try {
                    String sequenceStr = lastNo.substring(lastNo.length() - 4);
                    sequence = Integer.parseInt(sequenceStr) + 1;
                    // 确保不超过9999
                    if (sequence > 9999) {
                        sequence = 1; // 如果超过，重新开始（理论上一天不会超过9999个预约）
                    }
                } catch (NumberFormatException e) {
                    sequence = 1;
                }
            }
        }
        
        return dateStr + String.format("%04d", sequence);
    }
}

