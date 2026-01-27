package com.fjnd.aquaculture.industry.service;

import com.fjnd.aquaculture.industry.entity.dto.TraceabilityCodeDTO;
import com.fjnd.aquaculture.industry.entity.dto.TraceabilityInfoDTO;
import com.fjnd.aquaculture.industry.entity.dto.TraceabilityQueryDTO;

import java.util.List;
import java.util.Map;

/**
 * 水产品溯源平台对接服务接口
 * 用于与福建省水产品溯源平台进行数据对接，实现追溯码跨省互认
 */
public interface TraceabilityPlatformService {

    /**
     * 生成追溯码
     * @param productInfo 产品信息
     * @return 追溯码DTO
     */
    TraceabilityCodeDTO generateTraceabilityCode(Map<String, Object> productInfo);

    /**
     * 验证追溯码有效性
     * @param traceabilityCode 追溯码
     * @return 验证结果
     */
    Map<String, Object> validateTraceabilityCode(String traceabilityCode);

    /**
     * 查询追溯信息
     * @param queryDTO 查询条件
     * @return 追溯信息
     */
    TraceabilityInfoDTO queryTraceabilityInfo(TraceabilityQueryDTO queryDTO);

    /**
     * 批量查询追溯信息
     * @param traceabilityCodes 追溯码列表
     * @return 追溯信息列表
     */
    List<TraceabilityInfoDTO> batchQueryTraceabilityInfo(List<String> traceabilityCodes);

    /**
     * 上传追溯数据到福建省水产品溯源平台
     * @param traceabilityInfo 追溯信息
     * @return 上传结果
     */
    Map<String, Object> uploadTraceabilityData(TraceabilityInfoDTO traceabilityInfo);

    /**
     * 批量上传追溯数据
     * @param traceabilityInfos 追溯信息列表
     * @return 批量上传结果
     */
    Map<String, Object> batchUploadTraceabilityData(List<TraceabilityInfoDTO> traceabilityInfos);

    /**
     * 同步追溯数据
     * @param params 同步参数
     * @return 同步结果
     */
    Map<String, Object> syncTraceabilityData(Map<String, Object> params);

    /**
     * 获取追溯数据统计信息
     * @param params 查询参数
     * @return 统计信息
     */
    Map<String, Object> getTraceabilityStatistics(Map<String, Object> params);

    /**
     * 导出追溯数据
     * @param params 导出参数
     * @return 导出文件路径
     */
    String exportTraceabilityData(Map<String, Object> params);

    /**
     * 导入追溯数据
     * @param filePath 导入文件路径
     * @return 导入结果
     */
    Map<String, Object> importTraceabilityData(String filePath);
}