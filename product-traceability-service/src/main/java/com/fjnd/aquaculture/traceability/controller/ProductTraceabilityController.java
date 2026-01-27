package com.fjnd.aquaculture.traceability.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.traceability.entity.ProductTraceability;
import com.fjnd.aquaculture.traceability.service.ProductTraceabilityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品溯源管理Controller
 */
@Api(tags = "产品溯源管理")
@RestController
@RequestMapping("/api/traceability/product-traceability")
public class ProductTraceabilityController {

    @Autowired
    private ProductTraceabilityService productTraceabilityService;

    /**
     * 根据溯源码查询产品溯源信息
     */
    @ApiOperation("根据溯源码查询产品溯源信息")
    @GetMapping("/by-code/{traceabilityCode}")
    public Result<ProductTraceability> getByTraceabilityCode(@PathVariable String traceabilityCode) {
        ProductTraceability traceability = productTraceabilityService.getByTraceabilityCode(traceabilityCode);
        return Result.success(traceability);
    }

    /**
     * 根据批次号查询产品溯源信息
     */
    @ApiOperation("根据批次号查询产品溯源信息")
    @GetMapping("/by-batch/{batchNumber}")
    public Result<ProductTraceability> getByBatchNumber(@PathVariable String batchNumber) {
        ProductTraceability traceability = productTraceabilityService.getByBatchNumber(batchNumber);
        return Result.success(traceability);
    }

    /**
     * 查询养殖基地的所有产品溯源信息
     */
    @ApiOperation("查询养殖基地的所有产品溯源信息")
    @GetMapping("/by-farm/{farmId}")
    public Result<List<ProductTraceability>> getByFarmId(@PathVariable Long farmId) {
        List<ProductTraceability> traceabilityList = productTraceabilityService.getByFarmId(farmId);
        return Result.success(traceabilityList);
    }

    /**
     * 更新产品溯源状态
     */
    @ApiOperation("更新产品溯源状态")
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Boolean result = productTraceabilityService.updateStatus(id, status);
        return Result.success(result);
    }

    /**
     * 创建产品溯源信息
     */
    @ApiOperation("创建产品溯源信息")
    @PostMapping
    public Result<ProductTraceability> createTraceability(@RequestBody ProductTraceability traceability) {
        ProductTraceability result = productTraceabilityService.createTraceability(traceability);
        return Result.success(result);
    }

    /**
     * 更新产品溯源物流信息
     */
    @ApiOperation("更新产品溯源物流信息")
    @PutMapping("/{id}/logistics")
    public Result<Boolean> updateLogisticsInfo(@PathVariable Long id, @RequestBody String logisticsInfo) {
        Boolean result = productTraceabilityService.updateLogisticsInfo(id, logisticsInfo);
        return Result.success(result);
    }

    /**
     * 生成溯源码
     */
    @ApiOperation("生成溯源码")
    @PostMapping("/generate-code")
    public Result<String> generateTraceabilityCode(@RequestBody ProductTraceability traceability) {
        String traceabilityCode = productTraceabilityService.generateTraceabilityCode(traceability);
        return Result.success(traceabilityCode);
    }
}
