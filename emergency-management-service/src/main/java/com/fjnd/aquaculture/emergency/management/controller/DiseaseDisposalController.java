package com.fjnd.aquaculture.emergency.management.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.emergency.management.entity.DiseaseDisposal;
import com.fjnd.aquaculture.emergency.management.service.DiseaseDisposalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 病害处置管理Controller
 */
@Tag(name = "病害处置管理")
@RestController
@RequestMapping("/api/emergency-management/disease-disposal")
public class DiseaseDisposalController {

    @Autowired
    private DiseaseDisposalService diseaseDisposalService;

    /**
     * 创建病害处置记录
     */
    @Operation(summary = "创建病害处置记录")
    @PostMapping("/create")
    public Result<Long> createDiseaseDisposal(@RequestBody DiseaseDisposal diseaseDisposal) {
        Long id = diseaseDisposalService.createDiseaseDisposal(diseaseDisposal);
        return Result.success(id);
    }

    /**
     * 获取病害处置记录详情
     */
    @Operation(summary = "获取病害处置记录详情")
    @GetMapping("/{id}")
    public Result<DiseaseDisposal> getDiseaseDisposal(@PathVariable Long id) {
        DiseaseDisposal diseaseDisposal = diseaseDisposalService.getDiseaseDisposal(id);
        return Result.success(diseaseDisposal);
    }

    /**
     * 更新病害处置记录
     */
    @Operation(summary = "更新病害处置记录")
    @PutMapping("/{id}")
    public Result<Boolean> updateDiseaseDisposal(@PathVariable Long id, @RequestBody DiseaseDisposal diseaseDisposal) {
        diseaseDisposal.setId(id);
        Boolean result = diseaseDisposalService.updateDiseaseDisposal(diseaseDisposal);
        return Result.success(result);
    }

    /**
     * 查询病害处置记录列表
     */
    @Operation(summary = "查询病害处置记录列表")
    @GetMapping("/list")
    public Result<List<DiseaseDisposal>> listDiseaseDisposals(@RequestParam Map<String, Object> params) {
        List<DiseaseDisposal> result = diseaseDisposalService.listDiseaseDisposals(params);
        return Result.success(result);
    }

    /**
     * 获取病害处置建议
     */
    @Operation(summary = "获取病害处置建议")
    @PostMapping("/suggestions")
    public Result<Map<String, Object>> getDiseaseDisposalSuggestions(@RequestBody Map<String, Object> request) {
        String diseaseType = (String) request.get("diseaseType");
        Map<String, Object> result = diseaseDisposalService.getDiseaseDisposalSuggestions(diseaseType);
        return Result.success(result);
    }
}