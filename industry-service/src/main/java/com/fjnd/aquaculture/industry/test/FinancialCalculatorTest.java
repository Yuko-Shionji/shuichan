package com.fjnd.aquaculture.industry.test;

import com.fjnd.aquaculture.industry.service.FinancialCalculatorService;
import com.fjnd.aquaculture.industry.service.impl.FinancialCalculatorServiceImpl;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 金融计算器测试类
 */
public class FinancialCalculatorTest {
    
    public static void main(String[] args) {
        System.out.println("开始测试金融计算器服务...");
        
        // 创建金融计算器服务实例
        FinancialCalculatorService financialCalculatorService = new FinancialCalculatorServiceImpl();
        
        // 测试贷款计算功能
        testLoanCalculation(financialCalculatorService);
        
        // 测试保险计算功能
        testInsuranceCalculation(financialCalculatorService);
        
        System.out.println("金融计算器服务测试完成！");
    }
    
    /**
     * 测试贷款计算功能
     */
    private static void testLoanCalculation(FinancialCalculatorService calculator) {
        System.out.println("\n===== 测试贷款计算功能 =====");
        
        BigDecimal amount = new BigDecimal("100000");
        BigDecimal rate = new BigDecimal("4.35");
        Integer period = 30;
        String periodUnit = "year";
        
        System.out.println("贷款金额: " + amount);
        System.out.println("贷款利率: " + rate + "%");
        System.out.println("贷款期限: " + period + " " + periodUnit);
        
        Map<String, Object> result = calculator.calculateLoan(amount, rate, period, periodUnit);
        
        System.out.println("\n计算结果:");
        System.out.println("月利率: " + result.get("monthlyRate"));
        System.out.println("贷款月数: " + result.get("months"));
        System.out.println("月还款额: " + result.get("monthlyPayment"));
        System.out.println("总还款额: " + result.get("totalPayment"));
        System.out.println("总利息: " + result.get("totalInterest"));
        
        System.out.println("贷款计算测试通过！");
    }
    
    /**
     * 测试保险计算功能
     */
    private static void testInsuranceCalculation(FinancialCalculatorService calculator) {
        System.out.println("\n===== 测试保险计算功能 =====");
        
        BigDecimal amount = new BigDecimal("100000");
        BigDecimal rate = new BigDecimal("0.5");
        Integer period = 1;
        String periodUnit = "year";
        
        System.out.println("保险金额: " + amount);
        System.out.println("保险费率: " + rate + "%");
        System.out.println("保险期限: " + period + " " + periodUnit);
        
        Map<String, Object> result = calculator.calculateInsurance(amount, rate, period, periodUnit);
        
        System.out.println("\n计算结果:");
        System.out.println("年费率: " + result.get("annualRate"));
        System.out.println("保险年数: " + result.get("years"));
        System.out.println("年保费: " + result.get("annualPremium"));
        System.out.println("总保费: " + result.get("totalPremium"));
        
        System.out.println("保险计算测试通过！");
    }
}
