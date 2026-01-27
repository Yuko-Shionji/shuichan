package com.fjnd.aquaculture.precision.breeding.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.precision.breeding.entity.DiseaseWarning;
import com.fjnd.aquaculture.precision.breeding.mapper.DiseaseWarningMapper;
import com.fjnd.aquaculture.precision.breeding.service.DiseaseWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 病害预警服务实现类
 */
@Service
public class DiseaseWarningServiceImpl extends ServiceImpl<DiseaseWarningMapper, DiseaseWarning> implements DiseaseWarningService {

    @Autowired
    private DiseaseWarningMapper diseaseWarningMapper;

    /**
     * 病害图像诊断
     */
    @Override
    public DiseaseWarning imageDiagnosis(String imageUrl, String areaId) {
        // 调用AI算法服务进行病害图像诊断
        System.out.println("开始处理病害图像：" + imageUrl);
        
        // 模拟诊断结果
        DiseaseWarning warning = new DiseaseWarning();
        warning.setAreaId(areaId);
        warning.setDiseaseType("大黄鱼白点病");
        warning.setWarningLevel(2); // 中风险
        warning.setWarningProbability(85.5);
        warning.setWarningTime(LocalDateTime.now());
        warning.setWarningReason("水温突变，寄生虫感染风险增加");
        warning.setSmartPrescription("1. 水温升至28°C，持续3天；2. 使用硫酸铜0.5ppm全池泼洒；3. 加强换水");
        warning.setHandleStatus(0); // 未处理
        
        // 保存记录
        this.save(warning);
        
        return warning;
    }

    // 违禁渔药列表
    private static final List<String> PROHIBITED_DRUGS = Arrays.asList(
        "孔雀石绿", "氯霉素", "硝基呋喃类", "喹乙醇", "己烯雌酚", 
        "甲硝唑", "林丹", "毒杀芬", "氟苯尼考胺", "呋喃唑酮"
    );
    
    /**
     * 智能处方生成
     */
    @Override
    public String generateSmartPrescription(String diseaseType, String areaId) {
        // 根据病害类型和区域生成智能处方
        // 整合宁德地区大黄鱼/海参常见病害库，严格过滤违禁渔药
        StringBuilder prescriptionBuilder = new StringBuilder();
        
        if ("大黄鱼白点病".equals(diseaseType)) {
            prescriptionBuilder.append("【大黄鱼白点病-智能处方】\n");
            prescriptionBuilder.append("1. 水温控制：将水温缓慢升至28°C，持续3天\n");
            prescriptionBuilder.append("2. 药物治疗：使用硫酸铜0.5ppm全池泼洒，注意避开浮头时段\n");
            prescriptionBuilder.append("3. 水质调节：每天换水10-15%，保持水质清新\n");
            prescriptionBuilder.append("4. 投喂管理：减少投喂量30%，避免水质恶化\n");
            prescriptionBuilder.append("5. 预防措施：定期检测水温变化，避免突变\n");
        } else if ("大黄鱼锥体虫病".equals(diseaseType)) {
            prescriptionBuilder.append("【大黄鱼锥体虫病-智能处方】\n");
            prescriptionBuilder.append("1. 药物治疗：使用硫酸亚铁0.3ppm + 硫酸铜0.7ppm合剂全池泼洒\n");
            prescriptionBuilder.append("2. 投喂管理：配合饲料中添加免疫增强剂，连续投喂7天\n");
            prescriptionBuilder.append("3. 水质调节：保持pH值在7.8-8.2之间\n");
            prescriptionBuilder.append("4. 预防措施：定期清理网箱，减少寄生虫滋生\n");
        } else if ("大黄鱼弧菌病".equals(diseaseType)) {
            prescriptionBuilder.append("【大黄鱼弧菌病-智能处方】\n");
            prescriptionBuilder.append("1. 药物治疗：使用聚维酮碘0.5ppm全池泼洒消毒\n");
            prescriptionBuilder.append("2. 投喂管理：配合饲料+免疫增强剂（如β-葡聚糖），每公斤饲料添加2克\n");
            prescriptionBuilder.append("3. 增氧措施：保持溶解氧在6mg/L以上\n");
            prescriptionBuilder.append("4. 预防措施：定期使用有益菌调节水质\n");
        } else if ("海参腐皮病".equals(diseaseType)) {
            prescriptionBuilder.append("【海参腐皮病-智能处方】\n");
            prescriptionBuilder.append("1. 药物治疗：使用二氧化氯0.3ppm全池泼洒\n");
            prescriptionBuilder.append("2. 环境处理：提高水位1-2米，减少应激\n");
            prescriptionBuilder.append("3. 投喂管理：减少投喂量50%，添加Vc等免疫增强剂\n");
            prescriptionBuilder.append("4. 预防措施：定期检测参池底质，及时清理有机物\n");
        } else if ("对虾白斑病".equals(diseaseType)) {
            prescriptionBuilder.append("【对虾白斑病-智能处方】\n");
            prescriptionBuilder.append("1. 立即停料24小时\n");
            prescriptionBuilder.append("2. 药物治疗：使用二氧化氯0.3ppm消毒\n");
            prescriptionBuilder.append("3. 水质调节：泼洒有益菌（如芽孢杆菌）调节水质\n");
            prescriptionBuilder.append("4. 增氧措施：保持溶解氧在5mg/L以上\n");
        } else {
            prescriptionBuilder.append("【未知病害-智能处方】\n");
            prescriptionBuilder.append("1. 立即取样送检\n");
            prescriptionBuilder.append("2. 加强水质监测\n");
            prescriptionBuilder.append("3. 减少投喂量\n");
            prescriptionBuilder.append("4. 保持充足增氧\n");
        }
        
        // 添加违禁渔药提示
        prescriptionBuilder.append("\n【安全提示】：严格禁止使用以下违禁渔药：\n");
        prescriptionBuilder.append(String.join(", ", PROHIBITED_DRUGS));
        
        return prescriptionBuilder.toString();
    }

    /**
     * 病害预测预警
     */
    @Override
    public List<DiseaseWarning> predictDisease(String areaId) {
        // 调用LSTM算法模型进行病害预测
        System.out.println("开始预测区域 " + areaId + " 的病害风险");
        
        // 1. 获取历史环境数据（水温、养殖密度、历史病害数据）
        List<Map<String, Object>> historicalData = getHistoricalDataForPrediction(areaId);
        
        // 2. 使用LSTM算法进行预测（模拟实现）
        List<Map<String, Object>> lstmPredictionResults = executeLSTMAlgorithm(historicalData);
        
        List<DiseaseWarning> warnings = new ArrayList<>();
        
        // 3. 处理LSTM预测结果，生成病害预警
        for (Map<String, Object> prediction : lstmPredictionResults) {
            String diseaseType = prediction.get("diseaseType").toString();
            Double riskProbability = (Double) prediction.get("riskProbability");
            String riskReason = prediction.get("riskReason").toString();
            
            // 4. 根据预测概率确定预警等级
            Integer warningLevel = determineWarningLevel(riskProbability);
            
            // 5. 生成智能处方
            String smartPrescription = generateSmartPrescription(diseaseType, areaId);
            
            // 6. 创建病害预警记录
            DiseaseWarning warning = new DiseaseWarning();
            warning.setAreaId(areaId);
            warning.setDiseaseType(diseaseType);
            warning.setWarningLevel(warningLevel);
            warning.setWarningProbability(riskProbability);
            warning.setWarningTime(LocalDateTime.now());
            warning.setWarningReason(riskReason);
            warning.setSmartPrescription(smartPrescription);
            warning.setHandleStatus(0); // 未处理
            
            warnings.add(warning);
        }
        
        // 7. 保存预警记录
        if (!warnings.isEmpty()) {
            this.saveBatch(warnings);
        }
        
        return warnings;
    }
    
    /**
     * 获取预测所需的历史数据
     */
    private List<Map<String, Object>> getHistoricalDataForPrediction(String areaId) {
        // 模拟获取历史数据：水温、养殖密度、历史病害数据
        List<Map<String, Object>> historicalData = new ArrayList<>();
        
        // 获取最近7天的历史数据
        for (int i = 7; i >= 0; i--) {
            Map<String, Object> dayData = new HashMap<>();
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            dayData.put("date", date);
            dayData.put("waterTemperature", 22.0 + Math.random() * 4.0); // 水温：22-26°C
            dayData.put("breedingDensity", 15.0 + Math.random() * 5.0); // 养殖密度：15-20尾/立方米
            dayData.put("pathogenCount", 500.0 + Math.random() * 1000.0); // 病原菌数量：500-1500 CFU/mL
            dayData.put("oxygenLevel", 5.0 + Math.random() * 2.0); // 溶解氧：5-7 mg/L
            dayData.put("ammoniaNitrogen", 0.1 + Math.random() * 0.3); // 氨氮：0.1-0.4 mg/L
            
            historicalData.add(dayData);
        }
        
        return historicalData;
    }
    
    /**
     * 执行LSTM算法进行病害预测
     */
    private List<Map<String, Object>> executeLSTMAlgorithm(List<Map<String, Object>> historicalData) {
        // 这里模拟LSTM深度学习算法的实现
        // 实际项目中，应该调用真实的机器学习模型进行预测
        List<Map<String, Object>> predictions = new ArrayList<>();
        
        // 模拟预测结果：提前7天预测大黄鱼白点病和弧菌病的风险
        Map<String, Object> prediction1 = new HashMap<>();
        prediction1.put("diseaseType", "大黄鱼白点病");
        prediction1.put("riskProbability", 85.2);
        prediction1.put("riskReason", "水温突变，寄生虫感染风险增加");
        
        Map<String, Object> prediction2 = new HashMap<>();
        prediction2.put("diseaseType", "大黄鱼弧菌病");
        prediction2.put("riskProbability", 72.8);
        prediction2.put("riskReason", "水质恶化，弧菌大量繁殖");
        
        predictions.add(prediction1);
        predictions.add(prediction2);
        
        return predictions;
    }
    
    /**
     * 根据预测概率确定预警等级
     */
    private Integer determineWarningLevel(Double riskProbability) {
        if (riskProbability < 30.0) {
            return 1; // 低风险
        } else if (riskProbability < 70.0) {
            return 2; // 中风险
        } else {
            return 3; // 高风险
        }
    }

    /**
     * 查询病害预警历史
     */
    @Override
    public List<DiseaseWarning> queryHistoryWarnings(String areaId, LocalDateTime startTime, LocalDateTime endTime) {
        return diseaseWarningMapper.selectByTimeRange(areaId, startTime, endTime);
    }

    /**
     * 获取养殖水体病害因子数据
     */
    @Override
    public Map<String, Object> getDiseaseFactors(String areaId) {
        // 模拟获取养殖水体病害因子数据
        Map<String, Object> factors = new HashMap<>();
        factors.put("ammoniaNitrogen", 0.35); // 氨氮 (mg/L)
        factors.put("nitrite", 0.12); // 亚硝酸盐 (mg/L)
        factors.put("hydrogenSulfide", 0.05); // 硫化氢 (mg/L)
        factors.put("phValue", 8.2); // pH值
        factors.put("waterTemperature", 24.5); // 水温 (°C)
        factors.put("pathogenCount", 1200); // 病原菌数量 (CFU/mL)
        factors.put("algaeDensity", 35000); // 藻类密度 (cells/mL)
        factors.put("oxygenLevel", 6.8); // 溶解氧 (mg/L)
        factors.put("measurementTime", LocalDateTime.now());
        return factors;
    }

    /**
     * 病害分型识别
     */
    @Override
    public Map<String, Object> identifyDiseaseType(Map<String, Object> featureData) {
        // 模拟病害分型识别
        Map<String, Object> result = new HashMap<>();
        
        // 从特征数据中提取关键信息
        String fishSpecies = (String) featureData.getOrDefault("fishSpecies", "大黄鱼");
        Map<String, Object> symptoms = (Map<String, Object>) featureData.getOrDefault("symptoms", new HashMap<>());
        Map<String, Object> waterQuality = (Map<String, Object>) featureData.getOrDefault("waterQuality", new HashMap<>());
        
        // 简单模拟识别逻辑
        String diseaseType = "未知病害";
        double confidence = 0.85;
        
        if ("大黄鱼".equals(fishSpecies)) {
            if (Boolean.TRUE.equals(symptoms.getOrDefault("whiteSpots", false))) {
                diseaseType = "大黄鱼白点病";
            } else if (Boolean.TRUE.equals(symptoms.getOrDefault("gillRot", false))) {
                diseaseType = "大黄鱼烂鳃病";
            } else if (Boolean.TRUE.equals(symptoms.getOrDefault("bodyRot", false))) {
                diseaseType = "大黄鱼腐皮病";
            }
        } else if ("对虾".equals(fishSpecies)) {
            if (Boolean.TRUE.equals(symptoms.getOrDefault("whiteSpot", false))) {
                diseaseType = "对虾白斑病";
            } else if (Boolean.TRUE.equals(symptoms.getOrDefault("redLeg", false))) {
                diseaseType = "对虾红腿病";
            }
        }
        
        result.put("diseaseType", diseaseType);
        result.put("confidence", confidence);
        result.put("suggestions", "建议立即隔离患病鱼群，并进行详细检测");
        result.put("identifyTime", LocalDateTime.now());
        
        return result;
    }

    /**
     * 获取历史病例
     */
    @Override
    public List<Map<String, Object>> getHistoricalCases(String diseaseType) {
        // 模拟历史病例数据
        List<Map<String, Object>> cases = new ArrayList<>();
        
        // 为每种病害类型生成模拟数据
        if ("大黄鱼白点病".equals(diseaseType)) {
            Map<String, Object> case1 = new HashMap<>();
            case1.put("id", "case_001");
            case1.put("occurTime", LocalDateTime.now().minusMonths(2));
            case1.put("areaId", "area_001");
            case1.put("severity", "中度");
            case1.put("mortalityRate", 15.2);
            case1.put("treatment", "升温至28°C + 硫酸铜0.5ppm");
            case1.put("outcome", "治愈，死亡率控制在20%以内");
            cases.add(case1);
            
            Map<String, Object> case2 = new HashMap<>();
            case2.put("id", "case_002");
            case2.put("occurTime", LocalDateTime.now().minusMonths(5));
            case2.put("areaId", "area_003");
            case2.put("severity", "轻度");
            case2.put("mortalityRate", 5.8);
            case2.put("treatment", "升温至26°C + 加强换水");
            case2.put("outcome", "治愈，死亡率控制在10%以内");
            cases.add(case2);
        } else if ("大黄鱼烂鳃病".equals(diseaseType)) {
            Map<String, Object> case1 = new HashMap<>();
            case1.put("id", "case_003");
            case1.put("occurTime", LocalDateTime.now().minusMonths(1));
            case1.put("areaId", "area_002");
            case1.put("severity", "重度");
            case1.put("mortalityRate", 35.6);
            case1.put("treatment", "聚维酮碘0.5ppm + 氟苯尼考拌料");
            case1.put("outcome", "部分治愈，死亡率控制在40%以内");
            cases.add(case1);
        }
        
        return cases;
    }

    /**
     * 获取防治建议
     */
    @Override
    public Map<String, Object> getPreventionSuggestions(String diseaseType) {
        // 模拟防治建议
        Map<String, Object> suggestions = new HashMap<>();
        
        if ("大黄鱼白点病".equals(diseaseType)) {
            suggestions.put("diseaseType", "大黄鱼白点病");
            suggestions.put("pathogen", "刺激隐核虫");
            suggestions.put("symptoms", "鱼体表面出现白色小点，严重时全身覆盖，鱼体摩擦网箱");
            suggestions.put("treatmentMeasures", Arrays.asList(
                "1. 升高水温至28-30°C，持续3-5天",
                "2. 使用硫酸铜0.5-0.7ppm全池泼洒，连续2天",
                "3. 每天换水10-15%，保持水质清新",
                "4. 投喂添加了免疫增强剂的饲料"
            ));
            suggestions.put("preventionMeasures", Arrays.asList(
                "1. 定期检测水质，保持水温稳定",
                "2. 避免高密度养殖，合理控制放养密度",
                "3. 定期消毒养殖工具和网箱",
                "4. 投喂优质饲料，增强鱼体免疫力"
            ));
            suggestions.put("prognosis", "早期发现并及时治疗，治愈率可达80%以上");
        } else if ("大黄鱼烂鳃病".equals(diseaseType)) {
            suggestions.put("diseaseType", "大黄鱼烂鳃病");
            suggestions.put("pathogen", "柱状黄杆菌");
            suggestions.put("symptoms", "鱼鳃丝腐烂，鳃盖内表皮充血，严重时出现'开天窗'");
            suggestions.put("treatmentMeasures", Arrays.asList(
                "1. 使用二氧化氯0.3ppm全池泼洒",
                "2. 氟苯尼考拌料投喂，每公斤饲料添加2-3克，连续5-7天",
                "3. 增加增氧设备，保持溶解氧在6mg/L以上"
            ));
            suggestions.put("preventionMeasures", Arrays.asList(
                "1. 保持水质清洁，定期换水",
                "2. 避免投喂过期或变质饲料",
                "3. 定期使用生石灰或漂白粉消毒",
                "4. 及时清理网箱中的残饵和粪便"
            ));
            suggestions.put("prognosis", "早期治疗效果较好，晚期死亡率较高");
        } else {
            suggestions.put("diseaseType", diseaseType);
            suggestions.put("message", "暂无针对该病害的详细防治建议，请咨询专业技术人员");
        }
        
        return suggestions;
    }

    /**
     * 上传病害样本
     */
    @Override
    public Map<String, Object> uploadDiseaseSample(Map<String, Object> sampleData) {
        // 模拟上传病害样本
        Map<String, Object> result = new HashMap<>();
        
        // 简单处理上传数据
        String sampleId = "sample_" + System.currentTimeMillis();
        String areaId = (String) sampleData.getOrDefault("areaId", "");
        String fishSpecies = (String) sampleData.getOrDefault("fishSpecies", "");
        String sampleType = (String) sampleData.getOrDefault("sampleType", "组织样本");
        LocalDateTime uploadTime = LocalDateTime.now();
        
        result.put("sampleId", sampleId);
        result.put("areaId", areaId);
        result.put("fishSpecies", fishSpecies);
        result.put("sampleType", sampleType);
        result.put("uploadTime", uploadTime);
        result.put("status", "上传成功");
        result.put("message", "病害样本已上传，系统将尽快进行分析");
        
        return result;
    }

    /**
     * 获取病害统计信息
     */
    @Override
    public Map<String, Object> getDiseaseStatistics(String areaId, LocalDateTime startTime, LocalDateTime endTime) {
        // 模拟病害统计信息
        Map<String, Object> statistics = new HashMap<>();
        
        List<Map<String, Object>> diseaseTrend = new ArrayList<>();
        for (int i = 30; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toLocalDate());
            dayData.put("totalWarnings", (int) (Math.random() * 5));
            dayData.put("highRiskWarnings", (int) (Math.random() * 2));
            diseaseTrend.add(dayData);
        }
        
        Map<String, Object> diseaseDistribution = new HashMap<>();
        diseaseDistribution.put("大黄鱼白点病", 35);
        diseaseDistribution.put("大黄鱼烂鳃病", 25);
        diseaseDistribution.put("大黄鱼腐皮病", 20);
        diseaseDistribution.put("大黄鱼弧菌病", 15);
        diseaseDistribution.put("其他病害", 5);
        
        Map<String, Object> treatmentEffect = new HashMap<>();
        treatmentEffect.put("successRate", 82.5);
        treatmentEffect.put("averageRecoveryTime", 7.2);
        treatmentEffect.put("mortalityRate", 15.8);
        
        statistics.put("totalWarnings", 125);
        statistics.put("highRiskWarnings", 38);
        statistics.put("mediumRiskWarnings", 52);
        statistics.put("lowRiskWarnings", 35);
        statistics.put("diseaseTrend", diseaseTrend);
        statistics.put("diseaseDistribution", diseaseDistribution);
        statistics.put("treatmentEffect", treatmentEffect);
        statistics.put("startTime", startTime);
        statistics.put("endTime", endTime);
        
        return statistics;
    }

    /**
     * 更新病害预警处理状态
     */
    @Override
    public boolean updateWarningHandleStatus(Long id, Integer handleStatus, String handleResult, String handler) {
        // 更新病害预警处理状态
        DiseaseWarning warning = this.getById(id);
        if (warning == null) {
            return false;
        }
        
        warning.setHandleStatus(handleStatus);
        warning.setHandleResult(handleResult);
        warning.setHandler(handler);
        warning.setHandleTime(LocalDateTime.now());
        
        return this.updateById(warning);
    }
}
