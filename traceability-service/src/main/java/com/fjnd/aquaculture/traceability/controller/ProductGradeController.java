package com.fjnd.aquaculture.traceability.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.fjnd.aquaculture.traceability.service.ProductGradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 产品分级管理Controller
 */
@RestController
@RequestMapping("/api/traceability/product-grade")
public class ProductGradeController {

    @Autowired
    private ProductGradeService productGradeService;

    /**
     * 查询产品分级记录列表
     */
    @GetMapping("/list")
    public Result<Page<ProductGrade>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String productId,
                                          @RequestParam(required = false) String traceabilityCode,
                                          @RequestParam(required = false) Integer gradeLevel,
                                          @RequestParam(required = false) Integer status) {
        
        Page<ProductGrade> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<ProductGrade> queryWrapper = new LambdaQueryWrapper<>();
        if (productId != null) {
            queryWrapper.eq(ProductGrade::getProductId, productId);
        }
        if (traceabilityCode != null) {
            queryWrapper.eq(ProductGrade::getTraceabilityCode, traceabilityCode);
        }
        if (gradeLevel != null) {
            queryWrapper.eq(ProductGrade::getProductGrade, gradeLevel);
        }
        
        Page<ProductGrade> result = productGradeService.page(page, queryWrapper);
        return Result.success(result);
    }

    /**
     * 查询产品分级详情
     */
    @GetMapping("/detail")
    public Result<ProductGrade> detail(@RequestParam Long id) {
        ProductGrade productGrade = productGradeService.getById(id);
        return Result.success(productGrade);
    }

    /**
     * 创建产品分级记录
     */
    @PostMapping("/create")
    public Result<Boolean> create(@RequestBody ProductGrade productGrade) {
        Boolean success = productGradeService.recordProductGrade(productGrade);
        return Result.success(success);
    }

    /**
     * 更新产品分级记录
     */
    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody ProductGrade productGrade) {
        Boolean success = productGradeService.updateById(productGrade);
        return Result.success(success);
    }

    /**
     * 生成溯源码
     */
    @PostMapping("/generate-trace-code")
    public Result<String> generateTraceCode(@RequestBody Map<String, String> params) {
        String productId = params.get("productId");
        String areaId = params.get("areaId");
        String traceabilityCode = productGradeService.generateTraceabilityCode(productId, areaId);
        return Result.success(traceabilityCode);
    }

    /**
     * 查询全流程溯源信息
     */
    @GetMapping("/query-full-traceability")
    public Result<Map<String, Object>> queryFullTraceability(@RequestParam String traceabilityCode) {
        Map<String, Object> traceData = productGradeService.queryFullTraceability(traceabilityCode);
        return Result.success(traceData);
    }

    /**
     * 根据产品ID查询产品分级信息
     */
    @GetMapping("/by-product/{productId}")
    public Result<ProductGrade> getByProductId(@PathVariable String productId) {
        ProductGrade productGrade = productGradeService.queryByProductId(productId);
        return Result.success(productGrade);
    }

    /**
     * 根据溯源码查询产品信息
     */
    @GetMapping("/by-trace/{traceabilityCode}")
    public Result<ProductGrade> getByTraceabilityCode(@PathVariable String traceabilityCode) {
        ProductGrade productGrade = productGradeService.queryByTraceabilityCode(traceabilityCode);
        return Result.success(productGrade);
    }
}
