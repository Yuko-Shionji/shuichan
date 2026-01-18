package com.fjnd.aquaculture.industry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

/**
 * 产业服务主类
 */
@SpringBootApplication(
    scanBasePackageClasses = {
        IndustryApplication.class
    }
)
@EnableAutoConfiguration(
    excludeName = {
        "*Swagger*",
        "*swagger*",
        "*Springfox*",
        "*springfox*"
    }
)
@MapperScan("com.fjnd.aquaculture.industry.mapper")
public class IndustryApplication {

    public static void main(String[] args) {
        SpringApplication.run(IndustryApplication.class, args);
    }
}
