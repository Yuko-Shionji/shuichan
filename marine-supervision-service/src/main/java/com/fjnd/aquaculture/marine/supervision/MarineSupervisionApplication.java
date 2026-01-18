package com.fjnd.aquaculture.marine.supervision;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 海域监管服务主类
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.fjnd.aquaculture.marine.supervision.mapper")
@EnableScheduling
public class MarineSupervisionApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarineSupervisionApplication.class, args);
    }
}
