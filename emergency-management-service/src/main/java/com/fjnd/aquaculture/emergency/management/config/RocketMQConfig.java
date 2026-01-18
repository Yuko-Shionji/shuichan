package com.fjnd.aquaculture.emergency.management.config;

import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fjnd.aquaculture.emergency.management.entity.EmergencyEvent;
import com.fjnd.aquaculture.emergency.management.service.EmergencyEventService;
/**
 * RocketMQ配置类
 */
@Configuration
public class RocketMQConfig {

    /**
     * 灾害预警消息监听器
     */
    @Component
    @ConditionalOnProperty(prefix = "rocketmq", name = "enabled", havingValue = "true", matchIfMissing = false)
    @RocketMQMessageListener(
            topic = "disaster-warning-topic",
            consumerGroup = "disaster-warning-consumer-group",
            consumeMode = ConsumeMode.ORDERLY
    )
    public static class DisasterWarningListener implements RocketMQListener<EmergencyEvent> {
        private static final Logger log = LoggerFactory.getLogger(DisasterWarningListener.class);

        @Autowired
        private EmergencyEventService emergencyEventService;

        @Override
        public void onMessage(EmergencyEvent message) {
            try {
                log.info("收到灾害预警消息: {}", message);
                // 处理灾害预警消息
                emergencyEventService.handleDisasterWarning(message);
            } catch (Exception e) {
                log.error("处理灾害预警消息失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 病害预警消息监听器
     */
    @Component
    @ConditionalOnProperty(prefix = "rocketmq", name = "enabled", havingValue = "true", matchIfMissing = false)
    @RocketMQMessageListener(
            topic = "disease-warning-topic",
            consumerGroup = "disease-warning-consumer-group",
            consumeMode = ConsumeMode.ORDERLY
    )
    public static class DiseaseWarningListener implements RocketMQListener<EmergencyEvent> {
        private static final Logger log = LoggerFactory.getLogger(DiseaseWarningListener.class);

        @Autowired
        private EmergencyEventService emergencyEventService;

        @Override
        public void onMessage(EmergencyEvent message) {
            try {
                log.info("收到病害预警消息: {}", message);
                // 处理病害预警消息
                emergencyEventService.handleDiseaseWarning(message);
            } catch (Exception e) {
                log.error("处理病害预警消息失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 执法调度消息监听器
     */
    @Component
    @ConditionalOnProperty(prefix = "rocketmq", name = "enabled", havingValue = "true", matchIfMissing = false)
    @RocketMQMessageListener(
            topic = "law-enforcement-topic",
            consumerGroup = "law-enforcement-consumer-group",
            consumeMode = ConsumeMode.CONCURRENTLY
    )
    public static class LawEnforcementListener implements RocketMQListener<EmergencyEvent> {
        private static final Logger log = LoggerFactory.getLogger(LawEnforcementListener.class);

        @Autowired
        private EmergencyEventService emergencyEventService;

        @Override
        public void onMessage(EmergencyEvent message) {
            try {
                log.info("收到执法调度消息: {}", message);
                // 处理执法调度消息
                emergencyEventService.handleLawEnforcement(message);
            } catch (Exception e) {
                log.error("处理执法调度消息失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 异常水质预警消息监听器
     */
    @Component
    @ConditionalOnProperty(prefix = "rocketmq", name = "enabled", havingValue = "true", matchIfMissing = false)
    @RocketMQMessageListener(
            topic = "sensor-data-alarm-dissolved_oxygen",
            consumerGroup = "water-quality-alarm-consumer-group",
            consumeMode = ConsumeMode.CONCURRENTLY
    )
    public static class WaterQualityAlarmListener implements RocketMQListener<String> {
        private static final Logger log = LoggerFactory.getLogger(WaterQualityAlarmListener.class);

        @Autowired
        private EmergencyEventService emergencyEventService;

        @Override
        public void onMessage(String message) {
            try {
                log.info("收到水质异常预警消息: {}", message);
                // 处理水质异常预警消息
                emergencyEventService.handleWaterQualityAlarm(message);
            } catch (Exception e) {
                log.error("处理水质异常预警消息失败: {}", e.getMessage(), e);
            }
        }
    }
}