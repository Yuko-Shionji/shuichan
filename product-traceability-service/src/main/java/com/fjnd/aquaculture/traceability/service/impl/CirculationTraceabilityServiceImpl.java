package com.fjnd.aquaculture.traceability.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.traceability.entity.CirculationTraceability;
import com.fjnd.aquaculture.traceability.mapper.CirculationTraceabilityMapper;
import com.fjnd.aquaculture.traceability.service.ICirculationTraceabilityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 流通溯源Service实现类
 */
@Service
public class CirculationTraceabilityServiceImpl extends ServiceImpl<CirculationTraceabilityMapper, CirculationTraceability> implements ICirculationTraceabilityService {

    @Override
    public List<CirculationTraceability> getAllCirculationRecords() {
        return baseMapper.selectList(null);
    }

    @Override
    public CirculationTraceability getCirculationRecordById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<CirculationTraceability> getCirculationRecordsByProductTraceabilityId(Long productTraceabilityId) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("product_traceability_id", productTraceabilityId);
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public List<CirculationTraceability> getCirculationRecordsByBatchNumber(String batchNumber) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("batch_number", batchNumber);
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public List<CirculationTraceability> getCirculationRecordsByTraceabilityCode(String traceabilityCode) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("traceability_code", traceabilityCode);
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public boolean addCirculationRecord(CirculationTraceability circulationTraceability) {
        // 设置创建时间和更新时间
        circulationTraceability.setCreateTime(LocalDateTime.now());
        circulationTraceability.setUpdateTime(LocalDateTime.now());
        
        // 设置默认状态
        if (circulationTraceability.getStatus() == null) {
            circulationTraceability.setStatus(0); // 默认未开始
        }
        
        return baseMapper.insert(circulationTraceability) > 0;
    }

    @Override
    public boolean updateCirculationRecord(CirculationTraceability circulationTraceability) {
        // 更新时间
        circulationTraceability.setUpdateTime(LocalDateTime.now());
        return baseMapper.updateById(circulationTraceability) > 0;
    }

    @Override
    public boolean deleteCirculationRecord(Long id) {
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updateCirculationStatus(Long id, Integer status) {
        CirculationTraceability record = baseMapper.selectById(id);
        if (record != null) {
            record.setStatus(status);
            record.setUpdateTime(LocalDateTime.now());
            
            // 根据状态更新相关时间字段
            if (status == 1) { // 进行中
                if (record.getCirculationType() == 1) {
                    record.setOutboundTime(LocalDateTime.now());
                } else if (record.getCirculationType() == 2) {
                    record.setTransportationStartTime(LocalDateTime.now());
                } else if (record.getCirculationType() == 3) {
                    record.setInboundTime(LocalDateTime.now());
                }
            } else if (status == 2) { // 已完成
                if (record.getCirculationType() == 2) {
                    record.setTransportationEndTime(LocalDateTime.now());
                }
            }
            
            return baseMapper.updateById(record) > 0;
        }
        return false;
    }

    @Override
    public boolean updateColdChainData(Long id, Double temperature, Double humidity, String location) {
        CirculationTraceability record = baseMapper.selectById(id);
        if (record != null) {
            record.setColdChainTemperature(temperature);
            record.setColdChainHumidity(humidity);
            record.setRealTimeLocation(location);
            record.setUpdateTime(LocalDateTime.now());
            return baseMapper.updateById(record) > 0;
        }
        return false;
    }

    @Override
    public Map<String, Object> getCirculationStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取所有流通记录
        List<CirculationTraceability> allRecords = getAllCirculationRecords();
        int totalCount = allRecords.size();
        
        // 按流通类型统计
        Map<Integer, Integer> typeCountMap = new HashMap<>();
        // 按运输方式统计
        Map<Integer, Integer> transportationModeCountMap = new HashMap<>();
        // 按状态统计
        Map<Integer, Integer> statusCountMap = new HashMap<>();
        
        for (CirculationTraceability record : allRecords) {
            // 流通类型统计
            Integer type = record.getCirculationType();
            typeCountMap.put(type, typeCountMap.getOrDefault(type, 0) + 1);
            
            // 运输方式统计
            Integer mode = record.getTransportationMode();
            if (mode != null) {
                transportationModeCountMap.put(mode, transportationModeCountMap.getOrDefault(mode, 0) + 1);
            }
            
            // 状态统计
            Integer status = record.getStatus();
            statusCountMap.put(status, statusCountMap.getOrDefault(status, 0) + 1);
        }
        
        // 计算正在运输中的记录数
        int inTransportCount = statusCountMap.getOrDefault(1, 0);
        
        // 计算冷链运输记录数
        int coldChainCount = transportationModeCountMap.getOrDefault(1, 0);
        
        // 构建统计结果
        statistics.put("totalCount", totalCount);
        statistics.put("typeCountMap", typeCountMap);
        statistics.put("transportationModeCountMap", transportationModeCountMap);
        statistics.put("statusCountMap", statusCountMap);
        statistics.put("inTransportCount", inTransportCount);
        statistics.put("coldChainCount", coldChainCount);
        
        return statistics;
    }

    @Override
    public List<CirculationTraceability> getInTransportCirculationRecords() {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("status", 1); // 状态为进行中
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public List<CirculationTraceability> getColdChainCirculationRecords() {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("transportation_mode", 1); // 运输方式为冷链运输
        return baseMapper.selectByMap(queryParams);
    }
}
