package com.fjnd.aquaculture.industry.service.impl;

import com.fjnd.aquaculture.industry.service.FinancialCalculatorService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * 金融计算器服务实现类
 */
@Service
public class FinancialCalculatorServiceImpl implements FinancialCalculatorService {
    
    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    
    @Override
    public Map<String, Object> calculateLoan(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit) {
        Map<String, Object> result = new HashMap<>();
        
        // 计算实际利率和期限（转换为月）
        BigDecimal monthlyRate = calculateMonthlyRate(rate);
        int months = convertToMonths(period, periodUnit);
        
        // 计算月还款额（等额本息）
        BigDecimal monthlyPayment = calculateMonthlyPayment(amount, monthlyRate, months);
        
        // 计算总还款额
        BigDecimal totalPayment = monthlyPayment.multiply(new BigDecimal(months)).setScale(SCALE, ROUNDING_MODE);
        
        // 计算总利息
        BigDecimal totalInterest = totalPayment.subtract(amount).setScale(SCALE, ROUNDING_MODE);
        
        result.put("amount", amount);
        result.put("rate", rate);
        result.put("period", period);
        result.put("periodUnit", periodUnit);
        result.put("monthlyRate", monthlyRate.setScale(4, ROUNDING_MODE));
        result.put("months", months);
        result.put("monthlyPayment", monthlyPayment);
        result.put("totalPayment", totalPayment);
        result.put("totalInterest", totalInterest);
        
        return result;
    }
    
    @Override
    public Map<String, Object> calculateInsurance(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit) {
        Map<String, Object> result = new HashMap<>();
        
        // 计算年费率
        BigDecimal annualRate = rate.divide(new BigDecimal(100), SCALE + 4, ROUNDING_MODE);
        
        // 计算保险期限（年）
        BigDecimal years = convertToYears(period, periodUnit);
        
        // 计算年保费
        BigDecimal annualPremium = amount.multiply(annualRate).setScale(SCALE, ROUNDING_MODE);
        
        // 计算总保费
        BigDecimal totalPremium = annualPremium.multiply(years).setScale(SCALE, ROUNDING_MODE);
        
        result.put("amount", amount);
        result.put("rate", rate);
        result.put("period", period);
        result.put("periodUnit", periodUnit);
        result.put("annualRate", annualRate.setScale(4, ROUNDING_MODE));
        result.put("years", years.setScale(2, ROUNDING_MODE));
        result.put("annualPremium", annualPremium);
        result.put("totalPremium", totalPremium);
        
        return result;
    }
    
    /**
     * 计算月利率
     */
    private BigDecimal calculateMonthlyRate(BigDecimal annualRate) {
        // 年利率转换为月利率
        return annualRate.divide(new BigDecimal(12), SCALE + 4, ROUNDING_MODE)
                        .divide(new BigDecimal(100), SCALE + 4, ROUNDING_MODE);
    }
    
    /**
     * 转换为月数
     */
    private int convertToMonths(Integer period, String periodUnit) {
        if ("month".equals(periodUnit) || "months".equals(periodUnit)) {
            return period;
        } else if ("year".equals(periodUnit) || "years".equals(periodUnit)) {
            return period * 12;
        } else if ("day".equals(periodUnit) || "days".equals(periodUnit)) {
            // 按30天/月计算
            return period / 30;
        }
        return period;
    }
    
    /**
     * 转换为年数
     */
    private BigDecimal convertToYears(Integer period, String periodUnit) {
        if ("year".equals(periodUnit) || "years".equals(periodUnit)) {
            return new BigDecimal(period);
        } else if ("month".equals(periodUnit) || "months".equals(periodUnit)) {
            return new BigDecimal(period).divide(new BigDecimal(12), SCALE + 2, ROUNDING_MODE);
        } else if ("day".equals(periodUnit) || "days".equals(periodUnit)) {
            return new BigDecimal(period).divide(new BigDecimal(365), SCALE + 2, ROUNDING_MODE);
        }
        return new BigDecimal(period);
    }
    
    /**
     * 计算月还款额（等额本息）
     * 公式：月还款额 = 贷款本金 × [月利率 × (1 + 月利率)^还款月数] ÷ [(1 + 月利率)^还款月数 - 1]
     */
    private BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal monthlyRate, int months) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            // 零利率情况下
            return principal.divide(new BigDecimal(months), SCALE, ROUNDING_MODE);
        }
        
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusRate.pow(months);
        
        return principal.multiply(monthlyRate).multiply(power)
                .divide(power.subtract(BigDecimal.ONE), SCALE, ROUNDING_MODE);
    }
}
