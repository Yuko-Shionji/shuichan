package com.fjnd.aquaculture.precision.breeding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.precision.breeding.algorithm.DQNAgent;
import com.fjnd.aquaculture.precision.breeding.entity.SmartFeeding;
import com.fjnd.aquaculture.precision.breeding.mapper.SmartFeedingMapper;
import com.fjnd.aquaculture.precision.breeding.service.SmartFeedingService;
import com.fjnd.aquaculture.precision.breeding.entity.vo.SmartFeedingVO;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 智能投喂服务实现类
 */
@Service
public class SmartFeedingServiceImpl extends ServiceImpl<SmartFeedingMapper, SmartFeeding> implements SmartFeedingService {
    
    private static final Logger log = LoggerFactory.getLogger(SmartFeedingServiceImpl.class);

    @Autowired
    private DQNAgent dqnAgent;

    @Override
    public Map<String, Object> calculateFeedingStrategy(String areaId, Map<String, Double> waterQualityData, Map<String, Object> fishGrowthData) {
        // 强化学习(DQN)智能投喂决策算法实现
        // 状态空间: 鱼体规格、摄食率、水温、溶解氧、生长阶段、品种
        // 动作空间: 投喂量、投喂频率
        // 奖励函数: 饲料利用率最大化 + 残饵污染最小化
        
        // 1. 获取状态参数
        Double fishSize = (Double) fishGrowthData.get("fishSize"); // 鱼体规格(cm)
        Double feedingRate = (Double) fishGrowthData.get("feedingRate"); // 摄食率(%)
        Double totalFishWeight = (Double) fishGrowthData.get("totalFishWeight"); // 鱼体总重(kg)
        Double waterTemperature = waterQualityData.get("waterTemperature"); // 水温(°C)
        Double dissolvedOxygen = waterQualityData.get("dissolvedOxygen"); // 溶解氧(mg/L)
        Integer growthStage = (Integer) fishGrowthData.get("growthStage"); // 生长阶段
        String growthStageName = (String) fishGrowthData.get("growthStageName"); // 生长阶段名称
        String speciesId = (String) fishGrowthData.get("speciesId"); // 品种ID
        String speciesName = (String) fishGrowthData.get("speciesName"); // 品种名称
        
        // 2. 计算最优投喂量
        Double optimalFeedingAmount;
        String calculationMethod;
        if (totalFishWeight != null && totalFishWeight > 0) {
            // 品种专属投喂策略计算
            if ("LARGE_YELLOW_CROAKER".equals(speciesId) && "成鱼期".equals(growthStageName)) {
                // 大黄鱼成鱼期：投喂量=鱼体总重×2.5%
                optimalFeedingAmount = totalFishWeight * 0.025;
                calculationMethod = "品种专属法(大黄鱼成鱼期×2.5%)";
            } else if ("SEA_CUCUMBER".equals(speciesId)) {
                // 海参：投喂量=海参总重×3-5%
                optimalFeedingAmount = totalFishWeight * 0.04; // 使用中间值4%
                calculationMethod = "品种专属法(海参×4%)";
            } else {
                // 其他品种：投喂量=鱼体总重×3%
                optimalFeedingAmount = totalFishWeight * 0.03;
                calculationMethod = "通用法(总重×3%)";
            }
        } else {
            // 如果没有总鱼重数据，使用强化学习算法计算
            optimalFeedingAmount = calculateOptimalFeedingAmount(fishSize, feedingRate, waterTemperature, dissolvedOxygen);
            calculationMethod = "强化学习法";
        }
        
        // 3. 计算最优投喂频率
        Integer optimalFeedingFrequency = calculateOptimalFeedingFrequency(waterTemperature, dissolvedOxygen, fishGrowthData);
        
        // 4. 生成决策依据
        StringBuilder decisionBasis = new StringBuilder();
        decisionBasis.append("基于当前状态参数：");
        decisionBasis.append("鱼体规格：").append(fishSize).append("cm, ");
        if (totalFishWeight != null) {
            decisionBasis.append("鱼体总重：").append(totalFishWeight).append("kg, ");
        }
        decisionBasis.append("摄食率：").append(feedingRate).append("%, ");
        if (speciesName != null) {
            decisionBasis.append("品种：").append(speciesName).append(", ");
        } else if (speciesId != null) {
            decisionBasis.append("品种ID：").append(speciesId).append(", ");
        }
        if (growthStageName != null) {
            decisionBasis.append("生长阶段：").append(growthStageName).append(", ");
        } else if (growthStage != null) {
            decisionBasis.append("生长阶段ID：").append(growthStage).append(", ");
        }
        decisionBasis.append("水温：").append(waterTemperature).append("°C, ");
        decisionBasis.append("溶解氧：").append(dissolvedOxygen).append("mg/L\n");
        decisionBasis.append("计算得到最优投喂策略：\n");
        decisionBasis.append("- 投喂量：").append(optimalFeedingAmount).append("kg (").append(calculationMethod).append(")\n");
        decisionBasis.append("- 投喂频率：").append(optimalFeedingFrequency).append("次/天 (根据品种和生长阶段自动调整)");
        
        // 5. 返回智能投喂策略
        Map<String, Object> strategy = new HashMap<>();
        strategy.put("feedingAmount", optimalFeedingAmount);
        strategy.put("feedingFrequency", optimalFeedingFrequency);
        strategy.put("decisionBasis", decisionBasis.toString());
        strategy.put("waterQualityData", waterQualityData);
        strategy.put("fishGrowthData", fishGrowthData);
        strategy.put("calculationMethod", calculationMethod);
        
        return strategy;
    }

    @Override
    public Long executeSmartFeeding(String areaId, Double feedingAmount, Integer feedingFrequency) {
        // 创建智能投喂记录
        SmartFeeding smartFeeding = new SmartFeeding();
        smartFeeding.setAreaId(areaId);
        smartFeeding.setDeviceId(getDeviceIdByAreaId(areaId));
        smartFeeding.setFeedingAmount(feedingAmount);
        smartFeeding.setFeedingFrequency(feedingFrequency);
        smartFeeding.setFeedingTime(LocalDateTime.now());
        smartFeeding.setFeedingStatus(1); // 进行中
        smartFeeding.setFeedingMode(2); // 智能投喂
        smartFeeding.setSmartDecisionBasis("自动计算的最优投喂策略");
        
        // 保存到数据库
        this.save(smartFeeding);
        
        // 5. 发送指令到智能投喂设备
        sendFeedingCommand(smartFeeding);
        
        return smartFeeding.getId();
    }

    @Override
    public List<SmartFeedingVO> getFeedingRecords(String areaId, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        QueryWrapper<SmartFeeding> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(areaId)) {
            queryWrapper.eq("area_id", areaId);
        }
        queryWrapper.orderByDesc("feeding_time");
        
        // 分页查询
        Page<SmartFeeding> page = new Page<>(pageNum, pageSize);
        Page<SmartFeeding> resultPage = this.page(page, queryWrapper);
        
        // 转换为VO
        List<SmartFeedingVO> voList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(resultPage.getRecords())) {
            voList = resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        }
        
        return voList;
    }

    @Override
    public Boolean adjustFeedingStrategy(Long feedingId, Double feedingAmount, Integer feedingFrequency) {
        // 查询原有投喂记录
        SmartFeeding smartFeeding = this.getById(feedingId);
        if (smartFeeding == null) {
            return false;
        }
        
        // 更新投喂策略
        smartFeeding.setFeedingAmount(feedingAmount);
        smartFeeding.setFeedingFrequency(feedingFrequency);
        smartFeeding.setSmartDecisionBasis("人工调整的投喂策略");
        
        // 保存更新
        boolean success = this.updateById(smartFeeding);
        
        // 如果投喂正在进行中，发送更新指令到设备
        if (success && smartFeeding.getFeedingStatus() == 1) {
            sendFeedingCommand(smartFeeding);
        }
        
        return success;
    }

    @Override
    public Map<String, Object> getFeedingAnalysis(String areaId, Integer days) {
        // 构建查询条件
        QueryWrapper<SmartFeeding> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(areaId)) {
            queryWrapper.eq("area_id", areaId);
        }
        // 计算指定天数前的时间
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        queryWrapper.ge("feeding_time", startTime);
        
        // 查询投喂记录
        List<SmartFeeding> feedingList = this.list(queryWrapper);
        
        // 统计分析数据
        Map<String, Object> analysis = new HashMap<>();
        
        if (CollectionUtils.isEmpty(feedingList)) {
            analysis.put("totalFeedingTimes", 0);
            analysis.put("totalFeedingAmount", 0.0);
            analysis.put("avgFeedingAmount", 0.0);
            analysis.put("avgFeedUtilization", 0.0);
            analysis.put("avgResidualFeed", 0.0);
            return analysis;
        }
        
        // 计算总投喂次数
        int totalFeedingTimes = feedingList.size();
        
        // 计算总投喂量
        double totalFeedingAmount = feedingList.stream()
                .mapToDouble(SmartFeeding::getFeedingAmount)
                .sum();
        
        // 计算平均投喂量
        double avgFeedingAmount = totalFeedingAmount / totalFeedingTimes;
        
        // 计算平均饲料利用率
        double avgFeedUtilization = feedingList.stream()
                .filter(f -> f.getFeedUtilization() != null)
                .mapToDouble(SmartFeeding::getFeedUtilization)
                .average()
                .orElse(0.0);
        
        // 计算平均残饵量
        double avgResidualFeed = feedingList.stream()
                .filter(f -> f.getResidualFeed() != null)
                .mapToDouble(SmartFeeding::getResidualFeed)
                .average()
                .orElse(0.0);
        
        // 计算饲料浪费率降低比例（与传统投喂相比）
        double feedWasteReduction = calculateFeedWasteReduction(avgResidualFeed, avgFeedingAmount);
        
        analysis.put("totalFeedingTimes", totalFeedingTimes);
        analysis.put("totalFeedingAmount", totalFeedingAmount);
        analysis.put("avgFeedingAmount", avgFeedingAmount);
        analysis.put("avgFeedUtilization", avgFeedUtilization);
        analysis.put("avgResidualFeed", avgResidualFeed);
        analysis.put("feedWasteReduction", feedWasteReduction);
        
        return analysis;
    }
    
    /**
     * 计算最优投喂量 - 使用DQN强化学习算法
     */
    private Double calculateOptimalFeedingAmount(Double fishSize, Double feedingRate, Double waterTemperature, Double dissolvedOxygen) {
        try {
            // 1. 将状态参数转换为INDArray
            INDArray state = dqnAgent.stateToINDArray(fishSize, feedingRate, waterTemperature, dissolvedOxygen);
            
            // 2. 使用DQN智能体选择最优动作
            int action = dqnAgent.chooseAction(state);
            
            // 3. 将动作转换为实际投喂量
            double optimalAmount = dqnAgent.actionToFeedingAmount(action);
            
            log.info("DQN算法选择的动作: {}, 对应的投喂量: {}kg", action, optimalAmount);
            
            // 4. 确保投喂量在合理范围内 (0.5-50kg)
            return Math.max(0.5, Math.min(optimalAmount, 50.0));
        } catch (Exception e) {
            log.error("DQN算法计算投喂量时出现异常: {}", e.getMessage());
            // 异常处理：回退到传统规则计算方法
            return calculateOptimalFeedingAmountFallback(fishSize, feedingRate, waterTemperature, dissolvedOxygen);
        }
    }
    
    /**
     * 传统规则计算投喂量 - DQN算法异常时的回退方案
     */
    private Double calculateOptimalFeedingAmountFallback(Double fishSize, Double feedingRate, Double waterTemperature, Double dissolvedOxygen) {
        // 基础投喂量计算公式: 基础投喂量 = 鱼体重量 * 摄食率
        Double baseFeedingAmount = fishSize * feedingRate * 0.1; // 简化计算
        
        // 基于水温的调整因子 (最适水温25°C，超出范围则降低投喂量)
        double temperatureFactor = 1.0;
        if (waterTemperature < 15 || waterTemperature > 30) {
            temperatureFactor = 0.5; // 水温不适宜，投喂量减半
        } else if (waterTemperature < 20 || waterTemperature > 28) {
            temperatureFactor = 0.8; // 水温较不适宜，投喂量减少20%
        }
        
        // 基于溶解氧的调整因子 (最适溶解氧6-8mg/L)
        double doFactor = 1.0;
        if (dissolvedOxygen < 3) {
            doFactor = 0.3; // 溶解氧严重不足，大幅减少投喂
        } else if (dissolvedOxygen < 5) {
            doFactor = 0.7; // 溶解氧不足，减少投喂
        } else if (dissolvedOxygen > 9) {
            doFactor = 1.2; // 溶解氧充足，适当增加投喂
        }
        
        // 综合调整因子计算最优投喂量
        Double optimalAmount = baseFeedingAmount * temperatureFactor * doFactor;
        
        // 确保投喂量在合理范围内 (0.5-50kg)
        return Math.max(0.5, Math.min(optimalAmount, 50.0));
    }
    
    /**
     * 计算最优投喂频率
     */
    private Integer calculateOptimalFeedingFrequency(Double waterTemperature, Double dissolvedOxygen, Map<String, Object> fishGrowthData) {
        // 根据鱼类生长阶段和品种确定基础投喂频率
        int baseFrequency;
        
        // 获取生长阶段和品种信息
        Integer growthStage = (Integer) fishGrowthData.get("growthStage"); // 1-鱼苗期, 2-幼鱼期, 3-成鱼期
        String growthStageName = (String) fishGrowthData.get("growthStageName");
        String speciesId = (String) fishGrowthData.get("speciesId");
        String speciesName = (String) fishGrowthData.get("speciesName");
        
        // 品种专属基础投喂频率
        if ("LARGE_YELLOW_CROAKER".equals(speciesId)) {
            // 大黄鱼
            if ("成鱼期".equals(growthStageName)) {
                // 成鱼期每日投喂2-3次（根据水温调整）
                if (waterTemperature >= 22 && waterTemperature <= 28) {
                    baseFrequency = 3;
                } else {
                    baseFrequency = 2;
                }
            } else if ("幼鱼期".equals(growthStageName)) {
                baseFrequency = 4;
            } else {
                baseFrequency = 3;
            }
        } else if ("SEA_CUCUMBER".equals(speciesId)) {
            // 海参
            if (waterTemperature >= 10 && waterTemperature <= 15) {
                baseFrequency = 1; // 适宜水温下每天1次（傍晚）
            } else if (waterTemperature >= 5 && waterTemperature < 10) {
                baseFrequency = 1; // 低水温下每2天1次，这里简化为每天1次但减少投喂量
            } else {
                baseFrequency = 0; // 水温过高或过低时停止投喂
            }
        } else {
            // 其他品种 - 基于生长阶段的通用频率
            if (growthStage != null) {
                switch (growthStage) {
                    case 1: // 鱼苗期
                        baseFrequency = 4; // 鱼苗期每日投喂4次
                        break;
                    case 3: // 成鱼期
                        baseFrequency = 2; // 成鱼期每日投喂2次
                        break;
                    default: // 其他阶段（如幼鱼期）
                        baseFrequency = 3; // 其他阶段每日投喂3次
                }
            } else if (growthStageName != null) {
                if ("鱼苗期".equals(growthStageName) || "fry".equalsIgnoreCase(growthStageName)) {
                    baseFrequency = 4;
                } else if ("成鱼期".equals(growthStageName) || "adult".equalsIgnoreCase(growthStageName)) {
                    baseFrequency = 2;
                } else {
                    baseFrequency = 3;
                }
            } else {
                // 默认投喂频率
                baseFrequency = 3;
            }
        }
        
        // 基于水温的进一步调整（针对非海参品种）
        if (!"SEA_CUCUMBER".equals(speciesId)) {
            if (waterTemperature < 15 || waterTemperature > 30) {
                return Math.max(1, baseFrequency - 2); // 水温不适宜，大幅减少投喂频率
            } else if (waterTemperature < 20 || waterTemperature > 28) {
                return Math.max(1, baseFrequency - 1); // 水温较不适宜，减少1次
            }
        }
        
        // 基于溶解氧调整
        if (dissolvedOxygen < 3) {
            return Math.max(1, baseFrequency - 2); // 溶解氧严重不足，大幅减少投喂频率
        } else if (dissolvedOxygen < 5) {
            return Math.max(1, baseFrequency - 1); // 溶解氧不足，减少1次
        }
        
        return Math.max(0, baseFrequency); // 确保频率不小于0
    }
    
    /**
     * 根据养殖区域ID获取设备ID
     */
    private String getDeviceIdByAreaId(String areaId) {
        // 这里简化处理，实际应该从设备管理系统获取
        return "FEED_" + areaId;
    }
    
    /**
     * 发送投喂指令到智能投喂设备
     */
    private void sendFeedingCommand(SmartFeeding smartFeeding) {
        // TODO: 实现与智能投喂设备的通信
        // 1. 构建MQTT消息
        // 2. 发送到设备管理系统或直接发送到设备
        // 3. 记录发送日志
        log.info("发送投喂指令到设备: {}", smartFeeding);
    }
    
    /**
     * 计算饲料浪费率降低比例
     */
    private double calculateFeedWasteReduction(double avgResidualFeed, double avgFeedingAmount) {
        // 传统投喂的残饵率约为20-30%，智能投喂的残饵率约为5-10%
        double traditionalWasteRate = 0.25; // 传统投喂残饵率25%
        double smartWasteRate = avgFeedingAmount > 0 ? avgResidualFeed / avgFeedingAmount : 0.1;
        
        // 计算降低比例
        return Math.max(0, ((traditionalWasteRate - smartWasteRate) / traditionalWasteRate) * 100);
    }
    
    /**
     * 转换为VO对象
     */
    private SmartFeedingVO convertToVO(SmartFeeding smartFeeding) {
        SmartFeedingVO vo = new SmartFeedingVO();
        // 复制基本属性
        vo.setId(smartFeeding.getId());
        vo.setDeviceId(smartFeeding.getDeviceId());
        vo.setAreaId(smartFeeding.getAreaId());
        vo.setFeedingAmount(smartFeeding.getFeedingAmount());
        vo.setFeedingFrequency(smartFeeding.getFeedingFrequency());
        vo.setFeedingTime(smartFeeding.getFeedingTime());
        vo.setFeedingStatus(smartFeeding.getFeedingStatus());
        vo.setFeedUtilization(smartFeeding.getFeedUtilization());
        vo.setResidualFeed(smartFeeding.getResidualFeed());
        vo.setFeedingMode(smartFeeding.getFeedingMode());
        vo.setSmartDecisionBasis(smartFeeding.getSmartDecisionBasis());
        vo.setCreateTime(smartFeeding.getCreateTime());
        
        // 设置养殖区域名称 (简化处理)
        vo.setAreaName("养殖区" + smartFeeding.getAreaId());
        
        // 设置投喂状态名称
        if (smartFeeding.getFeedingStatus() != null) {
            Map<Integer, String> statusMap = new HashMap<>();
            statusMap.put(0, "未开始");
            statusMap.put(1, "进行中");
            statusMap.put(2, "已完成");
            vo.setFeedingStatusName(statusMap.getOrDefault(smartFeeding.getFeedingStatus(), "未知"));
        }
        
        // 设置投喂模式名称
        if (smartFeeding.getFeedingMode() != null) {
            Map<Integer, String> modeMap = new HashMap<>();
            modeMap.put(1, "定时投喂");
            modeMap.put(2, "智能投喂");
            vo.setFeedingModeName(modeMap.getOrDefault(smartFeeding.getFeedingMode(), "未知"));
        }
        
        return vo;
    }
}
