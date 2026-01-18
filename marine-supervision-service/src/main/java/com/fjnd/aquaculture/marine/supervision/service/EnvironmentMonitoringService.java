package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 环境监测服务接口
 */
public interface EnvironmentMonitoringService extends IService<EnvironmentalFactor> {

    /**
     * 获取实时环境监测数据
     * @param areaId 养殖区域ID
     * @return 环境监测数据
     */
    EnvironmentalFactor getRealTimeEnvironmentData(Long areaId);

    /**
     * 获取历史环境监测数据
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 数据条数限制
     * @return 历史环境监测数据列表
     */
    List<EnvironmentalFactor> getHistoricalEnvironmentData(Long areaId, LocalDateTime startTime, LocalDateTime endTime, Integer limit);

    /**
     * 检查环境因素是否异常
     * @param areaId 养殖区域ID
     * @return 异常检查结果
     */
    Map<String, Object> checkEnvironmentAbnormal(Long areaId);

    /**
     * 处理环境异常
     * @param areaId 养殖区域ID
     * @param envFactor 环境因素
     * @return 处理结果
     */
    Boolean handleEnvironmentAbnormal(Long areaId, EnvironmentalFactor envFactor);

    /**
     * 缓存环境监测数据（用于弱网络环境）
     * @param envFactor 环境因素
     * @return 缓存结果
     */
    Boolean cacheEnvironmentData(EnvironmentalFactor envFactor);

    /**
     * 同步离线环境监测数据（网络恢复时）
     * @param areaId 养殖区域ID
     * @return 同步结果
     */
    Boolean syncOfflineEnvironmentData(Long areaId);

    /**
     * 获取近7天的环境监测数据（支持离线查看）
     * @param areaId 养殖区域ID
     * @return 环境监测数据列表
     */
    List<EnvironmentalFactor> getRecent7DaysEnvironmentData(Long areaId);

    /**
     * 获取环境预警阈值
     * @param factorType 环境因素类型：1-水温 2-溶氧量 3-pH值 4-盐度 5-氨氮
     * @return 环境预警阈值
     */
    Map<String, Double> getEnvironmentWarningThreshold(Integer factorType);
}
