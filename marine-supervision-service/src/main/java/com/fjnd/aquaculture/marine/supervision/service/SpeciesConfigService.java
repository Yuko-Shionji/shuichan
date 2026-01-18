package com.fjnd.aquaculture.marine.supervision.service;

import java.util.List;
import java.util.Map;

/**
 * 品种专属配置服务接口
 */
public interface SpeciesConfigService {

    /**
     * 获取指定品种的环境阈值配置
     * @param speciesId 品种ID
     * @return 环境阈值配置
     */
    Map<String, Object> getEnvironmentThresholds(String speciesId);

    /**
     * 获取指定品种的水温阈值
     * @param speciesId 品种ID
     * @return 水温阈值
     */
    Map<String, Double> getTemperatureThreshold(String speciesId);

    /**
     * 获取指定品种的特定病害信息
     * @param speciesId 品种ID
     * @param diseaseId 病害ID
     * @return 病害信息
     */
    Map<String, Object> getDiseaseInfo(String speciesId, String diseaseId);

    /**
     * 获取指定品种的所有病害信息
     * @param speciesId 品种ID
     * @return 病害信息列表
     */
    List<Map<String, Object>> getSpeciesDiseases(String speciesId);

    /**
     * 获取指定品种指定生长阶段的投喂策略
     * @param speciesId 品种ID
     * @param growthStage 生长阶段
     * @return 投喂策略
     */
    Map<String, Object> getFeedingStrategy(String speciesId, String growthStage);

    /**
     * 计算指定品种的投喂量
     * @param speciesId 品种ID
     * @param totalWeight 总重量
     * @param growthStage 生长阶段
     * @return 投喂量（kg）
     */
    Double calculateFeedingAmount(String speciesId, Double totalWeight, String growthStage);

    /**
     * 获取品种名称
     * @param speciesId 品种ID
     * @return 品种名称
     */
    String getSpeciesName(String speciesId);

    /**
     * 检查水温是否适合指定品种
     * @param speciesId 品种ID
     * @param temperature 水温
     * @return 是否适合
     */
    boolean checkTemperatureSuitability(String speciesId, Double temperature);
}