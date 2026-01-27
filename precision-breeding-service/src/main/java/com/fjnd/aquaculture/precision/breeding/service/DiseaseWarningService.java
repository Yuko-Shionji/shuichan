package com.fjnd.aquaculture.precision.breeding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.precision.breeding.entity.DiseaseWarning;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 病害预警服务接口
 */
public interface DiseaseWarningService extends IService<DiseaseWarning> {

    /**
     * 病害图像诊断
     */
    DiseaseWarning imageDiagnosis(String imageUrl, String areaId);

    /**
     * 智能处方生成
     */
    String generateSmartPrescription(String diseaseType, String areaId);

    /**
     * 病害预测预警
     */
    List<DiseaseWarning> predictDisease(String areaId);

    /**
     * 查询病害预警历史
     */
    List<DiseaseWarning> queryHistoryWarnings(String areaId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取养殖水体病害因子数据
     * @param areaId 养殖区域ID
     * @return 病害因子数据
     */
    Map<String, Object> getDiseaseFactors(String areaId);

    /**
     * 病害分型识别
     * @param featureData 病害特征数据
     * @return 识别结果
     */
    Map<String, Object> identifyDiseaseType(Map<String, Object> featureData);

    /**
     * 获取历史病例
     * @param diseaseType 病害类型
     * @return 历史病例列表
     */
    List<Map<String, Object>> getHistoricalCases(String diseaseType);

    /**
     * 获取防治建议
     * @param diseaseType 病害类型
     * @return 防治建议
     */
    Map<String, Object> getPreventionSuggestions(String diseaseType);

    /**
     * 上传病害样本
     * @param sampleData 样本数据
     * @return 上传结果
     */
    Map<String, Object> uploadDiseaseSample(Map<String, Object> sampleData);

    /**
     * 获取病害统计信息
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    Map<String, Object> getDiseaseStatistics(String areaId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 更新病害预警处理状态
     * @param id 预警ID
     * @param handleStatus 处理状态
     * @param handleResult 处理结果
     * @param handler 处理人
     * @return 更新结果
     */
    boolean updateWarningHandleStatus(Long id, Integer handleStatus, String handleResult, String handler);
}
