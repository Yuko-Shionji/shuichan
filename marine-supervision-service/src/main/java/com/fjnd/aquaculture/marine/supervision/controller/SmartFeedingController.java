package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.service.SmartFeedingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能投喂Controller
 */
@Api(tags = "智能投喂")
@RestController
@RequestMapping("/marine-supervision/smart-feeding")
public class SmartFeedingController {

    private static final Logger log = LoggerFactory.getLogger(SmartFeedingController.class);

    @Autowired
    private SmartFeedingService smartFeedingService;

    /**
     * 计算智能投喂策略
     */
    @ApiOperation("计算智能投喂策略")
    @PostMapping("/calculate-strategy")
    public Result<Map<String, Object>> calculateFeedingStrategy(@RequestBody Map<String, Object> request) {
        String areaId = (String) request.get("areaId");
        
        // 安全转换waterQualityData
        Map<String, Double> waterQualityData = new HashMap<>();
        Object waterQualityObj = request.get("waterQualityData");
        if (waterQualityObj instanceof Map) {
            Map<?, ?> waterQualityMap = (Map<?, ?>) waterQualityObj;
            for (Map.Entry<?, ?> entry : waterQualityMap.entrySet()) {
                if (entry.getKey() instanceof String && entry.getValue() != null) {
                    String key = (String) entry.getKey();
                    try {
                        if (entry.getValue() instanceof Number) {
                            waterQualityData.put(key, ((Number) entry.getValue()).doubleValue());
                        } else if (entry.getValue() instanceof String) {
                            waterQualityData.put(key, Double.parseDouble((String) entry.getValue()));
                        }
                    } catch (Exception e) {
                        log.warn("解析水质数据失败: {}", e.getMessage());
                    }
                }
            }
        }
        
        // 安全转换fishGrowthData
        Map<String, Object> fishGrowthData = new HashMap<>();
        Object fishGrowthObj = request.get("fishGrowthData");
        if (fishGrowthObj instanceof Map) {
            Map<?, ?> fishGrowthMap = (Map<?, ?>) fishGrowthObj;
            for (Map.Entry<?, ?> entry : fishGrowthMap.entrySet()) {
                if (entry.getKey() instanceof String) {
                    fishGrowthData.put((String) entry.getKey(), entry.getValue());
                }
            }
        }
        
        Map<String, Object> result = smartFeedingService.calculateFeedingStrategy(areaId, waterQualityData, fishGrowthData);
        return Result.success(result);
    }

    /**
     * 执行智能投喂
     */
    @ApiOperation("执行智能投喂")
    @PostMapping("/execute")
    public Result<Long> executeSmartFeeding(@RequestBody Map<String, Object> request) {
        String areaId = (String) request.get("areaId");
        Double feedingAmount = (Double) request.get("feedingAmount");
        Integer feedingFrequency = (Integer) request.get("feedingFrequency");
        
        Long feedingId = smartFeedingService.executeSmartFeeding(areaId, feedingAmount, feedingFrequency);
        return Result.success(feedingId);
    }

    /**
     * 获取养殖区域的投喂记录
     */
    @ApiOperation("获取养殖区域的投喂记录")
    @GetMapping("/records")
    public Result<List<Map<String, Object>>> getFeedingRecords(
            @RequestParam(required = false) String areaId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        List<Map<String, Object>> records = smartFeedingService.getFeedingRecords(areaId, pageNum, pageSize);
        return Result.success(records);
    }

    /**
     * 获取投喂效果分析
     */
    @ApiOperation("获取投喂效果分析")
    @GetMapping("/analysis")
    public Result<Map<String, Object>> getFeedingAnalysis(
            @RequestParam(required = false) String areaId,
            @RequestParam(defaultValue = "7") Integer days) {
        
        Map<String, Object> analysis = smartFeedingService.getFeedingAnalysis(areaId, days);
        return Result.success(analysis);
    }
}