package com.travel.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.travel.platform.mapper")
@EnableScheduling
public class TravelPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelPlatformApplication.class, args);
        System.out.println("========================================");
        System.out.println("  旅游行程规划平台启动成功!");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
