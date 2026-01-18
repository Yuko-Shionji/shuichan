package com.fjnd.aquaculture.precision.breeding.config;

import com.fjnd.aquaculture.precision.breeding.algorithm.DQNAgent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DQN配置类 - 用于管理DQNAgent作为Spring单例bean
 */
@Configuration
public class DQNConfig {

    /**
     * 创建DQNAgent单例实例
     */
    @Bean
    public DQNAgent dqnAgent() {
        // 初始化DQN智能体
        DQNAgent agent = new DQNAgent();
        
        // 这里可以添加初始化逻辑，例如加载预训练模型
        // agent.loadModel("path/to/model");
        
        return agent;
    }
}
