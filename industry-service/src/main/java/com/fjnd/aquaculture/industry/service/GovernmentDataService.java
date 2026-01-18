package com.fjnd.aquaculture.industry.service;

import com.fjnd.aquaculture.industry.entity.dto.GovernmentDataDTO;
import com.fjnd.aquaculture.industry.entity.dto.FishermanRecordDTO;
import com.fjnd.aquaculture.industry.entity.dto.LarvaeLicenseDTO;
import com.fjnd.aquaculture.industry.entity.dto.LawEnforcementDataDTO;

import java.util.List;
import java.util.Map;

/**
 * 政务数据对接服务接口
 * 用于与宁德政务数据共享平台进行数据对接
 */
public interface GovernmentDataService {

    /**
     * 获取养殖户备案数据
     * @param params 查询参数
     * @return 养殖户备案数据列表
     */
    List<FishermanRecordDTO> getFishermanRecords(Map<String, Object> params);

    /**
     * 获取苗种生产许可数据
     * @param params 查询参数
     * @return 苗种生产许可数据列表
     */
    List<LarvaeLicenseDTO> getLarvaeLicenses(Map<String, Object> params);

    /**
     * 获取渔业执法数据
     * @param params 查询参数
     * @return 渔业执法数据列表
     */
    List<LawEnforcementDataDTO> getLawEnforcementData(Map<String, Object> params);

    /**
     * 同步政务数据到本地数据库
     * @param dataType 数据类型
     * @return 是否同步成功
     */
    Boolean syncGovernmentData(String dataType);

    /**
     * 验证数据有效性
     * @param data 待验证数据
     * @return 验证结果
     */
    Map<String, Object> validateData(GovernmentDataDTO data);

    /**
     * 获取数据同步状态
     * @return 数据同步状态
     */
    Map<String, Object> getSyncStatus();

    /**
     * 手动触发数据同步
     * @param dataType 数据类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 同步任务ID
     */
    String manualSyncData(String dataType, String startTime, String endTime);
}