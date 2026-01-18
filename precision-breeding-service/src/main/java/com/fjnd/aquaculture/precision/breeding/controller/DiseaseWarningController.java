package com.fjnd.aquaculture.precision.breeding.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.precision.breeding.entity.DiseaseWarning;
import com.fjnd.aquaculture.precision.breeding.service.DiseaseWarningService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 病害预警Controller
 */
@Api(tags = "病害预警")
@RestController
@RequestMapping("/api/precision-breeding/disease-warning")
public class DiseaseWarningController {

    @Autowired
    private DiseaseWarningService diseaseWarningService;

    /**
     * 病害图像诊断
     */
    @ApiOperation("病害图像诊断")
    @PostMapping("/image-diagnosis")
    public Result<DiseaseWarning> imageDiagnosis(@RequestBody Map<String, String> request) {
        String imageUrl = request.get("imageUrl");
        String areaId = request.get("areaId");
        DiseaseWarning result = diseaseWarningService.imageDiagnosis(imageUrl, areaId);
        return Result.success(result);
    }

    /**
     * 智能处方生成
     */
    @ApiOperation("智能处方生成")
    @PostMapping("/smart-prescription")
    public Result<String> generateSmartPrescription(@RequestBody Map<String, String> request) {
        String diseaseType = request.get("diseaseType");
        String areaId = request.get("areaId");
        String result = diseaseWarningService.generateSmartPrescription(diseaseType, areaId);
        return Result.success(result);
    }

    /**
     * 病害预测预警
     */
    @ApiOperation("病害预测预警")
    @GetMapping("/predict/{areaId}")
    public Result<List<DiseaseWarning>> predictDisease(@PathVariable String areaId) {
        List<DiseaseWarning> result = diseaseWarningService.predictDisease(areaId);
        return Result.success(result);
    }

    /**
     * 查询病害预警历史
     */
    @ApiOperation("查询病害预警历史")
    @GetMapping("/history/{areaId}")
    public Result<List<DiseaseWarning>> queryHistoryWarnings(
            @PathVariable String areaId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        List<DiseaseWarning> result = diseaseWarningService.queryHistoryWarnings(areaId, startTime, endTime);
        return Result.success(result);
    }

    /**
     * 更新病害预警处理状态
     */
    @ApiOperation("更新病害预警处理状态")
    @PutMapping("/{id}/handle-status")
    public Result<Boolean> updateHandleStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Integer handleStatus = (Integer) request.get("handleStatus");
        String handleResult = (String) request.getOrDefault("handleResult", "");
        String handler = (String) request.getOrDefault("handler", "");
        
        boolean result = diseaseWarningService.updateWarningHandleStatus(id, handleStatus, handleResult, handler);
        return Result.success(result);
    }

    /**
     * 获取养殖水体病害因子数据
     */
    @ApiOperation("获取养殖水体病害因子数据")
    @GetMapping("/disease-factors/{areaId}")
    public Result<Map<String, Object>> getDiseaseFactors(@PathVariable String areaId) {
        Map<String, Object> result = diseaseWarningService.getDiseaseFactors(areaId);
        return Result.success(result);
    }

    /**
     * 病害分型识别
     */
    @ApiOperation("病害分型识别")
    @PostMapping("/identify-disease-type")
    public Result<Map<String, Object>> identifyDiseaseType(@RequestBody Map<String, Object> featureData) {
        Map<String, Object> result = diseaseWarningService.identifyDiseaseType(featureData);
        return Result.success(result);
    }

    /**
     * 获取历史病例
     */
    @ApiOperation("获取历史病例")
    @GetMapping("/historical-cases/{diseaseType}")
    public Result<List<Map<String, Object>>> getHistoricalCases(@PathVariable String diseaseType) {
        List<Map<String, Object>> result = diseaseWarningService.getHistoricalCases(diseaseType);
        return Result.success(result);
    }

    /**
     * 获取防治建议
     */
    @ApiOperation("获取防治建议")
    @GetMapping("/prevention-suggestions/{diseaseType}")
    public Result<Map<String, Object>> getPreventionSuggestions(@PathVariable String diseaseType) {
        Map<String, Object> result = diseaseWarningService.getPreventionSuggestions(diseaseType);
        return Result.success(result);
    }

    /**
     * 上传病害样本
     */
    @ApiOperation("上传病害样本")
    @PostMapping("/upload-sample")
    public Result<Map<String, Object>> uploadDiseaseSample(@RequestBody Map<String, Object> sampleData) {
        Map<String, Object> result = diseaseWarningService.uploadDiseaseSample(sampleData);
        return Result.success(result);
    }

    /**
     * 获取病害统计信息
     */
    @ApiOperation("获取病害统计信息")
    @GetMapping("/statistics/{areaId}")
    public Result<Map<String, Object>> getDiseaseStatistics(
            @PathVariable String areaId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        Map<String, Object> result = diseaseWarningService.getDiseaseStatistics(areaId, startTime, endTime);
        return Result.success(result);
    }
}
