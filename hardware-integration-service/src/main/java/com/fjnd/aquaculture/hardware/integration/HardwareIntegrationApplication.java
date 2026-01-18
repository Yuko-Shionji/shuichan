package com.fjnd.aquaculture.hardware.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 硬件集成服务主应用类
 *
 * @author AI算法服务团队
 * @date 2026-01-15
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class HardwareIntegrationApplication {

    /**
     * 主方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HardwareIntegrationApplication.class, args);
    }

}