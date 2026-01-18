package com.fjnd.aquaculture.traceability.service;

import com.fjnd.aquaculture.traceability.entity.CirculationTraceability;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 流通溯源Service接口
 */
public interface ICirculationTraceabilityService extends IService<CirculationTraceability> {

    /**
     * 获取所有流通溯源记录列表
     * @return 流通溯源记录列表
     */
    List<CirculationTraceability> getAllCirculationRecords();

    /**
     * 根据ID获取流通溯源记录详情
     * @param id 流通溯源记录ID
     * @return 流通溯源记录详情
     */
    CirculationTraceability getCirculationRecordById(Long id);

    /**
     * 根据产品溯源ID获取流通记录列表
     * @param productTraceabilityId 产品溯源ID
     * @return 流通记录列表
     */
    List<CirculationTraceability> getCirculationRecordsByProductTraceabilityId(Long productTraceabilityId);

    /**
     * 根据批次号获取流通记录列表
     * @param batchNumber 批次号
     * @return 流通记录列表
     */
    List<CirculationTraceability> getCirculationRecordsByBatchNumber(String batchNumber);

    /**
     * 根据溯源码获取流通记录列表
     * @param traceabilityCode 溯源码
     * @return 流通记录列表
     */
    List<CirculationTraceability> getCirculationRecordsByTraceabilityCode(String traceabilityCode);

    /**
     * 添加流通溯源记录
     * @param circulationTraceability 流通溯源记录信息
     * @return 操作结果
     */
    boolean addCirculationRecord(CirculationTraceability circulationTraceability);

    /**
     * 更新流通溯源记录
     * @param circulationTraceability 流通溯源记录信息
     * @return 操作结果
     */
    boolean updateCirculationRecord(CirculationTraceability circulationTraceability);

    /**
     * 删除流通溯源记录
     * @param id 流通溯源记录ID
     * @return 操作结果
     */
    boolean deleteCirculationRecord(Long id);

    /**
     * 更新流通记录状态
     * @param id 流通溯源记录ID
     * @param status 状态：0-未开始，1-进行中，2-已完成
     * @return 操作结果
     */
    boolean updateCirculationStatus(Long id, Integer status);

    /**
     * 更新冷链数据
     * @param id 流通溯源记录ID
     * @param temperature 温度（摄氏度）
     * @param humidity 湿度（百分比）
     * @param location 位置
     * @return 操作结果
     */
    boolean updateColdChainData(Long id, Double temperature, Double humidity, String location);

    /**
     * 获取流通记录统计信息
     * @return 统计信息
     */
    Map<String, Object> getCirculationStatistics();

    /**
     * 获取运输中的流通记录
     * @return 运输中记录列表
     */
    List<CirculationTraceability> getInTransportCirculationRecords();

    /**
     * 获取冷链运输的流通记录
     * @return 冷链运输记录列表
     */
    List<CirculationTraceability> getColdChainCirculationRecords();
}
