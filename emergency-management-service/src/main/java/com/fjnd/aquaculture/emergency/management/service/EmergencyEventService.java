package com.fjnd.aquaculture.emergency.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.emergency.management.entity.EmergencyEvent;
import com.fjnd.aquaculture.emergency.management.entity.vo.EmergencyEventVO;

import java.util.List;
import java.util.Map;

/**
 * 应急事件服务接口
 */
public interface EmergencyEventService extends IService<EmergencyEvent> {
    
    /**
     * 生成应急事件编号
     * @param eventType 事件类型
     * @return 事件编号
     */
    String generateEventNo(Integer eventType);
    
    /**
     * 记录应急事件
     * @param emergencyEvent 应急事件信息
     * @return 事件ID
     */
    Long recordEmergencyEvent(EmergencyEvent emergencyEvent);
    
    /**
     * 处理灾害预警
     * @param emergencyEvent 应急事件信息
     * @return 是否处理成功
     */
    Boolean handleDisasterWarning(EmergencyEvent emergencyEvent);
    
    /**
     * 处理病害预警
     * @param emergencyEvent 应急事件信息
     * @return 是否处理成功
     */
    Boolean handleDiseaseWarning(EmergencyEvent emergencyEvent);
    
    /**
     * 处理执法调度
     * @param emergencyEvent 应急事件信息
     * @return 是否处理成功
     */
    Boolean handleLawEnforcement(EmergencyEvent emergencyEvent);
    
    /**
     * 处理水质异常预警
     * @param message 水质异常消息
     * @return 是否处理成功
     */
    Boolean handleWaterQualityAlarm(String message);
    
    /**
     * 获取应急事件详情
     * @param eventId 事件ID
     * @return 应急事件详情
     */
    EmergencyEventVO getEmergencyEventDetail(Long eventId);
    
    /**
     * 查询应急事件列表
     * @param params 查询参数
     * @param pageNum 页码
     * @param pageSize 每页记录数
     * @return 应急事件列表
     */
    Map<String, Object> queryEmergencyEventList(Map<String, Object> params, Integer pageNum, Integer pageSize);
    
    /**
     * 更新应急事件处理状态
     * @param eventId 事件ID
     * @param handleStatus 处理状态
     * @param handleResult 处理结果
     * @param handler 处理人
     * @return 是否更新成功
     */
    Boolean updateHandleStatus(Long eventId, Integer handleStatus, String handleResult, String handler);
    
    /**
     * 查询应急事件统计数据
     * @return 统计数据
     */
    Map<String, Object> getEmergencyEventStatistics();
}
