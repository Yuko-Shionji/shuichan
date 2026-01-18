package com.fjnd.aquaculture.marine.supervision.service;

import java.util.List;
import java.util.Map;

/**
 * 智能投喂Service接口
 */
public interface SmartFeedingService {

    /**
     * 计算智能投喂策略
     */
    Map<String, Object> calculateFeedingStrategy(String areaId, Map<String, Double> waterQualityData, Map<String, Object> fishGrowthData);

    /**
     * 执行智能投喂
     */
    Long executeSmartFeeding(String areaId, Double feedingAmount, Integer feedingFrequency);

    /**
     * 获取养殖区域的投喂记录
     */
    List<Map<String, Object>> getFeedingRecords(String areaId, Integer pageNum, Integer pageSize);

    /**
     * 获取投喂效果分析
     */
    Map<String, Object> getFeedingAnalysis(String areaId, Integer days);
}