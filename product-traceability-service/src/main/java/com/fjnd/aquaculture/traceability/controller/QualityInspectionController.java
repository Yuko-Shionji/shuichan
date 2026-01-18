package com.fjnd.aquaculture.traceability.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.traceability.entity.QualityInspection;
import com.fjnd.aquaculture.traceability.service.QualityInspectionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质量检测管理Controller
 */
@Api(tags = "质量检测管理")
@RestController
@RequestMapping("/api/traceability/quality-inspection")
public class QualityInspectionController {

    @Autowired
    private QualityInspectionService qualityInspectionService;

    /**
     * 根据产品溯源ID查询质量检测记录
     */
    @ApiOperation("根据产品溯源ID查询质量检测记录")
    @GetMapping("/by-traceability/{traceabilityId}")
    public Result<List<QualityInspection>> getByTraceabilityId(@PathVariable Long traceabilityId) {
        List<QualityInspection> inspectionList = qualityInspectionService.getByTraceabilityId(traceabilityId);
        return Result.success(inspectionList);
    }

    /**
     * 根据批次号查询质量检测记录
     */
    @ApiOperation("根据批次号查询质量检测记录")
    @GetMapping("/by-batch/{batchNumber}")
    public Result<List<QualityInspection>> getByBatchNumber(@PathVariable String batchNumber) {
        List<QualityInspection> inspectionList = qualityInspectionService.getByBatchNumber(batchNumber);
        return Result.success(inspectionList);
    }

    /**
     * 创建质量检测记录
     */
    @ApiOperation("创建质量检测记录")
    @PostMapping
    public Result<QualityInspection> createInspection(@RequestBody QualityInspection inspection) {
        QualityInspection result = qualityInspectionService.createInspection(inspection);
        return Result.success(result);
    }

    /**
     * 更新质量检测记录
     */
    @ApiOperation("更新质量检测记录")
    @PutMapping("/{id}")
    public Result<Boolean> updateInspection(@PathVariable Long id, @RequestBody QualityInspection inspection) {
        inspection.setId(id);
        Boolean result = qualityInspectionService.updateInspection(inspection);
        return Result.success(result);
    }

    /**
     * 删除质量检测记录
     */
    @ApiOperation("删除质量检测记录")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteInspection(@PathVariable Long id) {
        Boolean result = qualityInspectionService.deleteInspection(id);
        return Result.success(result);
    }

    /**
     * 批量导入质量检测记录
     */
    @ApiOperation("批量导入质量检测记录")
    @PostMapping("/batch-import")
    public Result<Boolean> batchImportInspections(@RequestBody List<QualityInspection> inspectionList) {
        Boolean result = qualityInspectionService.batchImportInspections(inspectionList);
        return Result.success(result);
    }
}
