package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.*;
import com.fjnd.aquaculture.marine.supervision.service.BreedingDensityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 养殖密度管控Controller
 */
@Api(tags = "养殖密度管控")
@RestController
@RequestMapping("/density-control")
public class DensityControlController {

    @Autowired
    private BreedingDensityService breedingDensityService;

    /**
     * 获取实时密度数据
     */
    @ApiOperation("获取实时密度数据")
    @GetMapping("/real-time/{areaId}")
    public Result<BreedingDensity> getRealTimeDensity(@PathVariable Long areaId) {
        BreedingDensity result = breedingDensityService.getRealTimeDensity(areaId);
        return Result.success(result);
    }

    /**
     * 获取区域密度统计
     */
    @ApiOperation("获取区域密度统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getAreaDensityStatistics() {
        Map<String, Object> result = breedingDensityService.getAreaDensityStatistics();
        return Result.success(result);
    }

    /**
     * 获取历史密度趋势
     */
    @ApiOperation("获取历史密度趋势")
    @GetMapping("/trend")
    public Result<List<BreedingDensityHistory>> getDensityTrend(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String breedType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "2") Integer dataType) {
        List<BreedingDensityHistory> result = breedingDensityService.getDensityTrend(areaId, breedType, startTime, endTime, dataType);
        return Result.success(result);
    }

    /**
     * 获取养殖品种密度标准
     */
    @ApiOperation("获取养殖品种密度标准")
    @GetMapping("/standard")
    public Result<BreedDensityStandard> getBreedDensityStandard(
            @RequestParam String breedType,
            @RequestParam(defaultValue = "2") Integer growthStage) {
        BreedDensityStandard result = breedingDensityService.getBreedDensityStandard(breedType, growthStage);
        return Result.success(result);
    }

    /**
     * 获取环境因素数据
     */
    @ApiOperation("获取环境因素数据")
    @GetMapping("/environmental-factors")
    public Result<List<EnvironmentalFactor>> getEnvironmentalFactors(
            @RequestParam(required = false) Long areaId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<EnvironmentalFactor> result = breedingDensityService.getEnvironmentalFactors(areaId, startTime, endTime);
        return Result.success(result);
    }

    /**
     * 获取密度调整建议
     */
    @ApiOperation("获取密度调整建议")
    @GetMapping("/suggestions")
    public Result<List<Map<String, Object>>> getDensityAdjustmentSuggestions(
            @RequestParam(required = false) Long areaId) {
        List<Map<String, Object>> result = breedingDensityService.generateDensityAdjustmentSuggestions(areaId);
        return Result.success(result);
    }

    /**
     * 计算密度影响系数
     */
    @ApiOperation("计算密度影响系数")
    @PostMapping("/calculate-influence-coefficient")
    public Result<Double> calculateDensityInfluenceCoefficient(@RequestBody EnvironmentalFactor environmentalFactor) {
        Double result = breedingDensityService.calculateDensityInfluenceCoefficient(environmentalFactor);
        return Result.success(result);
    }
    
    /**
     * 获取密度预测趋势
     */
    @ApiOperation("获取密度预测趋势")
    @GetMapping("/predict/{areaId}")
    public Result<List<Map<String, Object>>> getDensityPrediction(
            @PathVariable Long areaId,
            @RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> result = breedingDensityService.predictDensityTrend(areaId, days);
        return Result.success(result);
    }
    
    /**
     * 获取密度预测趋势（支持无区域ID）
     */
    @ApiOperation("获取密度预测趋势")
    @GetMapping("/predict")
    public Result<List<Map<String, Object>>> getDensityPredictionWithoutAreaId(
            @RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> result = breedingDensityService.predictDensityTrend(null, days);
        return Result.success(result);
    }
    
    /**
     * 添加测试数据并生成密度调整建议
     */
    @ApiOperation("添加测试数据并生成密度调整建议")
    @ApiImplicitParam(name = "areaId", value = "养殖区域ID", required = true, dataType = "Long", paramType = "path")
    @PostMapping("/test-data-and-suggestions/{areaId}")
    public Result<Map<String, Object>> addTestDataAndGenerateSuggestions(
            @PathVariable Long areaId, @RequestBody Map<String, Object> testData) {
        Map<String, Object> result = breedingDensityService.addTestDataAndGenerateSuggestions(areaId, testData);
        return Result.success(result);
    }
}
