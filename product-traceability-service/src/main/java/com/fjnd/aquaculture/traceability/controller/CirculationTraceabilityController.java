package com.fjnd.aquaculture.traceability.controller;

import com.fjnd.aquaculture.traceability.entity.CirculationTraceability;
import com.fjnd.aquaculture.traceability.service.ICirculationTraceabilityService;
import com.fjnd.aquaculture.common.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 流通溯源控制器
 */
@RestController
@RequestMapping("/api/traceability/circulation")
public class CirculationTraceabilityController {

    @Autowired
    private ICirculationTraceabilityService circulationTraceabilityService;

    /**
     * 获取所有流通溯源记录列表
     * @return 流通溯源记录列表
     */
    @GetMapping("/list")
    public Result<List<CirculationTraceability>> getAllCirculationRecords() {
        List<CirculationTraceability> records = circulationTraceabilityService.getAllCirculationRecords();
        return Result.success(records);
    }

    /**
     * 根据ID获取流通溯源记录详情
     * @param id 流通溯源记录ID
     * @return 流通溯源记录详情
     */
    @GetMapping("/detail/{id}")
    public Result<CirculationTraceability> getCirculationRecordById(@PathVariable Long id) {
        CirculationTraceability record = circulationTraceabilityService.getCirculationRecordById(id);
        if (record != null) {
            return Result.success(record);
        } else {
            return Result.error("流通记录不存在");
        }
    }

    /**
     * 根据产品溯源ID获取流通记录列表
     * @param productTraceabilityId 产品溯源ID
     * @return 流通记录列表
     */
    @GetMapping("/list/product/{productTraceabilityId}")
    public Result<List<CirculationTraceability>> getCirculationRecordsByProductTraceabilityId(@PathVariable Long productTraceabilityId) {
        List<CirculationTraceability> records = circulationTraceabilityService.getCirculationRecordsByProductTraceabilityId(productTraceabilityId);
        return Result.success(records);
    }

    /**
     * 根据批次号获取流通记录列表
     * @param batchNumber 批次号
     * @return 流通记录列表
     */
    @GetMapping("/list/batch/{batchNumber}")
    public Result<List<CirculationTraceability>> getCirculationRecordsByBatchNumber(@PathVariable String batchNumber) {
        List<CirculationTraceability> records = circulationTraceabilityService.getCirculationRecordsByBatchNumber(batchNumber);
        return Result.success(records);
    }

    /**
     * 根据溯源码获取流通记录列表
     * @param traceabilityCode 溯源码
     * @return 流通记录列表
     */
    @GetMapping("/list/code/{traceabilityCode}")
    public Result<List<CirculationTraceability>> getCirculationRecordsByTraceabilityCode(@PathVariable String traceabilityCode) {
        List<CirculationTraceability> records = circulationTraceabilityService.getCirculationRecordsByTraceabilityCode(traceabilityCode);
        return Result.success(records);
    }

    /**
     * 添加流通溯源记录
     * @param circulationTraceability 流通溯源记录信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Boolean> addCirculationRecord(@RequestBody CirculationTraceability circulationTraceability) {
        boolean result = circulationTraceabilityService.addCirculationRecord(circulationTraceability);
        if (result) {
            return Result.success(true, "添加成功");
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 更新流通溯源记录
     * @param circulationTraceability 流通溯源记录信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Boolean> updateCirculationRecord(@RequestBody CirculationTraceability circulationTraceability) {
        boolean result = circulationTraceabilityService.updateCirculationRecord(circulationTraceability);
        if (result) {
            return Result.success(true, "更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 删除流通溯源记录
     * @param id 流通溯源记录ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteCirculationRecord(@PathVariable Long id) {
        boolean result = circulationTraceabilityService.deleteCirculationRecord(id);
        if (result) {
            return Result.success(true, "删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 更新流通记录状态
     * @param id 流通溯源记录ID
     * @param status 状态：0-未开始，1-进行中，2-已完成
     * @return 操作结果
     */
    @PostMapping("/update/status")
    public Result<Boolean> updateCirculationStatus(@RequestParam Long id, @RequestParam Integer status) {
        boolean result = circulationTraceabilityService.updateCirculationStatus(id, status);
        if (result) {
            return Result.success(true, "状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    /**
     * 更新冷链数据
     * @param id 流通溯源记录ID
     * @param temperature 温度（摄氏度）
     * @param humidity 湿度（百分比）
     * @param location 位置
     * @return 操作结果
     */
    @PostMapping("/update/cold-chain")
    public Result<Boolean> updateColdChainData(@RequestParam Long id, 
                                              @RequestParam(required = false) Double temperature,
                                              @RequestParam(required = false) Double humidity,
                                              @RequestParam(required = false) String location) {
        boolean result = circulationTraceabilityService.updateColdChainData(id, temperature, humidity, location);
        if (result) {
            return Result.success(true, "冷链数据更新成功");
        } else {
            return Result.error("冷链数据更新失败");
        }
    }

    /**
     * 获取流通记录统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getCirculationStatistics() {
        Map<String, Object> statistics = circulationTraceabilityService.getCirculationStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取运输中的流通记录
     * @return 运输中记录列表
     */
    @GetMapping("/list/transporting")
    public Result<List<CirculationTraceability>> getInTransportCirculationRecords() {
        List<CirculationTraceability> records = circulationTraceabilityService.getInTransportCirculationRecords();
        return Result.success(records);
    }

    /**
     * 获取冷链运输的流通记录
     * @return 冷链运输记录列表
     */
    @GetMapping("/list/cold-chain")
    public Result<List<CirculationTraceability>> getColdChainCirculationRecords() {
        List<CirculationTraceability> records = circulationTraceabilityService.getColdChainCirculationRecords();
        return Result.success(records);
    }
}
