package com.flyinghorse.hospital;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 飞马星球医院预约挂号系统启动类
 * 
 * @author 开发团队
 */
@SpringBootApplication
@MapperScan("com.flyinghorse.hospital.mapper")
public class HospitalBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalBookingApplication.class, args);
    }
}

