package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.marine.supervision.service.BreedingDensityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.Map;

/**
 * 养殖密度WebSocket控制器
 */
@Controller
@CrossOrigin
public class BreedingDensityWebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private BreedingDensityService breedingDensityService;

    /**
     * 定期推送区域密度统计数据
     * 每30秒推送一次
     */
    @Scheduled(fixedRate = 30000)
    public void pushAreaDensityStatistics() {
        // 获取区域密度统计数据
        Map<String, Object> statistics = breedingDensityService.getAreaDensityStatistics();
        // 推送到所有订阅了/topic/statistics的客户端
        messagingTemplate.convertAndSend("/topic/statistics", statistics);
    }

    /**
     * 手动触发推送区域密度统计数据
     */
    @MessageMapping("/statistics/push")
    public void manualPushStatistics() {
        pushAreaDensityStatistics();
    }
}