package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.Alarm;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.mapper.AlarmMapper;
import com.fjnd.aquaculture.marine.supervision.service.AlarmService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 养殖密度报警Service实现类
 */
@Service
public class AlarmServiceImpl extends ServiceImpl<AlarmMapper, Alarm> implements AlarmService {
    
    @Override
    public Map<String, Object> checkDensityAndAlarm(BreedingArea area, Double currentDensity) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取最大允许密度
        Integer maxDensityInteger = area.getMaxDensity();
        Double maxAllowedDensity = maxDensityInteger != null ? maxDensityInteger.doubleValue() : 1000.0; // 默认最大允许密度
        
        // 初始化结果
        result.put("areaId", area.getId());
        result.put("areaName", area.getAreaName());
        result.put("currentDensity", currentDensity);
        result.put("maxAllowedDensity", maxAllowedDensity);
        result.put("isAlarm", false);
        
        // 检查密度是否超标
        if (currentDensity > maxAllowedDensity) {
            // 触发报警
            Alarm alarm = new Alarm();
            alarm.setAreaId(area.getId());
            alarm.setAreaName(area.getAreaName());
            alarm.setAlarmType(1); // 密度超标
            
            // 计算超标比例
            double exceedRatio = (currentDensity - maxAllowedDensity) / maxAllowedDensity * 100;
            if (exceedRatio > 20) {
                alarm.setAlarmLevel(2); // 严重
            } else {
                alarm.setAlarmLevel(1); // 警告
            }
            
            alarm.setCurrentDensity(currentDensity);
            alarm.setMaxAllowedDensity(maxAllowedDensity);
            alarm.setAlarmDescription("养殖密度超标：当前密度 " + currentDensity + " 尾/立方米，最大允许密度 " + maxAllowedDensity + " 尾/立方米");
            alarm.setAlarmTime(LocalDateTime.now());
            alarm.setStatus(0); // 未处理
            
            // 保存报警信息
            this.save(alarm);
            
            // 更新结果
            result.put("isAlarm", true);
            result.put("alarm", alarm);
            result.put("alarmLevel", alarm.getAlarmLevel());
            result.put("alarmDescription", alarm.getAlarmDescription());
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getAlarmList(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        // 分页参数
        Integer pageNum = (Integer) params.getOrDefault("pageNum", 1);
        Integer pageSize = (Integer) params.getOrDefault("pageSize", 10);
        
        // 构建查询条件
        LambdaQueryWrapper<Alarm> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按报警类型筛选
        if (params.containsKey("alarmType")) {
            queryWrapper.eq(Alarm::getAlarmType, params.get("alarmType"));
        }
        
        // 按报警等级筛选
        if (params.containsKey("alarmLevel")) {
            queryWrapper.eq(Alarm::getAlarmLevel, params.get("alarmLevel"));
        }
        
        // 按状态筛选
        if (params.containsKey("status")) {
            queryWrapper.eq(Alarm::getStatus, params.get("status"));
        }
        
        // 按时间范围筛选
        if (params.containsKey("startTime") && params.containsKey("endTime")) {
            queryWrapper.between(Alarm::getAlarmTime, params.get("startTime"), params.get("endTime"));
        }
        
        // 按养殖区域筛选
        if (params.containsKey("areaId")) {
            queryWrapper.eq(Alarm::getAreaId, params.get("areaId"));
        }
        
        // 按时间降序排序
        queryWrapper.orderByDesc(Alarm::getAlarmTime);
        
        // 执行分页查询
        Page<Alarm> page = this.page(new Page<>(pageNum, pageSize), queryWrapper);
        
        // 设置结果
        result.put("total", page.getTotal());
        result.put("list", page.getRecords());
        result.put("pageNum", page.getCurrent());
        result.put("pageSize", page.getSize());
        
        return result;
    }
    
    @Override
    public Integer getUnprocessedAlarmCount() {
        LambdaQueryWrapper<Alarm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Alarm::getStatus, 0); // 未处理
        long count = this.count(queryWrapper);
        return Math.toIntExact(count);
    }
    
    @Override
    public boolean handleAlarm(Long id, String handler, String handleRemark) {
        Alarm alarm = this.getById(id);
        if (alarm == null) {
            return false;
        }
        
        // 更新报警状态
        alarm.setStatus(1); // 已处理
        alarm.setHandler(handler);
        alarm.setHandleTime(LocalDateTime.now());
        alarm.setHandleRemark(handleRemark);
        
        return this.updateById(alarm);
    }
    
    @Override
    public boolean ignoreAlarm(Long id) {
        Alarm alarm = this.getById(id);
        if (alarm == null) {
            return false;
        }
        
        // 更新报警状态
        alarm.setStatus(2); // 已忽略
        
        return this.updateById(alarm);
    }
    
    @Override
    public Map<String, Object> getAlarmStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总报警数
        statistics.put("total", this.count());
        
        // 未处理报警数
        LambdaQueryWrapper<Alarm> unprocessedWrapper = new LambdaQueryWrapper<>();
        unprocessedWrapper.eq(Alarm::getStatus, 0);
        statistics.put("unprocessed", this.count(unprocessedWrapper));
        
        // 已处理报警数
        LambdaQueryWrapper<Alarm> processedWrapper = new LambdaQueryWrapper<>();
        processedWrapper.eq(Alarm::getStatus, 1);
        statistics.put("processed", this.count(processedWrapper));
        
        // 已忽略报警数
        LambdaQueryWrapper<Alarm> ignoredWrapper = new LambdaQueryWrapper<>();
        ignoredWrapper.eq(Alarm::getStatus, 2);
        statistics.put("ignored", this.count(ignoredWrapper));
        
        // 按类型统计
        LambdaQueryWrapper<Alarm> densityAlarmWrapper = new LambdaQueryWrapper<>();
        densityAlarmWrapper.eq(Alarm::getAlarmType, 1);
        statistics.put("densityAlarm", this.count(densityAlarmWrapper));
        
        // 按等级统计
        LambdaQueryWrapper<Alarm> warningWrapper = new LambdaQueryWrapper<>();
        warningWrapper.eq(Alarm::getAlarmLevel, 1);
        statistics.put("warning", this.count(warningWrapper));
        
        LambdaQueryWrapper<Alarm> seriousWrapper = new LambdaQueryWrapper<>();
        seriousWrapper.eq(Alarm::getAlarmLevel, 2);
        statistics.put("serious", this.count(seriousWrapper));
        
        return statistics;
    }
}