package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.fjnd.aquaculture.marine.supervision.service.SmartFeedingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 智能投喂Service实现类
 */
@Service
public class SmartFeedingServiceImpl implements SmartFeedingService {

    private static final Logger logger = LoggerFactory.getLogger(SmartFeedingServiceImpl.class);

    /**
     * 计算智能投喂策略
     */
    @Override
    public Map<String, Object> calculateFeedingStrategy(String areaId, Map<String, Double> waterQualityData, Map<String, Object> fishGrowthData) {
        try {
            logger.info("计算智能投喂策略，区域ID: {}, 水质数据: {}, 鱼类生长数据: {}", areaId, waterQualityData, fishGrowthData);

            // 初始化结果
            Map<String, Object> result = new HashMap<>();
            StringBuilder decisionBasis = new StringBuilder();

            // 生长阶段映射
            Map<String, Integer> growthStageMap = new HashMap<>();
            growthStageMap.put("seedling", 1); // 幼苗期
            growthStageMap.put("growing", 2); // 成长期
            growthStageMap.put("mature", 3); // 成熟期

            // 获取生长阶段
            String growthStageStr = (String) fishGrowthData.get("growthStage");
            Integer growthStage = growthStageMap.getOrDefault(growthStageStr, 2); // 默认成长期

            // 获取鱼群总重量
            Double totalFishWeight = (Double) fishGrowthData.getOrDefault("totalWeight", 1000.0);

            // 计算投喂量：投喂量 = 鱼体总重 × 3%
            Double optimalFeedingAmount = totalFishWeight * 0.03;
            decisionBasis.append("投喂量计算依据：鱼体总重 × 3%，");

            // 按生长阶段差异化投喂频率
            Integer optimalFeedingFrequency;
            if (growthStage == 1) { // 幼苗期
                optimalFeedingFrequency = 4;
                decisionBasis.append("生长阶段为幼苗期，投喂频率为每日4次");
            } else if (growthStage == 3) { // 成熟期
                optimalFeedingFrequency = 2;
                decisionBasis.append("生长阶段为成熟期，投喂频率为每日2次");
            } else { // 成长期
                optimalFeedingFrequency = 3;
                decisionBasis.append("生长阶段为成长期，投喂频率为每日3次");
            }

            // 水温影响系数
            Double waterTemperature = waterQualityData.getOrDefault("waterTemperature", 25.0);
            if (waterTemperature < 15 || waterTemperature > 30) {
                optimalFeedingAmount *= 0.8; // 水温过低或过高，减少投喂量
                decisionBasis.append("；水温异常，投喂量调整为正常的80%");
            }

            // 溶解氧影响系数
            Double dissolvedOxygen = waterQualityData.getOrDefault("dissolvedOxygen", 6.0);
            if (dissolvedOxygen < 5.0) {
                optimalFeedingAmount *= 0.7; // 溶解氧不足，减少投喂量
                decisionBasis.append("；溶解氧不足，投喂量调整为正常的70%");
            }

            // 构建结果
            result.put("feedingAmount", optimalFeedingAmount);
            result.put("feedingFrequency", optimalFeedingFrequency);
            result.put("decisionBasis", decisionBasis.toString());

            logger.info("计算智能投喂策略完成，结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("计算智能投喂策略失败: {}", e.getMessage(), e);
            // 返回默认结果
            Map<String, Object> defaultResult = new HashMap<>();
            defaultResult.put("feedingAmount", 30.0);
            defaultResult.put("feedingFrequency", 3);
            defaultResult.put("decisionBasis", "由于计算异常，使用默认投喂策略");
            return defaultResult;
        }
    }

    /**
     * 执行智能投喂
     */
    @Override
    public Long executeSmartFeeding(String areaId, Double feedingAmount, Integer feedingFrequency) {
        logger.info("执行智能投喂，区域ID: {}, 投喂量: {}kg, 投喂频率: {}次/天", areaId, feedingAmount, feedingFrequency);

        // 模拟执行智能投喂
        // 在实际项目中，这里应该向投喂设备发送指令

        // 返回模拟的投喂记录ID
        return System.currentTimeMillis();
    }

    /**
     * 获取养殖区域的投喂记录
     */
    @Override
    public List<Map<String, Object>> getFeedingRecords(String areaId, Integer pageNum, Integer pageSize) {
        logger.info("获取养殖区域的投喂记录，区域ID: {}, 页码: {}, 每页条数: {}", areaId, pageNum, pageSize);

        // 模拟投喂记录数据
        List<Map<String, Object>> records = new ArrayList<>();
        Random random = new Random();
        int startIndex = (pageNum - 1) * pageSize;

        for (int i = 0; i < pageSize; i++) {
            Map<String, Object> record = new HashMap<>();
            record.put("id", startIndex + i + 1);
            record.put("areaId", areaId);
            record.put("areaName", "深水网箱区1");
            record.put("deviceId", "device-" + (random.nextInt(100) + 1));
            record.put("feedingAmount", random.nextDouble() * 50 + 10);
            record.put("feedingFrequency", random.nextInt(3) + 2);
            record.put("feedingTime", LocalDateTime.now().minusDays(i));
            record.put("feedingStatus", random.nextInt(3));
            record.put("feedingMode", random.nextInt(2) + 1);
            records.add(record);
        }

        return records;
    }

    /**
     * 获取投喂效果分析
     */
    @Override
    public Map<String, Object> getFeedingAnalysis(String areaId, Integer days) {
        logger.info("获取投喂效果分析，区域ID: {}, 天数: {}", areaId, days);

        // 模拟投喂效果分析数据
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("totalFeedingTimes", days * 3);
        analysis.put("totalFeedingAmount", days * 100.0);
        analysis.put("avgFeedingAmount", 100.0);
        analysis.put("avgFeedUtilization", 85.5);
        analysis.put("avgResidualFeed", 15.0);
        analysis.put("feedWasteReduction", 12.5);

        return analysis;
    }
}