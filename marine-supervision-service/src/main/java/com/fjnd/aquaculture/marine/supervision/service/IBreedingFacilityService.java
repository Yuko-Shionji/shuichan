package com.fjnd.aquaculture.marine.supervision.service;

import com.fjnd.aquaculture.marine.supervision.entity.BreedingFacility;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.common.entity.Result;

import java.util.List;
import java.util.Map;

/**
 * 养殖设施Service接口
 */
public interface IBreedingFacilityService extends IService<BreedingFacility> {

    /**
     * 获取所有养殖设施列表
     * @return 养殖设施列表
     */
    List<BreedingFacility> getAllFacilities();

    /**
     * 根据ID获取养殖设施详情
     * @param id 设施ID
     * @return 养殖设施详情
     */
    BreedingFacility getFacilityById(Long id);

    /**
     * 根据养殖区域ID获取设施列表
     * @param areaId 养殖区域ID
     * @return 设施列表
     */
    List<BreedingFacility> getFacilitiesByAreaId(Long areaId);

    /**
     * 添加养殖设施
     * @param facility 养殖设施信息
     * @return 操作结果
     */
    boolean addFacility(BreedingFacility facility);

    /**
     * 更新养殖设施信息
     * @param facility 养殖设施信息
     * @return 操作结果
     */
    boolean updateFacility(BreedingFacility facility);

    /**
     * 删除养殖设施
     * @param id 设施ID
     * @return 操作结果
     */
    boolean deleteFacility(Long id);

    /**
     * 获取设施状态统计信息
     * @return 状态统计信息
     */
    Map<String, Object> getFacilityStatusStatistics();

    /**
     * 获取需要维修的设施列表
     * @return 维修设施列表
     */
    List<BreedingFacility> getMaintenanceRequiredFacilities();

    /**
     * 获取设施安全系数预警列表
     * @param threshold 安全系数阈值
     * @return 预警设施列表
     */
    List<BreedingFacility> getSafetyAlertFacilities(Integer threshold);

    /**
     * 更新设施安全状态
     * @param facilityId 设施ID
     * @param safetyFactor 安全系数
     * @param damageDegree 破损程度
     * @param corrosionDegree 腐蚀程度
     * @return 操作结果
     */
    boolean updateFacilitySafetyStatus(Long facilityId, Integer safetyFactor, Integer damageDegree, Integer corrosionDegree);

    /**
     * 生成设施检修计划
     * @param facilityId 设施ID
     * @param days 检修间隔天数
     * @return 检修计划
     */
    BreedingFacility generateInspectionPlan(Long facilityId, Integer days);

    /**
     * 处理潮汐联动预警
     * @return 预警结果
     */
    List<Map<String, Object>> handleTideWarning();
}
