package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingBreed;
import com.fjnd.aquaculture.marine.supervision.service.BreedingBreedService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 养殖品种控制器
 */
@Api(tags = "养殖品种管理")
@RestController
@RequestMapping("/breeding-breed")
public class BreedingBreedController {

    @Autowired
    private BreedingBreedService breedingBreedService;

    /**
     * 获取所有养殖品种
     */
    @ApiOperation("获取所有养殖品种")
    @GetMapping
    public Result<List<BreedingBreed>> getAllBreeds() {
        List<BreedingBreed> breedList = breedingBreedService.getAllBreeds();
        return Result.success("获取成功", breedList);
    }

    /**
     * 根据ID获取养殖品种
     */
    @ApiOperation("根据ID获取养殖品种")
    @ApiImplicitParam(name = "id", value = "品种ID", required = true, dataType = "Long", paramType = "path")
    @GetMapping("/{id}")
    public Result<BreedingBreed> getBreedById(@PathVariable Long id) {
        BreedingBreed breed = breedingBreedService.getBreedById(id);
        if (breed != null) {
            return Result.success("获取成功", breed);
        } else {
            return Result.fail("品种不存在");
        }
    }

    /**
     * 根据编码获取养殖品种
     */
    @ApiOperation("根据编码获取养殖品种")
    @ApiImplicitParam(name = "breedCode", value = "品种编码", required = true, dataType = "String", paramType = "query")
    @GetMapping("/by-code")
    public Result<BreedingBreed> getBreedByCode(@RequestParam String breedCode) {
        BreedingBreed breed = breedingBreedService.getBreedByCode(breedCode);
        if (breed != null) {
            return Result.success("获取成功", breed);
        } else {
            return Result.fail("品种不存在");
        }
    }

    /**
     * 根据名称获取养殖品种
     */
    @ApiOperation("根据名称获取养殖品种")
    @ApiImplicitParam(name = "breedName", value = "品种名称", required = true, dataType = "String", paramType = "query")
    @GetMapping("/by-name")
    public Result<BreedingBreed> getBreedByName(@RequestParam String breedName) {
        BreedingBreed breed = breedingBreedService.getBreedByName(breedName);
        if (breed != null) {
            return Result.success("获取成功", breed);
        } else {
            return Result.fail("品种不存在");
        }
    }

    /**
     * 添加养殖品种
     */
    @ApiOperation("添加养殖品种")
    @PostMapping
    public Result<Boolean> addBreed(@RequestBody BreedingBreed breed) {
        try {
            boolean result = breedingBreedService.addBreed(breed);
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
     * 更新养殖品种
     */
    @ApiOperation("更新养殖品种")
    @ApiImplicitParam(name = "id", value = "品种ID", required = true, dataType = "Long", paramType = "path")
    @PutMapping("/{id}")
    public Result<Boolean> updateBreed(@PathVariable Long id, @RequestBody BreedingBreed breed) {
        breed.setId(id);
        try {
            boolean result = breedingBreedService.updateBreed(breed);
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
     * 删除养殖品种
     */
    @ApiOperation("删除养殖品种")
    @ApiImplicitParam(name = "id", value = "品种ID", required = true, dataType = "Long", paramType = "path")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteBreed(@PathVariable Long id) {
        boolean result = breedingBreedService.deleteBreed(id);
        if (result) {
            return Result.success("删除成功", true);
        } else {
            return Result.fail("删除失败");
        }
    }

    /**
     * 批量删除养殖品种
     */
    @ApiOperation("批量删除养殖品种")
    @ApiImplicitParam(name = "ids", value = "品种ID列表", required = true, dataType = "List<Long>", paramType = "body")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDeleteBreeds(@RequestBody List<Long> ids) {
        boolean result = breedingBreedService.batchDeleteBreeds(ids);
        if (result) {
            return Result.success("批量删除成功", true);
        } else {
            return Result.fail("批量删除失败");
        }
    }

    /**
     * 启用/禁用养殖品种
     */
    @ApiOperation("启用/禁用养殖品种")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "品种ID", required = true, dataType = "Long", paramType = "path"),
            @ApiImplicitParam(name = "status", value = "状态（0：禁用，1：启用）", required = true, dataType = "Integer", paramType = "query")
    })
    @PutMapping("/{id}/status")
    public Result<Boolean> updateBreedStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = breedingBreedService.updateBreedStatus(id, status);
        if (result) {
            return Result.success("状态更新成功", true);
        } else {
            return Result.fail("状态更新失败");
        }
    }
}