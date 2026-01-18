package com.fjnd.aquaculture.traceability.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.fjnd.aquaculture.traceability.service.ProductGradeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品分级管理Controller
 */
@Api(tags = "产品分级管理")
@RestController
@RequestMapping("/api/traceability/product-grade")
public class ProductGradeController {

    @Autowired
    private ProductGradeService productGradeService;

    /**
     * 根据产品溯源ID查询产品分级记录
     */
    @ApiOperation("根据产品溯源ID查询产品分级记录")
    @GetMapping("/by-traceability/{traceabilityId}")
    public Result<List<ProductGrade>> getByTraceabilityId(@PathVariable Long traceabilityId) {
        List<ProductGrade> gradeList = productGradeService.getByTraceabilityId(traceabilityId);
        return Result.success(gradeList);
    }

    /**
     * 根据批次号查询产品分级记录
     */
    @ApiOperation("根据批次号查询产品分级记录")
    @GetMapping("/by-batch/{batchNumber}")
    public Result<List<ProductGrade>> getByBatchNumber(@PathVariable String batchNumber) {
        List<ProductGrade> gradeList = productGradeService.getByBatchNumber(batchNumber);
        return Result.success(gradeList);
    }

    /**
     * 根据等级查询产品分级记录
     */
    @ApiOperation("根据等级查询产品分级记录")
    @GetMapping("/by-grade/{gradeLevel}")
    public Result<List<ProductGrade>> getByGradeLevel(@PathVariable String gradeLevel) {
        List<ProductGrade> gradeList = productGradeService.getByGradeLevel(gradeLevel);
        return Result.success(gradeList);
    }

    /**
     * 创建产品分级记录
     */
    @ApiOperation("创建产品分级记录")
    @PostMapping
    public Result<ProductGrade> createGrade(@RequestBody ProductGrade grade) {
        ProductGrade result = productGradeService.createGrade(grade);
        return Result.success(result);
    }

    /**
     * 更新产品分级记录
     */
    @ApiOperation("更新产品分级记录")
    @PutMapping("/{id}")
    public Result<Boolean> updateGrade(@PathVariable Long id, @RequestBody ProductGrade grade) {
        grade.setId(id);
        Boolean result = productGradeService.updateGrade(grade);
        return Result.success(result);
    }

    /**
     * 批量生成产品分级记录
     */
    @ApiOperation("批量生成产品分级记录")
    @PostMapping("/batch-generate")
    public Result<List<ProductGrade>> batchGenerateGrades(@RequestBody List<ProductGrade> gradeList) {
        List<ProductGrade> result = productGradeService.batchGenerateGrades(gradeList);
        return Result.success(result);
    }
}
