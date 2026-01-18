package com.fjnd.aquaculture.precision.breeding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 精准养殖服务主类
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.fjnd.aquaculture.precision.breeding.mapper")
public class PrecisionBreedingApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrecisionBreedingApplication.class, args);
    }
}
