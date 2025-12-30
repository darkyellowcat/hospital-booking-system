package com.flyinghorse.hospital.controller;

import com.flyinghorse.hospital.common.Result;
import com.flyinghorse.hospital.dto.ScheduleVO;
import com.flyinghorse.hospital.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 排班控制器
 * 
 * @author 开发团队
 */
@Tag(name = "排班管理", description = "排班查询接口")
@RestController
@RequestMapping("/schedule")
@RequiredArgsConstructor
public class ScheduleController {
    
    private final ScheduleService scheduleService;
    
    @Operation(summary = "查询医生的排班")
    @GetMapping("/doctor/{doctorId}")
    public Result<List<ScheduleVO>> getSchedulesByDoctor(@PathVariable Long doctorId) {
        return Result.success(scheduleService.getSchedulesByDoctor(doctorId));
    }
    
    @Operation(summary = "查询可预约的排班")
    @GetMapping("/available/{doctorId}")
    public Result<List<ScheduleVO>> getAvailableSchedules(@PathVariable Long doctorId) {
        return Result.success(scheduleService.getAvailableSchedules(doctorId));
    }
}

