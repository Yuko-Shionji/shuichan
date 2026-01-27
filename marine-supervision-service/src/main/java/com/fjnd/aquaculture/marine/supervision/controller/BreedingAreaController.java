package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.service.BreedingAreaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 养殖区域控制器
 */
@Api(tags = "养殖区域管理")
@RestController
@RequestMapping("/breeding-area")
public class BreedingAreaController {

    @Autowired
    private BreedingAreaService breedingAreaService;

    /**
     * 获取所有养殖区域
     */
    @ApiOperation("获取所有养殖区域")
    @GetMapping
    public Result<List<BreedingArea>> getAllAreas() {
        List<BreedingArea> areaList = breedingAreaService.getAllAreas();
        return Result.success("获取成功", areaList);
    }

    /**
     * 根据ID获取养殖区域
     */
    @ApiOperation("根据ID获取养殖区域")
    @ApiImplicitParam(name = "id", value = "区域ID", required = true, dataType = "Long", paramType = "path")
    @GetMapping("/{id}")
    public Result<BreedingArea> getAreaById(@PathVariable Long id) {
        BreedingArea area = breedingAreaService.getAreaById(id);
        if (area != null) {
            return Result.success("获取成功", area);
        } else {
            return Result.fail("区域不存在");
        }
    }

    /**
     * 根据编码获取养殖区域
     */
    @ApiOperation("根据编码获取养殖区域")
    @ApiImplicitParam(name = "areaCode", value = "区域编码", required = true, dataType = "String", paramType = "query")
    @GetMapping("/by-code")
    public Result<BreedingArea> getAreaByCode(@RequestParam String areaCode) {
        BreedingArea area = breedingAreaService.getAreaByCode(areaCode);
        if (area != null) {
            return Result.success("获取成功", area);
        } else {
            return Result.fail("区域不存在");
        }
    }

    /**
     * 根据名称获取养殖区域
     */
    @ApiOperation("根据名称获取养殖区域")
    @ApiImplicitParam(name = "areaName", value = "区域名称", required = true, dataType = "String", paramType = "query")
    @GetMapping("/by-name")
    public Result<BreedingArea> getAreaByName(@RequestParam String areaName) {
        BreedingArea area = breedingAreaService.getAreaByName(areaName);
        if (area != null) {
            return Result.success("获取成功", area);
        } else {
            return Result.fail("区域不存在");
        }
    }

    /**
     * 添加养殖区域
     */
    @ApiOperation("添加养殖区域")
    @PostMapping
    public Result<Boolean> addArea(@RequestBody BreedingArea area) {
        try {
            boolean result = breedingAreaService.addArea(area);
            if (result) {
                return Result.success("添加成功", true);
            } else {
                return Result.fail("添加失败");
            }
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 更新养殖区域
     */
    @ApiOperation("更新养殖区域")
    @ApiImplicitParam(name = "id", value = "区域ID", required = true, dataType = "Long", paramType = "path")
    @PutMapping("/{id}")
    public Result<Boolean> updateArea(@PathVariable Long id, @RequestBody BreedingArea area) {
        area.setId(id);
        try {
            boolean result = breedingAreaService.updateArea(area);
            if (result) {
                return Result.success("更新成功", true);
            } else {
                return Result.fail("更新失败");
            }
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 删除养殖区域
     */
    @ApiOperation("删除养殖区域")
    @ApiImplicitParam(name = "id", value = "区域ID", required = true, dataType = "Long", paramType = "path")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteArea(@PathVariable Long id) {
        boolean result = breedingAreaService.deleteArea(id);
        if (result) {
            return Result.success("删除成功", true);
        } else {
            return Result.fail("删除失败");
        }
    }

    /**
     * 批量删除养殖区域
     */
    @ApiOperation("批量删除养殖区域")
    @ApiImplicitParam(name = "ids", value = "区域ID列表", required = true, dataType = "List<Long>", paramType = "body")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDeleteAreas(@RequestBody List<Long> ids) {
        boolean result = breedingAreaService.batchDeleteAreas(ids);
        if (result) {
            return Result.success("批量删除成功", true);
        } else {
            return Result.fail("批量删除失败");
        }
    }

    /**
     * 启用/禁用养殖区域
     */
    @ApiOperation("启用/禁用养殖区域")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "区域ID", required = true, dataType = "Long", paramType = "path"),
            @ApiImplicitParam(name = "status", value = "状态（0：禁用，1：启用）", required = true, dataType = "Integer", paramType = "query")
    })
    @PutMapping("/{id}/status")
    public Result<Boolean> updateAreaStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = breedingAreaService.updateAreaStatus(id, status);
        if (result) {
            return Result.success("状态更新成功", true);
        } else {
            return Result.fail("状态更新失败");
        }
    }
}