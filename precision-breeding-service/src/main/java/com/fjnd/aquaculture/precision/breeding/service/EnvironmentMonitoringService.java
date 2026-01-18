package com.fjnd.aquaculture.precision.breeding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.precision.breeding.entity.WaterQualityData;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 环境监测服务接口
 */
public interface EnvironmentMonitoringService extends IService<WaterQualityData> {

    /**
     * 水质实时监测
     */
    WaterQualityData realTimeMonitoring(String areaId);

    /**
     * 自动调控水质
     */
    Boolean autoAdjustWaterQuality(String areaId);

    /**
     * 查询水质历史数据
     */
    List<WaterQualityData> queryHistoryData(String areaId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 水质异常预警
     */
    List<WaterQualityData> waterQualityAnomalyWarn();

    /**
     * 获取溶解氧分层数据
     * @param areaId 养殖区域ID
     * @return 溶解氧分层数据
     */
    List<WaterQualityData> getDissolvedOxygenStratification(String areaId);

    /**
     * 预测pH值趋势
     * @param areaId 养殖区域ID
     * @param days 预测天数
     * @return pH值趋势预测数据
     */
    List<Map<String, Object>> predictPhTrend(String areaId, int days);

    /**
     * 预测盐度趋势
     * @param areaId 养殖区域ID
     * @param days 预测天数
     * @return 盐度趋势预测数据
     */
    List<Map<String, Object>> predictSalinityTrend(String areaId, int days);

    /**
     * 获取浮游生物含量监测数据
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 浮游生物含量监测数据
     */
    List<WaterQualityData> getPlanktonContentData(String areaId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取气象数据
     * @param areaId 养殖区域ID
     * @return 气象数据
     */
    Map<String, Object> getMeteorologicalData(String areaId);

    /**
     * 批量保存水质监测数据
     * @param dataList 水质监测数据列表
     * @return 保存结果
     */
    boolean batchSaveWaterQualityData(List<WaterQualityData> dataList);

    /**
     * 获取水质参数统计信息
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    Map<String, Object> getWaterQualityStatistics(String areaId, LocalDateTime startTime, LocalDateTime endTime);
}
