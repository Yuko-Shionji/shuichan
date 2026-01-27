package com.fjnd.aquaculture.data.integration.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fjnd.aquaculture.data.integration.entity.SensorData;
import com.fjnd.aquaculture.data.integration.service.DataProcessingService;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import java.time.Instant;
import java.util.Map;

/**
 * 数据处理服务实现类
 */
@Service
public class DataProcessingServiceImpl implements DataProcessingService {

    private static final Logger log = LoggerFactory.getLogger(DataProcessingServiceImpl.class);

    @Autowired
    private WriteApi writeApi;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 清洗数据
     */
    @Override
    public SensorData cleanData(SensorData sensorData) {
        // 数据清洗逻辑：去除异常值、填充缺失值等
        if (sensorData.getValue() == null) {
            sensorData.setValue(0.0);
        }
        // 根据传感器类型设置合理的取值范围
        if ("dissolved_oxygen".equals(sensorData.getSensorType())) {
            // 溶解氧范围：0-20 mg/L
            if (sensorData.getValue() < 0 || sensorData.getValue() > 20) {
                sensorData.setValue(8.0); // 设置默认值
                sensorData.setStatus(1); // 标记为异常
            } else {
                sensorData.setStatus(0); // 正常
            }
        } else if ("water_temperature".equals(sensorData.getSensorType())) {
            // 水温范围：0-40 °C
            if (sensorData.getValue() < 0 || sensorData.getValue() > 40) {
                sensorData.setValue(25.0); // 设置默认值
                sensorData.setStatus(1); // 标记为异常
            } else {
                sensorData.setStatus(0); // 正常
            }
        } else if ("ph".equals(sensorData.getSensorType())) {
            // pH值范围：0-14
            if (sensorData.getValue() < 0 || sensorData.getValue() > 14) {
                sensorData.setValue(7.5); // 设置默认值
                sensorData.setStatus(1); // 标记为异常
            } else {
                sensorData.setStatus(0); // 正常
            }
        } else if ("ammonia_nitrogen".equals(sensorData.getSensorType())) {
            // 氨氮范围：0-2 mg/L
            if (sensorData.getValue() < 0 || sensorData.getValue() > 2) {
                sensorData.setValue(0.2); // 设置默认值
                sensorData.setStatus(1); // 标记为异常
            } else {
                sensorData.setStatus(0); // 正常
            }
        } else if ("salinity".equals(sensorData.getSensorType())) {
            // 盐度范围：0-50 ‰
            if (sensorData.getValue() < 0 || sensorData.getValue() > 50) {
                sensorData.setValue(35.0); // 设置默认值
                sensorData.setStatus(1); // 标记为异常
            } else {
                sensorData.setStatus(0); // 正常
            }
        }
        return sensorData;
    }

    /**
     * 转换数据格式
     */
    @Override
    public SensorData convertData(SensorData sensorData) {
        // 数据格式转换逻辑：统一单位、转换数据类型等
        if (StringUtils.isBlank(sensorData.getUnit())) {
            if ("dissolved_oxygen".equals(sensorData.getSensorType())) {
                sensorData.setUnit("mg/L");
            } else if ("water_temperature".equals(sensorData.getSensorType())) {
                sensorData.setUnit("°C");
            } else if ("ph".equals(sensorData.getSensorType())) {
                sensorData.setUnit("pH");
            } else if ("ammonia_nitrogen".equals(sensorData.getSensorType())) {
                sensorData.setUnit("mg/L");
            } else if ("salinity".equals(sensorData.getSensorType())) {
                sensorData.setUnit("‰");
            } else if ("turbidity".equals(sensorData.getSensorType())) {
                sensorData.setUnit("NTU");
            }
        }
        return sensorData;
    }

    /**
     * 存储数据到InfluxDB
     */
    @Override
    public void storeData(SensorData sensorData) {
        try {
            writeApi.writeMeasurement(WritePrecision.NS, sensorData);
            log.info("数据存储到InfluxDB成功: deviceId={}, sensorType={}, value={}", 
                     sensorData.getDeviceId(), sensorData.getSensorType(), sensorData.getValue());
        } catch (Exception e) {
            log.error("数据存储到InfluxDB失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理MQTT消息
     */
    @Override
    public void processMqttMessage(String topic, String payload) {
        try {
            log.info("收到MQTT消息: topic={}, payload={}", topic, payload);
            
            // 解析MQTT消息
            JSONObject jsonObject = JSON.parseObject(payload);
            
            // 转换为SensorData对象
            SensorData sensorData = new SensorData();
            sensorData.setTime(Instant.now());
            sensorData.setDeviceId(jsonObject.getString("deviceId"));
            sensorData.setDeviceType(jsonObject.getString("deviceType"));
            sensorData.setAreaId(jsonObject.getString("areaId"));
            sensorData.setSensorType(jsonObject.getString("sensorType"));
            sensorData.setValue(jsonObject.getDouble("value"));
            sensorData.setUnit(jsonObject.getString("unit"));
            
            // 数据清洗
            sensorData = cleanData(sensorData);
            
            // 数据格式转换
            sensorData = convertData(sensorData);
            
            // 存储数据到InfluxDB
            storeData(sensorData);
            
            // 缓存到Redis（用于实时查询）
            cacheDataToRedis(sensorData);
            
            // 分发数据到其他服务
            distributeData(sensorData);
            
            // 同步到关系型数据库（可选，根据业务需求）
            if (sensorData.getStatus() == 1) {
                syncToRelationalDb(sensorData);
            }
            
        } catch (Exception e) {
            log.error("处理MQTT消息失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 批量处理传感器数据
     */
    @Override
    public void batchProcessData(List<SensorData> sensorDataList) {
        if (sensorDataList == null || sensorDataList.isEmpty()) {
            return;
        }
        
        log.info("开始批量处理传感器数据，数据量: {}", sensorDataList.size());
        
        for (SensorData sensorData : sensorDataList) {
            try {
                // 数据清洗
                sensorData = cleanData(sensorData);
                
                // 数据格式转换
                sensorData = convertData(sensorData);
                
                // 存储数据
                storeData(sensorData);
                
                // 缓存到Redis
                cacheDataToRedis(sensorData);
                
                // 分发数据
                distributeData(sensorData);
                
            } catch (Exception e) {
                log.error("批量处理传感器数据失败: deviceId={}, sensorType={}, error={}", 
                         sensorData.getDeviceId(), sensorData.getSensorType(), e.getMessage(), e);
            }
        }
        
        log.info("批量处理传感器数据完成，数据量: {}", sensorDataList.size());
    }
    
    /**
     * 分发数据到其他服务
     */
    @Override
    public void distributeData(SensorData sensorData) {
        try {
            // 根据传感器类型和数据状态选择不同的消息主题
            String topic = "sensor-data-" + sensorData.getSensorType();
            
            // 如果是异常数据，发送到异常主题
            if (sensorData.getStatus() == 1) {
                topic = "sensor-data-alarm-" + sensorData.getSensorType();
            }
            
            // 发送到RocketMQ
            rocketMQTemplate.convertAndSend(topic, sensorData);
            log.info("数据分发到RocketMQ成功: topic={}, deviceId={}", topic, sensorData.getDeviceId());
            
        } catch (Exception e) {
            log.error("数据分发到RocketMQ失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 同步数据到关系型数据库
     */
    @Override
    public void syncToRelationalDb(SensorData sensorData) {
        // TODO: 实现同步到关系型数据库的逻辑
        // 可以使用Spring Data JPA或MyBatis等ORM框架
        log.info("同步数据到关系型数据库: deviceId={}, sensorType={}", 
                 sensorData.getDeviceId(), sensorData.getSensorType());
    }
    
    /**
     * 从第三方系统导入数据
     */
    @Override
    public Map<String, Object> importFromThirdParty(String systemType, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("从第三方系统导入数据: systemType={}, params={}", systemType, params);
            
            // TODO: 根据不同的第三方系统类型实现导入逻辑
            // 1. 调用第三方系统API获取数据
            // 2. 转换数据格式
            // 3. 存储到数据库
            // 4. 分发到其他服务
            
            result.put("success", true);
            result.put("message", "数据导入成功");
            result.put("importCount", 0); // 实际导入数量
            
        } catch (Exception e) {
            log.error("从第三方系统导入数据失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "数据导入失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 导出数据到第三方系统
     */
    @Override
    public Map<String, Object> exportToThirdParty(String systemType, List<SensorData> sensorDataList, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("导出数据到第三方系统: systemType={}, dataCount={}", systemType, sensorDataList.size());
            
            // TODO: 根据不同的第三方系统类型实现导出逻辑
            // 1. 转换数据格式为第三方系统需要的格式
            // 2. 调用第三方系统API发送数据
            // 3. 记录导出日志
            
            result.put("success", true);
            result.put("message", "数据导出成功");
            result.put("exportCount", sensorDataList.size());
            
        } catch (Exception e) {
            log.error("导出数据到第三方系统失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "数据导出失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 缓存数据到Redis
     */
    private void cacheDataToRedis(SensorData sensorData) {
        try {
            // 缓存到Redis，用于实时查询
            String cacheKey = String.format("sensor_data:%s:%s", sensorData.getDeviceId(), sensorData.getSensorType());
            redisTemplate.opsForValue().set(cacheKey, sensorData, 1, TimeUnit.HOURS);
            
            // 缓存设备最新数据
            String deviceKey = String.format("device_latest:%s", sensorData.getDeviceId());
            redisTemplate.opsForHash().put(deviceKey, sensorData.getSensorType(), sensorData);
            redisTemplate.expire(deviceKey, 24, TimeUnit.HOURS);
            
            // 缓存区域最新数据
            String areaKey = String.format("area_latest:%s", sensorData.getAreaId());
            redisTemplate.opsForHash().put(areaKey, sensorData.getSensorType(), sensorData);
            redisTemplate.expire(areaKey, 24, TimeUnit.HOURS);
            
        } catch (Exception e) {
            log.error("缓存数据到Redis失败: {}", e.getMessage(), e);
        }
    }
}
