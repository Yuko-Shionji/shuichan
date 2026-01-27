package com.fjnd.aquaculture.traceability;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ✅ 纯净版本，什么都不用加，完美启动
@SpringBootApplication
public class TraceabilityApplication {
    public static void main(String[] args) {
        SpringApplication.run(TraceabilityApplication.class, args);
    }
}