package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.marine.supervision.entity.ProhibitedArea;
import com.fjnd.aquaculture.marine.supervision.service.IProhibitedAreaService;
import com.fjnd.aquaculture.common.entity.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 禁养区控制器
 */
@RestController
@RequestMapping("/api/marine-supervision/prohibited-area")
public class ProhibitedAreaController {

    @Autowired
    private IProhibitedAreaService prohibitedAreaService;

    /**
     * 获取所有禁养区列表
     * @return 禁养区列表
     */
    @GetMapping("/list")
    public Result<List<ProhibitedArea>> getAllProhibitedAreas() {
        List<ProhibitedArea> areas = prohibitedAreaService.getAllProhibitedAreas();
        return Result.success(areas);
    }

    /**
     * 根据ID获取禁养区详情
     * @param id 禁养区ID
     * @return 禁养区详情
     */
    @GetMapping("/detail/{id}")
    public Result<ProhibitedArea> getProhibitedAreaById(@PathVariable Long id) {
        ProhibitedArea area = prohibitedAreaService.getProhibitedAreaById(id);
        if (area != null) {
            return Result.success(area);
        } else {
            return Result.fail("禁养区不存在");
        }
    }

    /**
     * 根据类型获取禁养区列表
     * @param areaType 禁养区类型
     * @return 禁养区列表
     */
    @GetMapping("/list/type/{areaType}")
    public Result<List<ProhibitedArea>> getProhibitedAreasByType(@PathVariable Integer areaType) {
        List<ProhibitedArea> areas = prohibitedAreaService.getProhibitedAreasByType(areaType);
        return Result.success(areas);
    }

    /**
     * 根据状态获取禁养区列表
     * @param status 禁养区状态
     * @return 禁养区列表
     */
    @GetMapping("/list/status/{status}")
    public Result<List<ProhibitedArea>> getProhibitedAreasByStatus(@PathVariable Integer status) {
        List<ProhibitedArea> areas = prohibitedAreaService.getProhibitedAreasByStatus(status);
        return Result.success(areas);
    }

    /**
     * 根据行政区划获取禁养区列表
     * @param administrativeDivision 行政区划
     * @return 禁养区列表
     */
    @GetMapping("/list/division/{administrativeDivision}")
    public Result<List<ProhibitedArea>> getProhibitedAreasByDivision(@PathVariable String administrativeDivision) {
        List<ProhibitedArea> areas = prohibitedAreaService.getProhibitedAreasByAdministrativeDivision(administrativeDivision);
        return Result.success(areas);
    }

    /**
     * 添加禁养区
     * @param area 禁养区信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Boolean> addProhibitedArea(@RequestBody ProhibitedArea area) {
        boolean result = prohibitedAreaService.addProhibitedArea(area);
        if (result) {
            return Result.success("添加成功", true);
        } else {
            return Result.fail("添加失败");
        }
    }

    /**
     * 更新禁养区信息
     * @param area 禁养区信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Boolean> updateProhibitedArea(@RequestBody ProhibitedArea area) {
        boolean result = prohibitedAreaService.updateProhibitedArea(area);
        if (result) {
            return Result.success("更新成功", true);
        } else {
            return Result.fail("更新失败");
        }
    }

    /**
     * 删除禁养区
     * @param id 禁养区ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteProhibitedArea(@PathVariable Long id) {
        boolean result = prohibitedAreaService.deleteProhibitedArea(id);
        if (result) {
            return Result.success("删除成功", true);
        } else {
            return Result.fail("删除失败");
        }
    }

    /**
     * 检查位置是否在禁养区内
     * @param longitude 经度
     * @param latitude 纬度
     * @return 检查结果
     */
    @GetMapping("/check-location")
    public Result<Map<String, Object>> checkLocationInProhibitedArea(@RequestParam Double longitude, @RequestParam Double latitude) {
        Map<String, Object> result = prohibitedAreaService.checkLocationInProhibitedArea(longitude, latitude);
        return Result.success(result);
    }

    /**
     * 获取禁养区类型统计信息
     * @return 类型统计信息
     */
    @GetMapping("/statistics/type")
    public Result<Map<String, Object>> getProhibitedAreaTypeStatistics() {
        Map<String, Object> statistics = prohibitedAreaService.getProhibitedAreaTypeStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取禁养区面积统计信息
     * @return 面积统计信息
     */
    @GetMapping("/statistics/size")
    public Result<Map<String, Object>> getProhibitedAreaSizeStatistics() {
        Map<String, Object> statistics = prohibitedAreaService.getProhibitedAreaSizeStatistics();
        return Result.success(statistics);
    }
}
