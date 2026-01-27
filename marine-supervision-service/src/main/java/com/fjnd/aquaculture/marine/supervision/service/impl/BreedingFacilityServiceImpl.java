package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingFacility;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingFacilityMapper;
import com.fjnd.aquaculture.marine.supervision.service.IBreedingFacilityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 养殖设施Service实现类
 */
@Service
public class BreedingFacilityServiceImpl extends ServiceImpl<BreedingFacilityMapper, BreedingFacility> implements IBreedingFacilityService {

    @Override
    public List<BreedingFacility> getAllFacilities() {
        return baseMapper.selectList(null);
    }

    @Override
    public BreedingFacility getFacilityById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<BreedingFacility> getFacilitiesByAreaId(Long areaId) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("area_id", areaId);
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public boolean addFacility(BreedingFacility facility) {
        facility.setCreateTime(LocalDateTime.now());
        facility.setUpdateTime(LocalDateTime.now());
        // 默认安全系数为100，破损和腐蚀程度为0
        facility.setSafetyFactor(100);
        facility.setDamageDegree(0);
        facility.setCorrosionDegree(0);
        // 默认下次检修时间为30天后
        facility.setNextInspectionTime(LocalDateTime.now().plusDays(30));
        return baseMapper.insert(facility) > 0;
    }

    @Override
    public boolean updateFacility(BreedingFacility facility) {
        facility.setUpdateTime(LocalDateTime.now());
        return baseMapper.updateById(facility) > 0;
    }

    @Override
    public boolean deleteFacility(Long id) {
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Object> getFacilityStatusStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 查询所有设施
        List<BreedingFacility> allFacilities = getAllFacilities();
        int totalCount = allFacilities.size();
        
        // 统计各状态设施数量
        int normalCount = 0;
        int maintenanceCount = 0;
        int faultCount = 0;
        int disabledCount = 0;
        
        for (BreedingFacility facility : allFacilities) {
            switch (facility.getStatus()) {
                case 1:
                    normalCount++;
                    break;
                case 2:
                    maintenanceCount++;
                    break;
                case 3:
                    faultCount++;
                    break;
                case 0:
                    disabledCount++;
                    break;
            }
        }
        
        // 统计安全系数低的设施数量
        int safetyAlertCount = 0;
        for (BreedingFacility facility : allFacilities) {
            if (facility.getSafetyFactor() < 60) {
                safetyAlertCount++;
            }
        }
        
        // 统计需要维修的设施数量
        int needMaintenanceCount = getMaintenanceRequiredFacilities().size();
        
        // 构建统计结果
        statistics.put("totalCount", totalCount);
        statistics.put("normalCount", normalCount);
        statistics.put("maintenanceCount", maintenanceCount);
        statistics.put("faultCount", faultCount);
        statistics.put("disabledCount", disabledCount);
        statistics.put("safetyAlertCount", safetyAlertCount);
        statistics.put("needMaintenanceCount", needMaintenanceCount);
        
        return statistics;
    }

    @Override
    public List<BreedingFacility> getMaintenanceRequiredFacilities() {
        // 查询需要维修的设施：故障状态或安全系数低于60或破损/腐蚀程度高于50
        List<BreedingFacility> allFacilities = getAllFacilities();
        List<BreedingFacility> maintenanceList = new ArrayList<>();
        
        for (BreedingFacility facility : allFacilities) {
            // 故障状态
            if (facility.getStatus() == 3) {
                maintenanceList.add(facility);
            } 
            // 安全系数低于60
            else if (facility.getSafetyFactor() < 60) {
                maintenanceList.add(facility);
            } 
            // 破损程度高于50
            else if (facility.getDamageDegree() > 50) {
                maintenanceList.add(facility);
            } 
            // 腐蚀程度高于50
            else if (facility.getCorrosionDegree() > 50) {
                maintenanceList.add(facility);
            }
        }
        
        return maintenanceList;
    }

    @Override
    public List<BreedingFacility> getSafetyAlertFacilities(Integer threshold) {
        if (threshold == null) {
            threshold = 60;
        }
        
        List<BreedingFacility> allFacilities = getAllFacilities();
        List<BreedingFacility> alertList = new ArrayList<>();
        
        for (BreedingFacility facility : allFacilities) {
            if (facility.getSafetyFactor() < threshold) {
                alertList.add(facility);
            }
        }
        
        return alertList;
    }

    @Override
    public boolean updateFacilitySafetyStatus(Long facilityId, Integer safetyFactor, Integer damageDegree, Integer corrosionDegree) {
        BreedingFacility facility = baseMapper.selectById(facilityId);
        if (facility == null) {
            return false;
        }
        
        // 更新安全状态
        facility.setSafetyFactor(safetyFactor);
        facility.setDamageDegree(damageDegree);
        facility.setCorrosionDegree(corrosionDegree);
        
        // 根据安全系数更新设施状态
        if (safetyFactor < 30) {
            facility.setStatus(3); // 故障
        } else if (safetyFactor < 60) {
            facility.setStatus(2); // 维护中
        } else {
            facility.setStatus(1); // 正常使用
        }
        
        facility.setUpdateTime(LocalDateTime.now());
        
        return baseMapper.updateById(facility) > 0;
    }

    @Override
    public BreedingFacility generateInspectionPlan(Long facilityId, Integer days) {
        BreedingFacility facility = baseMapper.selectById(facilityId);
        if (facility == null) {
            return null;
        }
        
        // 设置下次检修时间
        facility.setNextInspectionTime(LocalDateTime.now().plusDays(days));
        
        // 生成检修计划内容
        String inspectionPlan = "\n1. 检查设施整体结构稳定性\n" +
                                "2. 评估网箱破损程度\n" +
                                "3. 检查支架腐蚀情况\n" +
                                "4. 测试设备运行状态\n" +
                                "5. 清理设施表面附着物\n" +
                                "6. 记录检修结果并更新安全系数"; 
        
        facility.setInspectionPlan(inspectionPlan);
        facility.setUpdateTime(LocalDateTime.now());
        
        baseMapper.updateById(facility);
        
        return facility;
    }

    @Override
    public List<Map<String, Object>> handleTideWarning() {
        // 模拟潮汐联动设施防护预警处理
        List<Map<String, Object>> warningResult = new ArrayList<>();
        
        // 获取所有正常运行的网箱设施
        List<BreedingFacility> allFacilities = getAllFacilities();
        List<BreedingFacility> netCageFacilities = new ArrayList<>();
        
        for (BreedingFacility facility : allFacilities) {
            if (facility.getFacilityType() == 1 && facility.getStatus() == 1) {
                netCageFacilities.add(facility);
            }
        }
        
        // 模拟潮汐数据（实际应该从外部系统获取）
        double currentWaterLevel = 3.8; // 当前水位
        double highTideLevel = 4.2; // 高潮水位
        double tideRiseSpeed = 0.05; // 水位上涨速度（米/小时）
        
        // 计算预计达到高潮的时间
        double timeToHighTide = (highTideLevel - currentWaterLevel) / tideRiseSpeed;
        
        // 检查是否需要预警
        if (currentWaterLevel > 3.5) {
            for (BreedingFacility facility : netCageFacilities) {
                Map<String, Object> warning = new HashMap<>();
                warning.put("facilityId", facility.getId());
                warning.put("facilityName", facility.getFacilityName());
                warning.put("currentWaterLevel", currentWaterLevel);
                warning.put("highTideLevel", highTideLevel);
                warning.put("timeToHighTide", timeToHighTide);
                warning.put("warningMessage", "当前水位较高，预计" + String.format("%.1f", timeToHighTide) + "小时后达到高潮，请注意设施安全！");
                warning.put("warningLevel", currentWaterLevel > 3.8 ? "严重" : "警告");
                warningResult.add(warning);
            }
        }
        
        return warningResult;
    }
}
