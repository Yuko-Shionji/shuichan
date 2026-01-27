package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;
import com.fjnd.aquaculture.marine.supervision.service.EnvironmentMonitoringService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 环境监测控制器
 */
@RestController
@RequestMapping("/api/environment-monitoring")
public class EnvironmentMonitoringController {

    @Autowired
    private EnvironmentMonitoringService environmentMonitoringService;

    /**
     * 获取实时环境监测数据
     * @param areaId 养殖区域ID
     * @return 实时环境监测数据
     */
    @GetMapping("/real-time")
    public ResponseEntity<EnvironmentalFactor> getRealTimeEnvironmentData(@RequestParam Long areaId) {
        EnvironmentalFactor envData = environmentMonitoringService.getRealTimeEnvironmentData(areaId);
        return ResponseEntity.ok(envData);
    }

    /**
     * 获取历史环境监测数据
     * @param areaId 养殖区域ID
     * @param startTime 开始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * @param endTime 结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     * @param limit 数据条数限制
     * @return 历史环境监测数据列表
     */
    @GetMapping("/historical")
    public ResponseEntity<List<EnvironmentalFactor>> getHistoricalEnvironmentData(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "100") Integer limit) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime, formatter) : null;
        LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime, formatter) : null;

        List<EnvironmentalFactor> envDataList = environmentMonitoringService.getHistoricalEnvironmentData(areaId, start, end, limit);
        return ResponseEntity.ok(envDataList);
    }

    /**
     * 检查环境因素是否异常
     * @param areaId 养殖区域ID
     * @return 异常检查结果
     */
    @GetMapping("/check-abnormal")
    public ResponseEntity<Map<String, Object>> checkEnvironmentAbnormal(@RequestParam Long areaId) {
        Map<String, Object> result = environmentMonitoringService.checkEnvironmentAbnormal(areaId);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取近7天的环境监测数据（支持离线查看）
     * @param areaId 养殖区域ID
     * @return 近7天的环境监测数据
     */
    @GetMapping("/recent-7days")
    public ResponseEntity<List<EnvironmentalFactor>> getRecent7DaysEnvironmentData(@RequestParam Long areaId) {
        List<EnvironmentalFactor> envDataList = environmentMonitoringService.getRecent7DaysEnvironmentData(areaId);
        return ResponseEntity.ok(envDataList);
    }

    /**
     * 获取环境预警阈值
     * @param factorType 环境因素类型：1-水温 2-溶解氧 3-pH值 4-盐度 5-氨氮
     * @return 环境预警阈值
     */
    @GetMapping("/threshold")
    public ResponseEntity<Map<String, Double>> getEnvironmentWarningThreshold(@RequestParam Integer factorType) {
        Map<String, Double> threshold = environmentMonitoringService.getEnvironmentWarningThreshold(factorType);
        return ResponseEntity.ok(threshold);
    }

    /**
     * 同步离线环境监测数据（网络恢复时）
     * @param areaId 养殖区域ID
     * @return 同步结果
     */
    @PostMapping("/sync-offline")
    public ResponseEntity<Boolean> syncOfflineEnvironmentData(@RequestParam Long areaId) {
        Boolean result = environmentMonitoringService.syncOfflineEnvironmentData(areaId);
        return ResponseEntity.ok(result);
    }

    /**
     * 分页获取环境监测数据
     * @param page 页码
     * @param size 每页条数
     * @param areaId 养殖区域ID（可选）
     * @return 分页环境监测数据
     */
    @GetMapping("/page")
    public ResponseEntity<IPage<EnvironmentalFactor>> getEnvironmentDataPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long areaId) {

        Page<EnvironmentalFactor> pageParam = new Page<>(page, size);
        IPage<EnvironmentalFactor> envDataPage = environmentMonitoringService.page(
                pageParam,
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<EnvironmentalFactor>()
                        .eq(areaId != null, "area_id", areaId)
                        .eq("status", 1)
                        .orderByDesc("monitor_time")
        );

        return ResponseEntity.ok(envDataPage);
    }

    /**
     * 保存环境监测数据
     * @param envData 环境监测数据
     * @return 保存结果
     */
    @PostMapping("/save")
    public ResponseEntity<Boolean> saveEnvironmentData(@RequestBody EnvironmentalFactor envData) {
        // 保存环境监测数据
        Boolean saveResult = environmentMonitoringService.save(envData);
        
        // 同时缓存数据用于弱网络环境
        if (saveResult) {
            environmentMonitoringService.cacheEnvironmentData(envData);
        }

        return ResponseEntity.ok(saveResult);
    }
}
