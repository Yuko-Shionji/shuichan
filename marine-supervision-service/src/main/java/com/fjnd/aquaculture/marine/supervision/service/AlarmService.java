package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.Alarm;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;

import java.util.List;
import java.util.Map;

/**
 * 养殖密度报警Service接口
 */
public interface AlarmService extends IService<Alarm> {
    
    /**
     * 检查养殖密度并触发报警
     * @param area 养殖区域
     * @param currentDensity 当前密度
     * @return 报警信息
     */
    Map<String, Object> checkDensityAndAlarm(BreedingArea area, Double currentDensity);
    
    /**
     * 获取报警列表
     * @param params 查询参数
     * @return 报警列表
     */
    Map<String, Object> getAlarmList(Map<String, Object> params);
    
    /**
     * 获取未处理的报警数量
     * @return 未处理报警数量
     */
    Integer getUnprocessedAlarmCount();
    
    /**
     * 处理报警
     * @param id 报警ID
     * @param handler 处理人
     * @param handleRemark 处理备注
     * @return 处理结果
     */
    boolean handleAlarm(Long id, String handler, String handleRemark);
    
    /**
     * 忽略报警
     * @param id 报警ID
     * @return 忽略结果
     */
    boolean ignoreAlarm(Long id);
    
    /**
     * 获取报警统计信息
     * @return 报警统计信息
     */
    Map<String, Object> getAlarmStatistics();
}