package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fjnd.aquaculture.marine.supervision.service.SpeciesConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 品种专属配置服务实现类
 */
@Service
public class SpeciesConfigServiceImpl implements SpeciesConfigService {

    private static final Logger log = LoggerFactory.getLogger(SpeciesConfigServiceImpl.class);

    // 配置文件路径
    @Value("classpath:species_environment_thresholds.json")
    private Resource environmentThresholdsResource;

    @Value("classpath:species_disease_database.json")
    private Resource diseaseDatabaseResource;

    @Value("classpath:species_feeding_strategy.json")
    private Resource feedingStrategyResource;

    // 配置数据缓存
    private JSONObject environmentThresholds;
    private JSONObject diseaseDatabase;
    private JSONObject feedingStrategy;

    // 品种信息缓存
    private Map<String, String> speciesNameMap;

    /**
     * 初始化加载所有配置文件
     */
    @PostConstruct
    public void init() {
        try {
            // 加载环境阈值配置
            environmentThresholds = loadJsonConfig(environmentThresholdsResource);
            log.info("环境阈值配置加载成功");

            // 加载病害库配置
            diseaseDatabase = loadJsonConfig(diseaseDatabaseResource);
            log.info("病害库配置加载成功");

            // 加载投喂策略配置
            feedingStrategy = loadJsonConfig(feedingStrategyResource);
            log.info("投喂策略配置加载成功");

            // 初始化品种名称映射
            initSpeciesNameMap();

            log.info("品种专属配置服务初始化完成");
        } catch (Exception e) {
            log.error("品种专属配置服务初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 加载JSON配置文件
     */
    private JSONObject loadJsonConfig(Resource resource) throws IOException {
        try (InputStream inputStream = resource.getInputStream()) {
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);
            String content = new String(bytes, StandardCharsets.UTF_8);
            return JSON.parseObject(content);
        }
    }

    /**
     * 初始化品种名称映射
     */
    private void initSpeciesNameMap() {
        speciesNameMap = new HashMap<>();

        // 从环境阈值配置中获取品种信息
        List<JSONObject> environmentSpeciesList = environmentThresholds.getJSONArray("species").toJavaList(JSONObject.class);
        for (JSONObject species : environmentSpeciesList) {
            String speciesId = species.getString("species_id");
            String speciesName = species.getString("species_name");
            speciesNameMap.put(speciesId, speciesName);
        }
    }

    @Override
    public Map<String, Object> getEnvironmentThresholds(String speciesId) {
        if (environmentThresholds == null) {
            return null;
        }

        List<JSONObject> speciesList = environmentThresholds.getJSONArray("species").toJavaList(JSONObject.class);
        for (JSONObject species : speciesList) {
            if (speciesId.equals(species.getString("species_id"))) {
                return species.getJSONObject("environment_thresholds").getInnerMap();
            }
        }
        return null;
    }

    @Override
    public Map<String, Double> getTemperatureThreshold(String speciesId) {
        Map<String, Object> thresholds = getEnvironmentThresholds(speciesId);
        if (thresholds != null && thresholds.containsKey("temperature")) {
            Object tempObj = thresholds.get("temperature");
            if (tempObj instanceof Map) {
                Map<?, ?> tempThreshold = (Map<?, ?>) tempObj;
                Map<String, Double> result = new HashMap<>();
                for (Map.Entry<?, ?> entry : tempThreshold.entrySet()) {
                    if (entry.getKey() instanceof String && entry.getValue() != null) {
                        String key = (String) entry.getKey();
                        try {
                            if (entry.getValue() instanceof Number) {
                                result.put(key, ((Number) entry.getValue()).doubleValue());
                            } else if (entry.getValue() instanceof String) {
                                result.put(key, Double.parseDouble((String) entry.getValue()));
                            }
                        } catch (Exception e) {
                            log.warn("解析温度阈值失败: {}", e.getMessage());
                        }
                    }
                }
                return result;
            }
        }
        return null;
    }

    @Override
    public Map<String, Object> getDiseaseInfo(String speciesId, String diseaseId) {
        if (diseaseDatabase == null) {
            return null;
        }

        List<JSONObject> speciesDiseaseList = diseaseDatabase.getJSONArray("species_diseases").toJavaList(JSONObject.class);
        for (JSONObject speciesDiseases : speciesDiseaseList) {
            if (speciesId.equals(speciesDiseases.getString("species_id"))) {
                List<JSONObject> diseases = speciesDiseases.getJSONArray("diseases").toJavaList(JSONObject.class);
                for (JSONObject disease : diseases) {
                    if (diseaseId.equals(disease.getString("disease_id"))) {
                        return disease.getInnerMap();
                    }
                }
            }
        }
        return null;
    }

    @Override
    public List<Map<String, Object>> getSpeciesDiseases(String speciesId) {
        if (diseaseDatabase == null) {
            return null;
        }

        List<JSONObject> speciesDiseaseList = diseaseDatabase.getJSONArray("species_diseases").toJavaList(JSONObject.class);
        for (JSONObject speciesDiseases : speciesDiseaseList) {
            if (speciesId.equals(speciesDiseases.getString("species_id"))) {
                List<JSONObject> diseases = speciesDiseases.getJSONArray("diseases").toJavaList(JSONObject.class);
                return diseases.stream()
                        .map(JSONObject::getInnerMap)
                        .toList();
            }
        }
        return null;
    }

    @Override
    public Map<String, Object> getFeedingStrategy(String speciesId, String growthStage) {
        if (feedingStrategy == null) {
            return null;
        }

        List<JSONObject> speciesFeedingList = feedingStrategy.getJSONArray("species_feeding").toJavaList(JSONObject.class);
        for (JSONObject speciesFeeding : speciesFeedingList) {
            if (speciesId.equals(speciesFeeding.getString("species_id"))) {
                JSONObject strategies = speciesFeeding.getJSONObject("feeding_strategies");
                if (strategies != null && strategies.containsKey(growthStage)) {
                    return strategies.getJSONObject(growthStage).getInnerMap();
                }
            }
        }
        return null;
    }

    @Override
    public Double calculateFeedingAmount(String speciesId, Double totalWeight, String growthStage) {
        Map<String, Object> strategy = getFeedingStrategy(speciesId, growthStage);
        if (strategy != null && totalWeight != null) {
            Object feedingRateObj = strategy.get("feeding_rate");
            if (feedingRateObj != null) {
                Double feedingRate = ((Number) feedingRateObj).doubleValue();
                return (totalWeight * feedingRate) / 100.0;
            }
        }
        return null;
    }

    @Override
    public String getSpeciesName(String speciesId) {
        return speciesNameMap.get(speciesId);
    }

    @Override
    public boolean checkTemperatureSuitability(String speciesId, Double temperature) {
        if (temperature == null) {
            return false;
        }

        Map<String, Double> tempThreshold = getTemperatureThreshold(speciesId);
        if (tempThreshold == null) {
            return false;
        }

        Double minTemp = tempThreshold.get("min");
        Double maxTemp = tempThreshold.get("max");

        if (minTemp == null || maxTemp == null) {
            return false;
        }

        return temperature >= minTemp && temperature <= maxTemp;
    }
}