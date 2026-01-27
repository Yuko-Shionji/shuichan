package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.BreedDensityStandard;
import com.fjnd.aquaculture.marine.supervision.service.BreedDensityStandardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 养殖品种密度标准控制器
 */
@Api(tags = "养殖品种密度标准管理")
@RestController
@RequestMapping("/breed-density-standard")
public class BreedDensityStandardController {

    @Autowired
    private BreedDensityStandardService breedDensityStandardService;

    /**
     * 获取所有养殖品种密度标准
     */
    @ApiOperation("获取所有养殖品种密度标准")
    @GetMapping
    public Result<List<BreedDensityStandard>> getAllStandards() {
        List<BreedDensityStandard> standards = breedDensityStandardService.getAllStandards();
        return Result.success(standards);
    }

    /**
     * 根据ID获取养殖品种密度标准
     */
    @ApiOperation("根据ID获取养殖品种密度标准")
    @ApiImplicitParam(name = "id", value = "养殖品种密度标准ID", required = true, dataType = "Long", paramType = "path")
    @GetMapping("/{id}")
    public Result<BreedDensityStandard> getStandardById(@PathVariable Long id) {
        BreedDensityStandard standard = breedDensityStandardService.getStandardById(id);
        if (standard != null) {
            return Result.success(standard);
        } else {
            return Result.fail("未找到该养殖品种密度标准");
        }
    }

    /**
     * 根据养殖品种和生长阶段获取密度标准
     */
    @ApiOperation("根据养殖品种和生长阶段获取密度标准")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "breedType", value = "养殖品种", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "growthStage", value = "生长阶段（1：幼苗，2：成长期，3：成熟期）", required = true, dataType = "Integer", paramType = "query")
    })
    @GetMapping("/by-breed-stage")
    public Result<BreedDensityStandard> getStandardByBreedAndStage(@RequestParam String breedType, @RequestParam Integer growthStage) {
        BreedDensityStandard standard = breedDensityStandardService.getStandardByBreedAndStage(breedType, growthStage);
        if (standard != null) {
            return Result.success(standard);
        } else {
            return Result.fail("未找到该养殖品种和生长阶段的密度标准");
        }
    }

    /**
     * 添加养殖品种密度标准
     */
    @ApiOperation("添加养殖品种密度标准")
    @PostMapping
    public Result<Boolean> addStandard(@RequestBody BreedDensityStandard standard) {
        boolean result = breedDensityStandardService.addStandard(standard);
        if (result) {
            return Result.success(true);
        } else {
            return Result.fail("添加失败，该养殖品种和生长阶段的密度标准已存在");
        }
    }

    /**
     * 更新养殖品种密度标准
     */
    @ApiOperation("更新养殖品种密度标准")
    @PutMapping
    public Result<Boolean> updateStandard(@RequestBody BreedDensityStandard standard) {
        boolean result = breedDensityStandardService.updateStandard(standard);
        if (result) {
            return Result.success(true);
        } else {
            return Result.fail("更新失败，该养殖品种和生长阶段的密度标准已存在");
        }
    }

    /**
     * 删除养殖品种密度标准
     */
    @ApiOperation("删除养殖品种密度标准")
    @ApiImplicitParam(name = "id", value = "养殖品种密度标准ID", required = true, dataType = "Long", paramType = "path")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStandard(@PathVariable Long id) {
        boolean result = breedDensityStandardService.deleteStandard(id);
        if (result) {
            return Result.success(true);
        } else {
            return Result.fail("删除失败");
        }
    }

    /**
     * 批量删除养殖品种密度标准
     */
    @ApiOperation("批量删除养殖品种密度标准")
    @ApiImplicitParam(name = "ids", value = "养殖品种密度标准ID列表", required = true, dataType = "List<Long>", paramType = "body")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDeleteStandards(@RequestBody List<Long> ids) {
        boolean result = breedDensityStandardService.batchDeleteStandards(ids);
        if (result) {
            return Result.success(true);
        } else {
            return Result.fail("批量删除失败");
        }
    }

    /**
     * 启用/禁用养殖品种密度标准
     */
    @ApiOperation("启用/禁用养殖品种密度标准")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "养殖品种密度标准ID", required = true, dataType = "Long", paramType = "path"),
            @ApiImplicitParam(name = "status", value = "状态（0：禁用，1：启用）", required = true, dataType = "Integer", paramType = "query")
    })
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStandardStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = breedDensityStandardService.updateStandardStatus(id, status);
        if (result) {
            return Result.success(true);
        } else {
            return Result.fail("状态更新失败");
        }
    }

    /**
     * 获取养殖品种密度标准统计信息
     */
    @ApiOperation("获取养殖品种密度标准统计信息")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStandardStatistics() {
        Map<String, Object> statistics = breedDensityStandardService.getStandardStatistics();
        return Result.success(statistics);
    }

    /**
     * 根据条件查询养殖品种密度标准
     */
    @ApiOperation("根据条件查询养殖品种密度标准")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "breedType", value = "养殖品种", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "growthStage", value = "生长阶段（1：幼苗，2：成长期，3：成熟期）", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "status", value = "状态（0：禁用，1：启用）", required = false, dataType = "Integer", paramType = "query")
    })
    @GetMapping("/query")
    public Result<List<BreedDensityStandard>> queryStandards(
            @RequestParam(required = false) String breedType,
            @RequestParam(required = false) Integer growthStage,
            @RequestParam(required = false) Integer status) {
        List<BreedDensityStandard> standards = breedDensityStandardService.queryStandards(breedType, growthStage, status);
        return Result.success(standards);
    }
}