package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensity;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensityHistory;
import com.fjnd.aquaculture.marine.supervision.service.BreedingDensityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 养殖密度数据控制器
 */
@Api(tags = "养殖密度数据管理")
@RestController
@RequestMapping("/breeding-density")
public class BreedingDensityController {

    @Autowired
    private BreedingDensityService breedingDensityService;

    /**
     * 获取实时密度数据
     */
    @ApiOperation("获取实时密度数据")
    @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "path")
    @GetMapping("/real-time/{areaId}")
    public Result<BreedingDensity> getRealTimeDensity(@PathVariable Long areaId) {
        BreedingDensity density = breedingDensityService.getRealTimeDensity(areaId);
        if (density != null) {
            return Result.success("获取成功", density);
        } else {
            return Result.fail("未找到实时密度数据");
        }
    }

    /**
     * 获取区域密度统计
     */
    @ApiOperation("获取区域密度统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getAreaDensityStatistics() {
        Map<String, Object> statistics = breedingDensityService.getAreaDensityStatistics();
        return Result.success("获取成功", statistics);
    }

    /**
     * 获取历史密度趋势
     */
    @ApiOperation("获取历史密度趋势")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "breedType", value = "养殖品种", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "dataType", value = "数据类型（1：小时，2：天，3：周，4：月）", required = true, dataType = "Integer", paramType = "query")
    })
    @GetMapping("/trend/history")
    public Result<List<BreedingDensityHistory>> getDensityTrend(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String breedType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam Integer dataType) {
        List<BreedingDensityHistory> trend = breedingDensityService.getDensityTrend(areaId, breedType, startTime, endTime, dataType);
        return Result.success("获取成功", trend);
    }

    /**
     * 多条件查询实时密度数据
     */
    @ApiOperation("多条件查询实时密度数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = false, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "breedType", value = "养殖品种", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, dataType = "LocalDateTime", paramType = "query")
    })
    @GetMapping("/query")
    public Result<List<BreedingDensity>> queryBreedingDensity(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String breedType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<BreedingDensity> densityList = breedingDensityService.queryBreedingDensity(areaId, breedType, startTime, endTime);
        return Result.success("查询成功", densityList);
    }

    /**
     * 预测未来养殖密度变化趋势
     */
    @ApiOperation("预测未来养殖密度变化趋势")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "days", value = "预测天数", required = true, dataType = "int", paramType = "query")
    })
    @GetMapping("/trend/prediction")
    public Result<List<Map<String, Object>>> predictDensityTrend(@RequestParam Long areaId, @RequestParam int days) {
        List<Map<String, Object>> prediction = breedingDensityService.predictDensityTrend(areaId, days);
        if (!prediction.isEmpty()) {
            return Result.success("预测成功", prediction);
        } else {
            return Result.fail("预测失败，未找到足够的数据");
        }
    }

    /**
     * 评估养殖密度状态
     */
    @ApiOperation("评估养殖密度状态")
    @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "path")
    @GetMapping("/evaluation/{areaId}")
    public Result<Map<String, Object>> evaluateDensityStatus(@PathVariable Long areaId) {
        Map<String, Object> evaluation = breedingDensityService.evaluateDensityStatus(areaId);
        if (evaluation.get("success") != null && (boolean) evaluation.get("success")) {
            return Result.success("评估成功", evaluation);
        } else {
            return Result.fail((String) evaluation.get("message"));
        }
    }
    
    /**
     * 分析养殖密度与环境因素的相关性
     */
    @ApiOperation("分析养殖密度与环境因素的相关性")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "path"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "LocalDateTime", paramType = "query")
    })
    @GetMapping("/analysis/correlation/{areaId}")
    public Result<Map<String, Object>> analyzeDensityEnvironmentCorrelation(
            @PathVariable Long areaId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Map<String, Object> result = breedingDensityService.analyzeDensityEnvironmentCorrelation(areaId, startTime, endTime);
        if (result.get("success") != null && (boolean) result.get("success")) {
            return Result.success("相关性分析成功", result);
        } else {
            return Result.fail((String) result.get("message"));
        }
    }
    
    /**
     * 检测养殖密度异常数据
     */
    @ApiOperation("检测养殖密度异常数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "path"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "LocalDateTime", paramType = "query")
    })
    @GetMapping("/analysis/anomaly/{areaId}")
    public Result<List<Map<String, Object>>> detectDensityAnomalies(
            @PathVariable Long areaId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<Map<String, Object>> anomalies = breedingDensityService.detectDensityAnomalies(areaId, startTime, endTime);
        if (!anomalies.isEmpty()) {
            return Result.success("异常检测成功", anomalies);
        } else {
            return Result.success("未检测到异常数据", anomalies);
        }
    }
    
    /**
     * 计算最优养殖密度
     */
    @ApiOperation("计算最优养殖密度")
    @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "path")
    @GetMapping("/analysis/optimal-density/{areaId}")
    public Result<Map<String, Object>> calculateOptimalDensity(@PathVariable Long areaId) {
        Map<String, Object> result = breedingDensityService.calculateOptimalDensity(areaId, null);
        if (result.get("success") != null && (boolean) result.get("success")) {
            return Result.success("最优密度计算成功", result);
        } else {
            return Result.fail((String) result.get("message"));
        }
    }
}