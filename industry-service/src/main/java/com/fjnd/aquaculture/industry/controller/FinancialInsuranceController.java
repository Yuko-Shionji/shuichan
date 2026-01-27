package com.fjnd.aquaculture.industry.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.industry.entity.FinancialInsurance;
import com.fjnd.aquaculture.industry.service.FinancialInsuranceService;
import com.fjnd.aquaculture.industry.service.FinancialCalculatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 金融保险管理Controller
 */
@RestController
@RequestMapping("/api/industry/financial-insurance")
public class FinancialInsuranceController {

    @Autowired
    private FinancialInsuranceService financialInsuranceService;
    
    @Autowired
    private FinancialCalculatorService financialCalculatorService;

    /**
     * 根据服务类型查询金融保险服务
     */
    @GetMapping("/by-type")
    public Result<List<FinancialInsurance>> getByServiceType(@RequestParam String serviceType) {
        List<FinancialInsurance> services = financialInsuranceService.getByServiceType(serviceType);
        return Result.success(services);
    }

    /**
     * 获取热门金融保险服务
     */
    @GetMapping("/hot-services")
    public Result<List<FinancialInsurance>> getHotServices() {
        List<FinancialInsurance> hotServices = financialInsuranceService.getHotServices();
        return Result.success(hotServices);
    }

    /**
     * 一键申请金融保险服务
     */
    @PostMapping("/apply")
    public Result<Boolean> applyService(@RequestBody Map<String, Object> request) {
        Long serviceId = Long.valueOf(request.get("serviceId").toString());
        String userId = request.get("userId").toString();
        Map<String, Object> applicationData = (Map<String, Object>) request.get("applicationData");
        Boolean result = financialInsuranceService.applyService(serviceId, userId, applicationData);
        return Result.success(result);
    }

    /**
     * 获取申请记录
     */
    @GetMapping("/application-records")
    public Result<List<Map<String, Object>>> getApplicationRecords(@RequestParam String userId) {
        List<Map<String, Object>> records = financialInsuranceService.getApplicationRecords(userId);
        return Result.success(records);
    }
    
    /**
     * 计算贷款信息
     */
    @PostMapping("/calculate/loan")
    public Result<Map<String, Object>> calculateLoan(@RequestBody Map<String, Object> request) {
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        BigDecimal rate = new BigDecimal(request.get("rate").toString());
        Integer period = Integer.valueOf(request.get("period").toString());
        String periodUnit = request.get("periodUnit").toString();
        
        Map<String, Object> result = financialCalculatorService.calculateLoan(amount, rate, period, periodUnit);
        return Result.success(result);
    }
    
    /**
     * 计算保险信息
     */
    @PostMapping("/calculate/insurance")
    public Result<Map<String, Object>> calculateInsurance(@RequestBody Map<String, Object> request) {
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        BigDecimal rate = new BigDecimal(request.get("rate").toString());
        Integer period = Integer.valueOf(request.get("period").toString());
        String periodUnit = request.get("periodUnit").toString();
        
        Map<String, Object> result = financialCalculatorService.calculateInsurance(amount, rate, period, periodUnit);
        return Result.success(result);
    }
}
