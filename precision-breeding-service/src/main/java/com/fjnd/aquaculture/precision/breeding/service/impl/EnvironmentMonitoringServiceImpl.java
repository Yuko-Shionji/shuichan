package com.fjnd.aquaculture.precision.breeding.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.precision.breeding.entity.WaterQualityData;
import com.fjnd.aquaculture.precision.breeding.mapper.WaterQualityDataMapper;
import com.fjnd.aquaculture.precision.breeding.service.EnvironmentMonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 环境监测服务实现类
 */
@Service
public class EnvironmentMonitoringServiceImpl extends ServiceImpl<WaterQualityDataMapper, WaterQualityData> implements EnvironmentMonitoringService {

    @Autowired
    private WaterQualityDataMapper waterQualityDataMapper;

    /**
     * 水质实时监测
     */
    @Override
    public WaterQualityData realTimeMonitoring(String areaId) {
        return waterQualityDataMapper.selectLatestByAreaId(areaId);
    }

    /**
     * 自动调控水质
     */
    @Override
    public Boolean autoAdjustWaterQuality(String areaId) {
        // 获取最新水质数据
        WaterQualityData latestData = waterQualityDataMapper.selectLatestByAreaId(areaId);
        if (latestData == null) {
            return false;
        }

        // 水质调控逻辑
        boolean adjusted = false;
        
        // 溶解氧调控（理想范围：5-8 mg/L）
        if (latestData.getDissolvedOxygen() < 5.0) {
            // 开启增氧机
            System.out.println("区域 " + areaId + " 溶解氧不足，开启增氧机");
            adjusted = true;
        } else if (latestData.getDissolvedOxygen() > 8.0) {
            // 关闭增氧机
            System.out.println("区域 " + areaId + " 溶解氧充足，关闭增氧机");
            adjusted = true;
        }

        // pH值调控（理想范围：7.5-8.5）
        if (latestData.getPh() < 7.5) {
            // 添加碱性物质
            System.out.println("区域 " + areaId + " pH值偏低，添加碱性物质");
            adjusted = true;
        } else if (latestData.getPh() > 8.5) {
            // 添加酸性物质
            System.out.println("区域 " + areaId + " pH值偏高，添加酸性物质");
            adjusted = true;
        }

        // 水温调控（理想范围：22-28 °C）
        if (latestData.getWaterTemperature() < 22.0) {
            // 开启加热设备
            System.out.println("区域 " + areaId + " 水温偏低，开启加热设备");
            adjusted = true;
        } else if (latestData.getWaterTemperature() > 28.0) {
            // 开启降温设备
            System.out.println("区域 " + areaId + " 水温偏高，开启降温设备");
            adjusted = true;
        }

        return adjusted;
    }

    /**
     * 查询水质历史数据
     */
    @Override
    public List<WaterQualityData> queryHistoryData(String areaId, LocalDateTime startTime, LocalDateTime endTime) {
        return waterQualityDataMapper.selectByTimeRange(areaId, startTime, endTime);
    }

    /**
     * 水质异常预警
     */
    @Override
    public List<WaterQualityData> waterQualityAnomalyWarn() {
        // 查询最近24小时的水质数据
        LocalDateTime startTime = LocalDateTime.now().minusHours(24);
        LocalDateTime endTime = LocalDateTime.now();
        
        // 获取所有水质数据
        List<WaterQualityData> allData = waterQualityDataMapper.selectList(null);
        List<WaterQualityData> anomalyData = new ArrayList<>();
        
        // 判断数据是否异常
        for (WaterQualityData data : allData) {
            if (data.getMonitoringTime().isAfter(startTime) && data.getMonitoringTime().isBefore(endTime)) {
                boolean isAnomaly = false;
                
                // 溶解氧异常判断（正常范围：5-8 mg/L）
                if (data.getDissolvedOxygen() < 5.0 || data.getDissolvedOxygen() > 8.0) {
                    isAnomaly = true;
                }
                
                // 水温异常判断（正常范围：22-28 °C）
                if (data.getWaterTemperature() < 22.0 || data.getWaterTemperature() > 28.0) {
                    isAnomaly = true;
                }
                
                // pH值异常判断（正常范围：7.5-8.5）
                if (data.getPh() < 7.5 || data.getPh() > 8.5) {
                    isAnomaly = true;
                }
                
                // 氨氮异常判断（正常范围：0-0.2 mg/L）
                if (data.getAmmoniaNitrogen() > 0.2) {
                    isAnomaly = true;
                }
                
                if (isAnomaly) {
                    anomalyData.add(data);
                }
            }
        }
        
        return anomalyData;
    }

    /**
     * 获取溶解氧分层数据
     */
    @Override
    public List<WaterQualityData> getDissolvedOxygenStratification(String areaId) {
        // 查询指定区域的最新溶解氧分层数据
        return waterQualityDataMapper.selectLatestByAreaId(areaId) != null ? 
               List.of(waterQualityDataMapper.selectLatestByAreaId(areaId)) : new ArrayList<>();
    }

    /**
     * 预测pH值趋势
     */
    @Override
    public List<Map<String, Object>> predictPhTrend(String areaId, int days) {
        // 获取历史pH值数据
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(30); // 使用最近30天的数据进行预测
        List<WaterQualityData> historyData = waterQualityAnomalyWarn();
        
        List<Map<String, Object>> prediction = new ArrayList<>();
        
        // 简单平均预测（实际应使用更复杂的预测算法）
        if (!historyData.isEmpty()) {
            double avgPh = historyData.stream()
                    .mapToDouble(WaterQualityData::getPh)
                    .average()
                    .orElse(8.0); // 默认值
            
            // 生成未来几天的预测数据
            for (int i = 1; i <= days; i++) {
                Map<String, Object> dataPoint = new HashMap<>();
                dataPoint.put("date", endTime.plusDays(i).toString());
                // 加入轻微波动
                double fluctuation = (Math.random() - 0.5) * 0.2;
                dataPoint.put("ph", Math.max(7.0, Math.min(9.0, avgPh + fluctuation)));
                prediction.add(dataPoint);
            }
        }
        
        return prediction;
    }

    /**
     * 预测盐度趋势
     */
    @Override
    public List<Map<String, Object>> predictSalinityTrend(String areaId, int days) {
        // 获取历史盐度数据
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(30); // 使用最近30天的数据进行预测
        List<WaterQualityData> historyData = waterQualityAnomalyWarn();
        
        List<Map<String, Object>> prediction = new ArrayList<>();
        
        // 简单平均预测（实际应使用更复杂的预测算法）
        if (!historyData.isEmpty()) {
            double avgSalinity = historyData.stream()
                    .mapToDouble(WaterQualityData::getSalinity)
                    .average()
                    .orElse(25.0); // 默认值
            
            // 生成未来几天的预测数据
            for (int i = 1; i <= days; i++) {
                Map<String, Object> dataPoint = new HashMap<>();
                dataPoint.put("date", endTime.plusDays(i).toString());
                // 加入轻微波动
                double fluctuation = (Math.random() - 0.5) * 2.0;
                dataPoint.put("salinity", Math.max(20.0, Math.min(35.0, avgSalinity + fluctuation)));
                prediction.add(dataPoint);
            }
        }
        
        return prediction;
    }

    /**
     * 获取浮游生物含量监测数据
     */
    @Override
    public List<WaterQualityData> getPlanktonContentData(String areaId, LocalDateTime startTime, LocalDateTime endTime) {
        // 查询指定时间范围的浮游生物含量数据
        return waterQualityDataMapper.selectByTimeRange(areaId, startTime, endTime);
    }

    /**
     * 获取气象数据
     */
    @Override
    public Map<String, Object> getMeteorologicalData(String areaId) {
        // 模拟气象数据（实际应从外部气象系统获取）
        Map<String, Object> meteorologicalData = new HashMap<>();
        
        meteorologicalData.put("temperature", 25.5); // 气温（°C）
        meteorologicalData.put("humidity", 70.5); // 湿度（%）
        meteorologicalData.put("windSpeed", 3.2); // 风速（m/s）
        meteorologicalData.put("windDirection", "东北风"); // 风向
        meteorologicalData.put("precipitation", 0); // 降水量（mm）
        meteorologicalData.put("pressure", 1013.25); // 气压（hPa）
        meteorologicalData.put("tideHeight", 2.5); // 潮高（m）
        meteorologicalData.put("tideType", "涨潮"); // 潮型
        meteorologicalData.put("updateTime", LocalDateTime.now().toString()); // 更新时间
        
        return meteorologicalData;
    }

    /**
     * 批量保存水质监测数据
     */
    @Override
    public boolean batchSaveWaterQualityData(List<WaterQualityData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return false;
        }
        
        // 设置监测时间和状态
        LocalDateTime now = LocalDateTime.now();
        for (WaterQualityData data : dataList) {
            if (data.getMonitoringTime() == null) {
                data.setMonitoringTime(now);
            }
            
            // 判断数据状态
            int status = 0; // 默认正常
            
            // 溶解氧异常判断
            if (data.getDissolvedOxygen() != null && (data.getDissolvedOxygen() < 5.0 || data.getDissolvedOxygen() > 8.0)) {
                status = 1;
            }
            
            // 水温异常判断
            if (data.getWaterTemperature() != null && (data.getWaterTemperature() < 22.0 || data.getWaterTemperature() > 28.0)) {
                status = 1;
            }
            
            // pH值异常判断
            if (data.getPh() != null && (data.getPh() < 7.5 || data.getPh() > 8.5)) {
                status = 1;
            }
            
            // 氨氮异常判断
            if (data.getAmmoniaNitrogen() != null && data.getAmmoniaNitrogen() > 0.2) {
                status = 1;
            }
            
            data.setStatus(status);
        }
        
        return saveBatch(dataList);
    }

    /**
     * 获取水质参数统计信息
     */
    @Override
    public Map<String, Object> getWaterQualityStatistics(String areaId, LocalDateTime startTime, LocalDateTime endTime) {
        // 获取指定时间范围的水质数据
        List<WaterQualityData> historyData = waterQualityAnomalyWarn();
        Map<String, Object> statistics = new HashMap<>();
        
        if (!historyData.isEmpty()) {
            // 溶解氧统计
            double avgDissolvedOxygen = historyData.stream()
                    .mapToDouble(WaterQualityData::getDissolvedOxygen)
                    .average()
                    .orElse(0);
            double minDissolvedOxygen = historyData.stream()
                    .mapToDouble(WaterQualityData::getDissolvedOxygen)
                    .min()
                    .orElse(0);
            double maxDissolvedOxygen = historyData.stream()
                    .mapToDouble(WaterQualityData::getDissolvedOxygen)
                    .max()
                    .orElse(0);
            
            // 水温统计
            double avgWaterTemperature = historyData.stream()
                    .mapToDouble(WaterQualityData::getWaterTemperature)
                    .average()
                    .orElse(0);
            double minWaterTemperature = historyData.stream()
                    .mapToDouble(WaterQualityData::getWaterTemperature)
                    .min()
                    .orElse(0);
            double maxWaterTemperature = historyData.stream()
                    .mapToDouble(WaterQualityData::getWaterTemperature)
                    .max()
                    .orElse(0);
            
            // pH值统计
            double avgPh = historyData.stream()
                    .mapToDouble(WaterQualityData::getPh)
                    .average()
                    .orElse(0);
            double minPh = historyData.stream()
                    .mapToDouble(WaterQualityData::getPh)
                    .min()
                    .orElse(0);
            double maxPh = historyData.stream()
                    .mapToDouble(WaterQualityData::getPh)
                    .max()
                    .orElse(0);
            
            // 氨氮统计
            double avgAmmoniaNitrogen = historyData.stream()
                    .mapToDouble(WaterQualityData::getAmmoniaNitrogen)
                    .average()
                    .orElse(0);
            double minAmmoniaNitrogen = historyData.stream()
                    .mapToDouble(WaterQualityData::getAmmoniaNitrogen)
                    .min()
                    .orElse(0);
            double maxAmmoniaNitrogen = historyData.stream()
                    .mapToDouble(WaterQualityData::getAmmoniaNitrogen)
                    .max()
                    .orElse(0);
            
            // 构建统计结果
            statistics.put("avgDissolvedOxygen", avgDissolvedOxygen);
            statistics.put("minDissolvedOxygen", minDissolvedOxygen);
            statistics.put("maxDissolvedOxygen", maxDissolvedOxygen);
            
            statistics.put("avgWaterTemperature", avgWaterTemperature);
            statistics.put("minWaterTemperature", minWaterTemperature);
            statistics.put("maxWaterTemperature", maxWaterTemperature);
            
            statistics.put("avgPh", avgPh);
            statistics.put("minPh", minPh);
            statistics.put("maxPh", maxPh);
            
            statistics.put("avgAmmoniaNitrogen", avgAmmoniaNitrogen);
            statistics.put("minAmmoniaNitrogen", minAmmoniaNitrogen);
            statistics.put("maxAmmoniaNitrogen", maxAmmoniaNitrogen);
            
            statistics.put("totalRecords", historyData.size());
        }
        
        return statistics;
    }
}
