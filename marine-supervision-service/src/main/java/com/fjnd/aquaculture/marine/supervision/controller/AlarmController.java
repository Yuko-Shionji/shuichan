package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.service.AlarmService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 养殖密度报警控制器
 */
@Api(tags = "养殖密度报警管理")
@RestController
@RequestMapping("/api/marine-supervision/density-control/alarm")
public class AlarmController {
    
    @Autowired
    private AlarmService alarmService;
    
    /**
     * 获取报警列表
     */
    @ApiOperation("获取报警列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页记录数", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "alarmType", value = "报警类型：1-密度超标 2-密度异常变化 3-环境因素异常", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "alarmLevel", value = "报警等级：1-警告 2-严重", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "status", value = "处理状态：0-未处理 1-已处理 2-已忽略", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "LocalDateTime", paramType = "query"),
            @ApiImplicitParam(name = "areaId", value = "养殖区域ID", dataType = "Long", paramType = "query")
    })
    @GetMapping("/list")
    public Result<Map<String, Object>> getAlarmList(@RequestParam Map<String, Object> params) {
        Map<String, Object> result = alarmService.getAlarmList(params);
        return Result.success(result);
    }

    /**
     * 获取未处理的报警数量
     */
    @ApiOperation("获取未处理的报警数量")
    @GetMapping("/unprocessed-count")
    public Result<Integer> getUnprocessedAlarmCount() {
        Integer count = alarmService.getUnprocessedAlarmCount();
        return Result.success(count);
    }

    /**
     * 处理报警
     */
    @ApiOperation("处理报警")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "报警ID", required = true, dataType = "Long", paramType = "path"),
            @ApiImplicitParam(name = "handler", value = "处理人", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "handleRemark", value = "处理备注", dataType = "String", paramType = "query")
    })
    @PostMapping("/handle/{id}")
    public Result<Boolean> handleAlarm(@PathVariable Long id, 
                                      @RequestParam String handler, 
                                      @RequestParam(required = false) String handleRemark) {
        boolean result = alarmService.handleAlarm(id, handler, handleRemark);
        return Result.success(result);
    }

    /**
     * 忽略报警
     */
    @ApiOperation("忽略报警")
    @ApiImplicitParam(name = "id", value = "报警ID", required = true, dataType = "Long", paramType = "path")
    @PostMapping("/ignore/{id}")
    public Result<Boolean> ignoreAlarm(@PathVariable Long id) {
        boolean result = alarmService.ignoreAlarm(id);
        return Result.success(result);
    }

    /**
     * 获取报警统计信息
     */
    @ApiOperation("获取报警统计信息")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getAlarmStatistics() {
        Map<String, Object> statistics = alarmService.getAlarmStatistics();
        return Result.success(statistics);
    }
}