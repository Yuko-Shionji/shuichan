package com.fjnd.aquaculture.industry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * 行业服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.fjnd.aquaculture"})
public class IndustryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IndustryServiceApplication.class, args);
    }

}
