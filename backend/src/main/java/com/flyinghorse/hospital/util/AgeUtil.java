package com.flyinghorse.hospital.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;

/**
 * 年龄工具类
 * 
 * @author 开发团队
 */
@Component
public class AgeUtil {
    
    /**
     * 计算年龄
     */
    public int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
    
    /**
     * 验证是否年满10岁
     */
    public boolean isAtLeastTenYearsOld(LocalDate birthDate) {
        return calculateAge(birthDate) >= 10;
    }
}

