package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.service.TrashManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 海漂垃圾治理Controller
 */
@Api(tags = "海漂垃圾治理")
@RestController
@RequestMapping("/marine-supervision/trash-management")
public class TrashManagementController {

    @Autowired
    private TrashManagementService trashManagementService;

    /**
     * 获取海漂垃圾现状数据
     */
    @ApiOperation("获取海漂垃圾现状数据")
    @GetMapping("/status")
    public Result<Map<String, Object>> getTrashStatusData(
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> result = trashManagementService.getTrashStatusData(area, startDate, endDate);
        return Result.success(result);
    }

    /**
     * 获取治理措施
     */
    @ApiOperation("获取治理措施")
    @GetMapping("/measures")
    public Result<List<Map<String, Object>>> getMeasures() {
        List<Map<String, Object>> result = trashManagementService.getMeasures();
        return Result.success(result);
    }

    /**
     * 获取治理技术
     */
    @ApiOperation("获取治理技术")
    @GetMapping("/techniques")
    public Result<List<Map<String, Object>>> getTechniques() {
        List<Map<String, Object>> result = trashManagementService.getTechniques();
        return Result.success(result);
    }

    /**
     * 获取成功案例
     */
    @ApiOperation("获取成功案例")
    @GetMapping("/success-cases")
    public Result<List<Map<String, Object>>> getSuccessCases() {
        List<Map<String, Object>> result = trashManagementService.getSuccessCases();
        return Result.success(result);
    }

    /**
     * 获取志愿者统计
     */
    @ApiOperation("获取志愿者统计")
    @GetMapping("/volunteer-stats")
    public Result<Map<String, Object>> getVolunteerStats() {
        Map<String, Object> result = trashManagementService.getVolunteerStats();
        return Result.success(result);
    }

    /**
     * 获取新闻资讯
     */
    @ApiOperation("获取新闻资讯")
    @GetMapping("/news")
    public Result<Map<String, Object>> getNewsList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = trashManagementService.getNewsList(pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 获取政策法规
     */
    @ApiOperation("获取政策法规")
    @GetMapping("/policies")
    public Result<Map<String, Object>> getPolicies(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = trashManagementService.getPolicies(pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 获取科研进展
     */
    @ApiOperation("获取科研进展")
    @GetMapping("/research")
    public Result<Map<String, Object>> getResearchList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = trashManagementService.getResearchList(pageNum, pageSize);
        return Result.success(result);
    }
}