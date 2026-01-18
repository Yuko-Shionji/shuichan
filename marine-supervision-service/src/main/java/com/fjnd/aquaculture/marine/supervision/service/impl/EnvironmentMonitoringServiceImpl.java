package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.Alarm;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;
import com.fjnd.aquaculture.marine.supervision.mapper.AlarmMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingAreaMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.EnvironmentalFactorMapper;
import com.fjnd.aquaculture.marine.supervision.service.EnvironmentMonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 环境监测服务实现类
 */
@Service
public class EnvironmentMonitoringServiceImpl extends ServiceImpl<EnvironmentalFactorMapper, EnvironmentalFactor> implements EnvironmentMonitoringService {

    private static final Logger log = LoggerFactory.getLogger(EnvironmentMonitoringServiceImpl.class);

    @Autowired
    private EnvironmentalFactorMapper environmentalFactorMapper;

    @Autowired
    private AlarmMapper alarmMapper;

    @Autowired
    private BreedingAreaMapper breedingAreaMapper;

    // 宁德海域环境预警阈值设定
    private static final Map<String, Double> WATER_TEMPERATURE_THRESHOLD = new HashMap<>(); // 水温阈值
    private static final Map<String, Double> DISSOLVED_OXYGEN_THRESHOLD = new HashMap<>(); // 溶解氧阈值
    private static final Map<String, Double> PH_VALUE_THRESHOLD = new HashMap<>(); // pH值阈值
    private static final Map<String, Double> SALINITY_THRESHOLD = new HashMap<>(); // 盐度阈值
    private static final Map<String, Double> AMMONIA_NITROGEN_THRESHOLD = new HashMap<>(); // 氨氮阈值

    // 静态初始化阈值
    static {
        // 水温控制：针对大黄鱼养殖设定18-28℃的适宜水温范围
        WATER_TEMPERATURE_THRESHOLD.put("MIN", 18.0);
        WATER_TEMPERATURE_THRESHOLD.put("MAX", 28.0);

        // 溶解氧标准：设定溶解氧含量≥5mg/L的最低阈值
        DISSOLVED_OXYGEN_THRESHOLD.put("MIN", 5.0);
        DISSOLVED_OXYGEN_THRESHOLD.put("MAX", 15.0);

        // pH值阈值
        PH_VALUE_THRESHOLD.put("MIN", 7.0);
        PH_VALUE_THRESHOLD.put("MAX", 8.5);

        // 盐度阈值
        SALINITY_THRESHOLD.put("MIN", 25.0);
        SALINITY_THRESHOLD.put("MAX", 35.0);

        // 氨氮阈值
        AMMONIA_NITROGEN_THRESHOLD.put("MIN", 0.0);
        AMMONIA_NITROGEN_THRESHOLD.put("MAX", 0.2);
    }

    @Override
    public EnvironmentalFactor getRealTimeEnvironmentData(Long areaId) {
        if (areaId == null) {
            return null;
        }

        return environmentalFactorMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<EnvironmentalFactor>()
                        .eq("area_id", areaId)
                        .eq("status", 1)
                        .orderByDesc("monitor_time")
                        .last("LIMIT 1")
        );
    }

    @Override
    public List<EnvironmentalFactor> getHistoricalEnvironmentData(Long areaId, LocalDateTime startTime, LocalDateTime endTime, Integer limit) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<EnvironmentalFactor> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();

        if (areaId != null) {
            queryWrapper.eq("area_id", areaId);
        }
        if (startTime != null) {
            queryWrapper.ge("monitor_time", startTime);
        }
        if (endTime != null) {
            queryWrapper.le("monitor_time", endTime);
        }

        queryWrapper.eq("status", 1)
                .orderByDesc("monitor_time");

        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }

        return environmentalFactorMapper.selectList(queryWrapper);
    }

    @Override
    public Map<String, Object> checkEnvironmentAbnormal(Long areaId) {
        Map<String, Object> result = new HashMap<>();
        result.put("areaId", areaId);
        result.put("hasAbnormal", false);
        result.put("abnormalFactors", new ArrayList<>());

        // 获取实时环境数据
        EnvironmentalFactor realTimeData = getRealTimeEnvironmentData(areaId);
        if (realTimeData == null) {
            result.put("message", "未获取到实时环境监测数据");
            return result;
        }

        List<Map<String, Object>> abnormalFactors = new ArrayList<>();

        // 检查水温
        Double waterTemperature = realTimeData.getWaterTemperature();
        if (waterTemperature != null) {
            Map<String, Object> tempResult = checkThreshold(waterTemperature, "waterTemperature", "水温", WATER_TEMPERATURE_THRESHOLD);
            if ((Boolean) tempResult.get("isAbnormal")) {
                abnormalFactors.add(tempResult);
            }
        }

        // 检查溶解氧
        Double dissolvedOxygen = realTimeData.getDissolvedOxygen();
        if (dissolvedOxygen != null) {
            Map<String, Object> doResult = checkThreshold(dissolvedOxygen, "dissolvedOxygen", "溶解氧", DISSOLVED_OXYGEN_THRESHOLD);
            if ((Boolean) doResult.get("isAbnormal")) {
                abnormalFactors.add(doResult);
            }
        }

        // 检查pH值
        Double phValue = realTimeData.getPhValue();
        if (phValue != null) {
            Map<String, Object> phResult = checkThreshold(phValue, "phValue", "pH值", PH_VALUE_THRESHOLD);
            if ((Boolean) phResult.get("isAbnormal")) {
                abnormalFactors.add(phResult);
            }
        }

        // 检查盐度
        Double salinity = realTimeData.getSalinity();
        if (salinity != null) {
            Map<String, Object> salinityResult = checkThreshold(salinity, "salinity", "盐度", SALINITY_THRESHOLD);
            if ((Boolean) salinityResult.get("isAbnormal")) {
                abnormalFactors.add(salinityResult);
            }
        }

        // 检查氨氮
        Double ammoniaNitrogen = realTimeData.getAmmoniaNitrogen();
        if (ammoniaNitrogen != null) {
            Map<String, Object> ammoniaResult = checkThreshold(ammoniaNitrogen, "ammoniaNitrogen", "氨氮", AMMONIA_NITROGEN_THRESHOLD);
            if ((Boolean) ammoniaResult.get("isAbnormal")) {
                abnormalFactors.add(ammoniaResult);
            }
        }

        // 更新结果
        if (!abnormalFactors.isEmpty()) {
            result.put("hasAbnormal", true);
            result.put("abnormalFactors", abnormalFactors);

            // 处理环境异常
            handleEnvironmentAbnormal(areaId, realTimeData);
        }

        return result;
    }

    @Override
    public Boolean handleEnvironmentAbnormal(Long areaId, EnvironmentalFactor envFactor) {
        try {
            // 1. 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                log.error("养殖区域不存在: areaId={}", areaId);
                return false;
            }

            List<String> abnormalFactors = new ArrayList<>();

            // 2. 检查水温异常
            if (envFactor.getWaterTemperature() != null) {
                if (envFactor.getWaterTemperature() < WATER_TEMPERATURE_THRESHOLD.get("MIN")) {
                    abnormalFactors.add("水温过低: " + envFactor.getWaterTemperature() + "℃");
                } else if (envFactor.getWaterTemperature() > WATER_TEMPERATURE_THRESHOLD.get("MAX")) {
                    abnormalFactors.add("水温过高: " + envFactor.getWaterTemperature() + "℃");
                }
            }

            // 3. 检查溶解氧异常
            if (envFactor.getDissolvedOxygen() != null) {
                if (envFactor.getDissolvedOxygen() < DISSOLVED_OXYGEN_THRESHOLD.get("MIN")) {
                    abnormalFactors.add("溶解氧过低: " + envFactor.getDissolvedOxygen() + "mg/L");
                    // 当溶解氧过低时，自动触发增氧机开启指令
                    sendAeratorCommand(areaId, "on");
                }
            }

            // 4. 检查其他异常...

            if (!abnormalFactors.isEmpty()) {
                // 5. 记录环境异常报警
                String alarmDesc = String.join(", ", abnormalFactors);
                createEnvironmentAlarm(areaId, area.getAreaName(), alarmDesc);

                // 6. 推送预警给养殖户APP
                pushFarmerAppAlert(areaId, "环境异常", alarmDesc);
            }

            return true;
        } catch (Exception e) {
            log.error("处理环境异常失败: areaId={}", areaId, e);
            return false;
        }
    }

    @Override
    public Boolean cacheEnvironmentData(EnvironmentalFactor envFactor) {
        // 这里模拟缓存环境监测数据（实际项目中应使用Redis或其他缓存机制）
        // 支持弱网络环境下的离线数据查看
        if (envFactor == null) {
            return false;
        }

        log.info("缓存环境监测数据: areaId={}, monitorTime={}", envFactor.getAreaId(), envFactor.getMonitorTime());
        return true;
    }

    @Override
    public Boolean syncOfflineEnvironmentData(Long areaId) {
        // 这里模拟同步离线环境监测数据（网络恢复时）
        if (areaId == null) {
            return false;
        }

        log.info("同步离线环境监测数据: areaId={}", areaId);
        return true;
    }

    @Override
    public List<EnvironmentalFactor> getRecent7DaysEnvironmentData(Long areaId) {
        if (areaId == null) {
            return new ArrayList<>();
        }

        // 支持离线查看最近7天的环境监测数据
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        List<EnvironmentalFactor> envData = environmentalFactorMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<EnvironmentalFactor>()
                        .eq("area_id", areaId)
                        .eq("status", 1)
                        .ge("monitor_time", sevenDaysAgo)
                        .orderByAsc("monitor_time")
        );

        return envData != null ? envData : new ArrayList<>();
    }

    @Override
    public Map<String, Double> getEnvironmentWarningThreshold(Integer factorType) {
        switch (factorType) {
            case 1: // 水温
                return new HashMap<>(WATER_TEMPERATURE_THRESHOLD);
            case 2: // 溶解氧
                return new HashMap<>(DISSOLVED_OXYGEN_THRESHOLD);
            case 3: // pH值
                return new HashMap<>(PH_VALUE_THRESHOLD);
            case 4: // 盐度
                return new HashMap<>(SALINITY_THRESHOLD);
            case 5: // 氨氮
                return new HashMap<>(AMMONIA_NITROGEN_THRESHOLD);
            default:
                return new HashMap<>();
        }
    }

    /**
     * 检查参数是否在阈值范围内
     */
    private Map<String, Object> checkThreshold(Double value, String factorKey, String factorName, Map<String, Double> thresholdMap) {
        Map<String, Object> result = new HashMap<>();
        result.put("factorKey", factorKey);
        result.put("factorName", factorName);
        result.put("value", value);
        result.put("minThreshold", thresholdMap.get("MIN"));
        result.put("maxThreshold", thresholdMap.get("MAX"));

        boolean isAbnormal = false;
        String description = "";

        if (value < thresholdMap.get("MIN")) {
            isAbnormal = true;
            description = factorName + "低于阈值: " + value;
        } else if (value > thresholdMap.get("MAX")) {
            isAbnormal = true;
            description = factorName + "高于阈值: " + value;
        } else {
            description = factorName + "正常: " + value;
        }

        result.put("isAbnormal", isAbnormal);
        result.put("description", description);

        return result;
    }

    /**
     * 向增氧机发送控制指令
     */
    private Boolean sendAeratorCommand(Long areaId, String command) {
        // 这里模拟向增氧机发送指令
        log.info("向区域 {} 的增氧机发送 {} 指令", areaId, command);

        // 实际项目中，这里应该调用硬件接口或MQTT消息队列发送命令
        // 模拟命令发送结果
        return true;
    }

    /**
     * 创建环境异常报警
     */
    private void createEnvironmentAlarm(Long areaId, String areaName, String alarmDesc) {
        try {
            Alarm alarm = new Alarm();
            alarm.setAreaId(areaId);
            alarm.setAreaName(areaName);
            alarm.setAlarmType(3); // 3-环境因素异常
            alarm.setAlarmLevel(2); // 2-严重
            alarm.setAlarmDescription(alarmDesc);
            alarm.setAlarmTime(LocalDateTime.now());
            alarm.setStatus(0); // 0-未处理

            alarmMapper.insert(alarm);
        } catch (Exception e) {
            log.error("创建环境异常报警失败", e);
        }
    }

    /**
     * 推送预警给养殖户APP
     */
    private Boolean pushFarmerAppAlert(Long areaId, String alertType, String alertContent) {
        // 这里模拟向养殖户APP推送预警
        log.info("向区域 {} 推送预警: 类型={}, 内容={}", areaId, alertType, alertContent);

        // 实际项目中，这里应该调用推送服务（如极光推送、友盟推送等）
        // 模拟推送结果
        return true;
    }
}
