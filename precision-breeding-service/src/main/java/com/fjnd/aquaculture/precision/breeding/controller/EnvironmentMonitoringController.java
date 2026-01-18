package com.fjnd.aquaculture.precision.breeding.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.precision.breeding.entity.WaterQualityData;
import com.fjnd.aquaculture.precision.breeding.service.EnvironmentMonitoringService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 环境监测Controller
 */
@Api(tags = "环境监测")
@RestController
@RequestMapping("/api/precision-breeding/environment-monitoring")
public class EnvironmentMonitoringController {

    @Autowired
    private EnvironmentMonitoringService environmentMonitoringService;

    /**
     * 水质实时监测
     */
    @ApiOperation("水质实时监测")
    @GetMapping("/real-time/{areaId}")
    public Result<WaterQualityData> realTimeMonitoring(@PathVariable String areaId) {
        WaterQualityData result = environmentMonitoringService.realTimeMonitoring(areaId);
        return Result.success(result);
    }

    /**
     * 自动调控水质
     */
    @ApiOperation("自动调控水质")
    @PostMapping("/auto-adjust/{areaId}")
    public Result<Boolean> autoAdjustWaterQuality(@PathVariable String areaId) {
        Boolean result = environmentMonitoringService.autoAdjustWaterQuality(areaId);
        return Result.success(result);
    }

    /**
     * 查询水质历史数据
     */
    @ApiOperation("查询水质历史数据")
    @GetMapping("/history/{areaId}")
    public Result<List<WaterQualityData>> queryHistoryData(
            @PathVariable String areaId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        List<WaterQualityData> result = environmentMonitoringService.queryHistoryData(areaId, startTime, endTime);
        return Result.success(result);
    }

    /**
     * 水质异常预警
     */
    @ApiOperation("水质异常预警")
    @GetMapping("/anomaly-warn")
    public Result<List<WaterQualityData>> waterQualityAnomalyWarn() {
        List<WaterQualityData> result = environmentMonitoringService.waterQualityAnomalyWarn();
        return Result.success(result);
    }

    /**
     * 获取溶解氧分层数据
     */
    @ApiOperation("获取溶解氧分层数据")
    @GetMapping("/dissolved-oxygen-stratification/{areaId}")
    public Result<List<WaterQualityData>> getDissolvedOxygenStratification(@PathVariable String areaId) {
        List<WaterQualityData> result = environmentMonitoringService.getDissolvedOxygenStratification(areaId);
        return Result.success(result);
    }

    /**
     * 预测pH值趋势
     */
    @ApiOperation("预测pH值趋势")
    @GetMapping("/predict-ph-trend/{areaId}")
    public Result<List<java.util.Map<String, Object>>> predictPhTrend(
            @PathVariable String areaId,
            @RequestParam(defaultValue = "7") int days) {
        List<java.util.Map<String, Object>> result = environmentMonitoringService.predictPhTrend(areaId, days);
        return Result.success(result);
    }

    /**
     * 预测盐度趋势
     */
    @ApiOperation("预测盐度趋势")
    @GetMapping("/predict-salinity-trend/{areaId}")
    public Result<List<java.util.Map<String, Object>>> predictSalinityTrend(
            @PathVariable String areaId,
            @RequestParam(defaultValue = "7") int days) {
        List<java.util.Map<String, Object>> result = environmentMonitoringService.predictSalinityTrend(areaId, days);
        return Result.success(result);
    }

    /**
     * 获取浮游生物含量监测数据
     */
    @ApiOperation("获取浮游生物含量监测数据")
    @GetMapping("/plankton-content/{areaId}")
    public Result<List<WaterQualityData>> getPlanktonContentData(
            @PathVariable String areaId,
            @RequestParam java.time.LocalDateTime startTime,
            @RequestParam java.time.LocalDateTime endTime) {
        List<WaterQualityData> result = environmentMonitoringService.getPlanktonContentData(areaId, startTime, endTime);
        return Result.success(result);
    }

    /**
     * 获取气象数据
     */
    @ApiOperation("获取气象数据")
    @GetMapping("/meteorological-data/{areaId}")
    public Result<java.util.Map<String, Object>> getMeteorologicalData(@PathVariable String areaId) {
        java.util.Map<String, Object> result = environmentMonitoringService.getMeteorologicalData(areaId);
        return Result.success(result);
    }

    /**
     * 批量保存水质监测数据
     */
    @ApiOperation("批量保存水质监测数据")
    @PostMapping("/batch-save")
    public Result<Boolean> batchSaveWaterQualityData(@RequestBody java.util.List<WaterQualityData> dataList) {
        Boolean result = environmentMonitoringService.batchSaveWaterQualityData(dataList);
        return Result.success(result);
    }

    /**
     * 获取水质参数统计信息
     */
    @ApiOperation("获取水质参数统计信息")
    @GetMapping("/statistics/{areaId}")
    public Result<java.util.Map<String, Object>> getWaterQualityStatistics(
            @PathVariable String areaId,
            @RequestParam java.time.LocalDateTime startTime,
            @RequestParam java.time.LocalDateTime endTime) {
        java.util.Map<String, Object> result = environmentMonitoringService.getWaterQualityStatistics(areaId, startTime, endTime);
        return Result.success(result);
    }
}
