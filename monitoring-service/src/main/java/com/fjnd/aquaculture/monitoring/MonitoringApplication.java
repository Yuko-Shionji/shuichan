package com.fjnd.aquaculture.monitoring;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import com.alibaba.cloud.nacos.discovery.NacosDiscoveryAutoConfiguration;

/**
 * 监控服务主类
 */
@SpringBootApplication
@EnableAdminServer
@EnableAutoConfiguration(exclude = {NacosDiscoveryAutoConfiguration.class})
public class MonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonitoringApplication.class, args);
    }
}