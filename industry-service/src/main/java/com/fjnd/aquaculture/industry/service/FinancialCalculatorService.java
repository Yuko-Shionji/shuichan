package com.fjnd.aquaculture.industry.service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 金融计算器服务接口
 */
public interface FinancialCalculatorService {
    
    /**
     * 计算贷款信息
     * @param amount 贷款金额
     * @param rate 贷款利率（年利率，百分比）
     * @param period 贷款期限
     * @param periodUnit 期限单位（天、月、年）
     * @return 包含计算结果的Map
     */
    Map<String, Object> calculateLoan(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit);
    
    /**
     * 计算保险信息
     * @param amount 保险金额
     * @param rate 保险费率（年费率，百分比）
     * @param period 保险期限
     * @param periodUnit 期限单位（天、月、年）
     * @return 包含计算结果的Map
     */
    Map<String, Object> calculateInsurance(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit);
}
