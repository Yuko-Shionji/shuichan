package com.fjnd.aquaculture.emergency.management.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.emergency.management.entity.EmergencyEvent;
import com.fjnd.aquaculture.emergency.management.service.EmergencyEventService;
import com.fjnd.aquaculture.emergency.management.entity.vo.EmergencyEventVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 应急事件管理Controller
 */
@Tag(name = "应急事件管理")
@RestController
@RequestMapping("/api/emergency-management/emergency-event")
public class EmergencyEventController {

    @Autowired
    private EmergencyEventService emergencyEventService;

    /**
     * 记录应急事件
     */
    @Operation(summary = "记录应急事件")
    @PostMapping("/record")
    public Result<Long> recordEmergencyEvent(@RequestBody EmergencyEvent emergencyEvent) {
        Long eventId = emergencyEventService.recordEmergencyEvent(emergencyEvent);
        return Result.success(eventId);
    }

    // ... 其他方法，将 @ApiOperation 改为 @Operation(summary = "...")
    /**
     * 获取应急事件详情
     */
    @Operation(summary = "获取应急事件详情")
    @GetMapping("/{eventId}")
    public Result<EmergencyEventVO> getEmergencyEventDetail(@PathVariable Long eventId) {
        EmergencyEventVO emergencyEvent = emergencyEventService.getEmergencyEventDetail(eventId);
        return Result.success(emergencyEvent);
    }

    /**
     * 查询应急事件列表
     */
    @Operation(summary = "查询应急事件列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> queryEmergencyEventList(
            @RequestParam Map<String, Object> params,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = emergencyEventService.queryEmergencyEventList(params, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 更新应急事件处理状态
     */
    @Operation(summary = "更新应急事件处理状态")
    @PutMapping("/{eventId}/handle-status")
    public Result<Boolean> updateHandleStatus(
            @PathVariable Long eventId,
            @RequestParam Integer handleStatus,
            @RequestParam(required = false) String handleResult,
            @RequestParam(required = false) String handler) {
        Boolean result = emergencyEventService.updateHandleStatus(eventId, handleStatus, handleResult, handler);
        return Result.success(result);
    }

    /**
     * 获取应急事件统计数据
     */
    @Operation(summary = "获取应急事件统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getEmergencyEventStatistics() {
        Map<String, Object> result = emergencyEventService.getEmergencyEventStatistics();
        return Result.success(result);
    }

    /**
     * 处理灾害预警
     */
    @Operation(summary = "处理灾害预警")
    @PostMapping("/handle/disaster-warning")
    public Result<Boolean> handleDisasterWarning(@RequestBody EmergencyEvent emergencyEvent) {
        Boolean result = emergencyEventService.handleDisasterWarning(emergencyEvent);
        return Result.success(result);
    }

    /**
     * 处理病害预警
     */
    @Operation(summary = "处理病害预警")
    @PostMapping("/handle/disease-warning")
    public Result<Boolean> handleDiseaseWarning(@RequestBody EmergencyEvent emergencyEvent) {
        Boolean result = emergencyEventService.handleDiseaseWarning(emergencyEvent);
        return Result.success(result);
    }

    /**
     * 处理执法调度
     */
    @Operation(summary = "处理执法调度")
    @PostMapping("/handle/law-enforcement")
    public Result<Boolean> handleLawEnforcement(@RequestBody EmergencyEvent emergencyEvent) {
        Boolean result = emergencyEventService.handleLawEnforcement(emergencyEvent);
        return Result.success(result);
    }

    /**
     * 处理水质异常预警
     */
    @Operation(summary = "处理水质异常预警")
    @PostMapping("/handle/water-quality-alarm")
    public Result<Boolean> handleWaterQualityAlarm(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        Boolean result = emergencyEventService.handleWaterQualityAlarm(message);
        return Result.success(result);
    }
}