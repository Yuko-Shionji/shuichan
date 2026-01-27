package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.marine.supervision.entity.BreedingFacility;
import com.fjnd.aquaculture.marine.supervision.service.IBreedingFacilityService;
import com.fjnd.aquaculture.common.entity.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 养殖设施控制器
 */
@RestController
@RequestMapping("/api/marine-supervision/facility")
public class BreedingFacilityController {

    @Autowired
    private IBreedingFacilityService breedingFacilityService;

    /**
     * 获取所有养殖设施列表
     * @return 养殖设施列表
     */
    @GetMapping("/list")
    public Result<List<BreedingFacility>> getAllFacilities() {
        List<BreedingFacility> facilities = breedingFacilityService.getAllFacilities();
        return Result.success(facilities);
    }

    /**
     * 根据ID获取养殖设施详情
     * @param id 设施ID
     * @return 养殖设施详情
     */
    @GetMapping("/detail/{id}")
    public Result<BreedingFacility> getFacilityById(@PathVariable Long id) {
        BreedingFacility facility = breedingFacilityService.getFacilityById(id);
        if (facility != null) {
            return Result.success(facility);
        } else {
            return Result.fail("设施不存在");
        }
    }

    /**
     * 根据养殖区域ID获取设施列表
     * @param areaId 养殖区域ID
     * @return 设施列表
     */
    @GetMapping("/list/area/{areaId}")
    public Result<List<BreedingFacility>> getFacilitiesByAreaId(@PathVariable Long areaId) {
        List<BreedingFacility> facilities = breedingFacilityService.getFacilitiesByAreaId(areaId);
        return Result.success(facilities);
    }

    /**
     * 添加养殖设施
     * @param facility 养殖设施信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Boolean> addFacility(@RequestBody BreedingFacility facility) {
        boolean result = breedingFacilityService.addFacility(facility);
        if (result) {
            return Result.success("添加成功", true);
        } else {
            return Result.fail("添加失败");
        }
    }

    /**
     * 更新养殖设施信息
     * @param facility 养殖设施信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Boolean> updateFacility(@RequestBody BreedingFacility facility) {
        boolean result = breedingFacilityService.updateFacility(facility);
        if (result) {
            return Result.success("更新成功", true);
        } else {
            return Result.fail("更新失败");
        }
    }

    /**
     * 删除养殖设施
     * @param id 设施ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteFacility(@PathVariable Long id) {
        boolean result = breedingFacilityService.deleteFacility(id);
        if (result) {
            return Result.success("删除成功", true);
        } else {
            return Result.fail("删除失败");
        }
    }

    /**
     * 获取设施状态统计信息
     * @return 状态统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getFacilityStatusStatistics() {
        Map<String, Object> statistics = breedingFacilityService.getFacilityStatusStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取需要维修的设施列表
     * @return 维修设施列表
     */
    @GetMapping("/maintenance/list")
    public Result<List<BreedingFacility>> getMaintenanceRequiredFacilities() {
        List<BreedingFacility> facilities = breedingFacilityService.getMaintenanceRequiredFacilities();
        return Result.success(facilities);
    }

    /**
     * 获取设施安全系数预警列表
     * @param threshold 安全系数阈值
     * @return 预警设施列表
     */
    @GetMapping("/safety/alert")
    public Result<List<BreedingFacility>> getSafetyAlertFacilities(@RequestParam(required = false, defaultValue = "60") Integer threshold) {
        List<BreedingFacility> facilities = breedingFacilityService.getSafetyAlertFacilities(threshold);
        return Result.success(facilities);
    }

    /**
     * 更新设施安全状态
     * @param facilityId 设施ID
     * @param safetyFactor 安全系数
     * @param damageDegree 破损程度
     * @param corrosionDegree 腐蚀程度
     * @return 操作结果
     */
    @PostMapping("/safety/update")
    public Result<Boolean> updateFacilitySafetyStatus(@RequestParam Long facilityId, @RequestParam Integer safetyFactor,
                                                     @RequestParam Integer damageDegree, @RequestParam Integer corrosionDegree) {
        boolean result = breedingFacilityService.updateFacilitySafetyStatus(facilityId, safetyFactor, damageDegree, corrosionDegree);
        if (result) {
            return Result.success("更新成功", true);
        } else {
            return Result.fail("更新失败");
        }
    }

    /**
     * 生成设施检修计划
     * @param facilityId 设施ID
     * @param days 检修间隔天数
     * @return 检修计划
     */
    @PostMapping("/inspection/plan")
    public Result<BreedingFacility> generateInspectionPlan(@RequestParam Long facilityId, @RequestParam(required = false, defaultValue = "30") Integer days) {
        BreedingFacility facility = breedingFacilityService.generateInspectionPlan(facilityId, days);
        if (facility != null) {
            return Result.success("检修计划生成成功", facility);
        } else {
            return Result.fail("检修计划生成失败");
        }
    }

    /**
     * 处理潮汐联动预警
     * @return 预警结果
     */
    @GetMapping("/tide/warning")
    public Result<List<Map<String, Object>>> handleTideWarning() {
        List<Map<String, Object>> warningResult = breedingFacilityService.handleTideWarning();
        return Result.success(warningResult);
    }
}
