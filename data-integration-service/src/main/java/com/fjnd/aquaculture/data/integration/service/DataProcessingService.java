package com.fjnd.aquaculture.data.integration.service;

import com.fjnd.aquaculture.data.integration.entity.SensorData;
import java.util.List;
import java.util.Map;

/**
 * 数据处理服务接口
 */
public interface DataProcessingService {
    
    /**
     * 清洗数据
     * @param sensorData 传感器数据
     * @return 清洗后的传感器数据
     */
    SensorData cleanData(SensorData sensorData);
    
    /**
     * 转换数据格式
     * @param sensorData 传感器数据
     * @return 转换后的传感器数据
     */
    SensorData convertData(SensorData sensorData);
    
    /**
     * 存储数据到InfluxDB
     * @param sensorData 传感器数据
     */
    void storeData(SensorData sensorData);
    
    /**
     * 处理MQTT消息
     * @param topic MQTT主题
     * @param payload MQTT消息内容
     */
    void processMqttMessage(String topic, String payload);
    
    /**
     * 批量处理传感器数据
     * @param sensorDataList 传感器数据列表
     */
    void batchProcessData(List<SensorData> sensorDataList);
    
    /**
     * 分发数据到其他服务
     * @param sensorData 传感器数据
     */
    void distributeData(SensorData sensorData);
    
    /**
     * 同步数据到关系型数据库
     * @param sensorData 传感器数据
     */
    void syncToRelationalDb(SensorData sensorData);
    
    /**
     * 从第三方系统导入数据
     * @param systemType 第三方系统类型
     * @param params 导入参数
     * @return 导入结果
     */
    Map<String, Object> importFromThirdParty(String systemType, Map<String, Object> params);
    
    /**
     * 导出数据到第三方系统
     * @param systemType 第三方系统类型
     * @param sensorDataList 传感器数据列表
     * @param params 导出参数
     * @return 导出结果
     */
    Map<String, Object> exportToThirdParty(String systemType, List<SensorData> sensorDataList, Map<String, Object> params);
}
