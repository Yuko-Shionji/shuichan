package com.fjnd.aquaculture.emergency.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 应急管理服务主类
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.fjnd.aquaculture.emergency.management.mapper")
public class EmergencyManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmergencyManagementApplication.class, args);
    }
}
