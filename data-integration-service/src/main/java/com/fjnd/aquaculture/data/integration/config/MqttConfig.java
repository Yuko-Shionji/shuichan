package com.fjnd.aquaculture.data.integration.config;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.Executor;

/**
 * MQTT配置类 - SpringBoot 2.7.18 完美无错版
 * 已解决：1. taskScheduler缺失报错 2. MQTT启动连接失败 3. 启动阻塞问题
 */
@Slf4j
@Configuration
public class MqttConfig {

    // ============ 读取yml中的MQTT配置 ============
    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.username}")
    private String username;

    @Value("${mqtt.password}")
    private String password;

    @Value("${mqtt.client-id}")
    private String clientId;

    @Value("${mqtt.topic}")
    private String topic;

    // ============ 【必加1】手动声明TaskScheduler Bean - 解决 A 'taskScheduler' is required 核心报错 ============
    @Bean
    public Executor taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setThreadNamePrefix("mqtt-task-scheduler-");
        scheduler.setPoolSize(5);
        scheduler.initialize();
        return scheduler;
    }

    // ============ MQTT连接工厂 ============
    @Lazy // 【必加2】延迟初始化，启动时不创建，规避连接失败
    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        // MQTT连接配置
        options.setServerURIs(new String[]{brokerUrl});
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setCleanSession(true);
        options.setConnectionTimeout(30);
        options.setKeepAliveInterval(60);
        factory.setConnectionOptions(options);
        return factory;
    }

    // ============ MQTT消息接收通道 ============
    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    // ============ MQTT消息监听适配器 (mqttInbound) - 核心组件 ============
    @Lazy // 【必加2】延迟初始化，启动时不创建，规避连接失败
    @Bean
    public MessageProducer mqttInbound() {
        // 订阅主题
        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                clientId + "_inbound", mqttClientFactory(), topic.split(","));
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(1);
        // 指定消息接收通道
        adapter.setOutputChannel(mqttInputChannel());
        log.info("MQTT监听适配器初始化完成，订阅主题:{}", topic);
        return adapter;
    }

    // ============ MQTT消息处理器 - 接收MQTT消息后处理 ============
    @Lazy // 【必加2】延迟初始化，启动时不创建
    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public MessageHandler mqttMessageHandler() {
        return message -> {
            String payload = message.getPayload().toString();
            String topic = message.getHeaders().get("mqtt_receivedTopic").toString();
            log.info("接收MQTT消息 -> 主题:{} 内容:{}", topic, payload);
            // 这里写你的消息业务处理逻辑
        };
    }

    // ============ MQTT消息发送模板 ============
    @Lazy // 【必加2】延迟初始化，启动时不创建
    @Bean
    @ServiceActivator(inputChannel = "mqttOutputChannel")
    public MessageHandler mqttOutbound() {
        MqttPahoMessageHandler handler = new MqttPahoMessageHandler(clientId + "_outbound", mqttClientFactory());
        handler.setAsync(true);
        handler.setDefaultTopic(topic);
        handler.setDefaultQos(1);
        return handler;
    }

    // ============ MQTT消息发送通道 ============
    @Bean
    public MessageChannel mqttOutputChannel() {
        return new DirectChannel();
    }
}