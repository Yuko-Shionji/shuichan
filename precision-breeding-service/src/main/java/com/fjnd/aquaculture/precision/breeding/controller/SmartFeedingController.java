package com.fjnd.aquaculture.precision.breeding.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.precision.breeding.service.SmartFeedingService;
import com.fjnd.aquaculture.precision.breeding.entity.vo.SmartFeedingVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 智能投喂Controller
 */
@Api(tags = "智能投喂")
@RestController
@RequestMapping("/api/precision-breeding/smart-feeding")
public class SmartFeedingController {

    @Autowired
    private SmartFeedingService smartFeedingService;

    /**
     * 计算智能投喂策略
     */
    @ApiOperation("计算智能投喂策略")
    @PostMapping("/calculate-strategy")
    public Result<Map<String, Object>> calculateFeedingStrategy(@RequestBody Map<String, Object> request) {
        String areaId = (String) request.get("areaId");
        Map<String, Double> waterQualityData = (Map<String, Double>) request.get("waterQualityData");
        Map<String, Object> fishGrowthData = (Map<String, Object>) request.get("fishGrowthData");
        
        Map<String, Object> result = smartFeedingService.calculateFeedingStrategy(areaId, waterQualityData, fishGrowthData);
        return Result.success(result);
    }

    /**
     * 执行智能投喂
     */
    @ApiOperation("执行智能投喂")
    @PostMapping("/execute")
    public Result<Long> executeSmartFeeding(@RequestBody Map<String, Object> request) {
        String areaId = (String) request.get("areaId");
        Double feedingAmount = (Double) request.get("feedingAmount");
        Integer feedingFrequency = (Integer) request.get("feedingFrequency");
        
        Long feedingId = smartFeedingService.executeSmartFeeding(areaId, feedingAmount, feedingFrequency);
        return Result.success(feedingId);
    }

    /**
     * 获取养殖区域的投喂记录
     */
    @ApiOperation("获取养殖区域的投喂记录")
    @GetMapping("/records")
    public Result<List<SmartFeedingVO>> getFeedingRecords(
            @RequestParam(required = false) String areaId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        List<SmartFeedingVO> records = smartFeedingService.getFeedingRecords(areaId, pageNum, pageSize);
        return Result.success(records);
    }

    /**
     * 调整投喂策略
     */
    @ApiOperation("调整投喂策略")
    @PutMapping("/{feedingId}/adjust")
    public Result<Boolean> adjustFeedingStrategy(@PathVariable Long feedingId, @RequestBody Map<String, Object> request) {
        Double feedingAmount = (Double) request.get("feedingAmount");
        Integer feedingFrequency = (Integer) request.get("feedingFrequency");
        
        Boolean success = smartFeedingService.adjustFeedingStrategy(feedingId, feedingAmount, feedingFrequency);
        return Result.success(success);
    }

    /**
     * 获取投喂效果分析
     */
    @ApiOperation("获取投喂效果分析")
    @GetMapping("/analysis")
    public Result<Map<String, Object>> getFeedingAnalysis(
            @RequestParam(required = false) String areaId,
            @RequestParam(defaultValue = "7") Integer days) {
        
        Map<String, Object> analysis = smartFeedingService.getFeedingAnalysis(areaId, days);
        return Result.success(analysis);
    }
}
