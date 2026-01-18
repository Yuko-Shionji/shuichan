package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.fjnd.aquaculture.marine.supervision.service.SpeciesConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 品种配置服务测试类
 */
@SpringBootTest
class SpeciesConfigServiceImplTest {

    @Autowired
    private SpeciesConfigService speciesConfigService;

    /**
     * 测试获取环境阈值
     */
    @Test
    void testGetEnvironmentThresholds() {
        // 测试大黄鱼环境阈值
        Map<String, Object> thresholds = speciesConfigService.getEnvironmentThresholds("LARGE_YELLOW_CROAKER");
        assertNotNull(thresholds);
        System.out.println("大黄鱼环境阈值: " + thresholds);
        
        // 测试海参环境阈值
        Map<String, Object> cucumberThresholds = speciesConfigService.getEnvironmentThresholds("SEA_CUCUMBER");
        assertNotNull(cucumberThresholds);
        System.out.println("海参环境阈值: " + cucumberThresholds);
    }

    /**
     * 测试获取水温阈值
     */
    @Test
    void testGetTemperatureThreshold() {
        // 测试大黄鱼水温阈值
        Map<String, Double> tempThreshold = speciesConfigService.getTemperatureThreshold("LARGE_YELLOW_CROAKER");
        assertNotNull(tempThreshold);
        assertEquals(18.0, tempThreshold.get("min"));
        assertEquals(28.0, tempThreshold.get("max"));
        System.out.println("大黄鱼水温阈值: " + tempThreshold);
        
        // 测试海参水温阈值
        Map<String, Double> cucumberTempThreshold = speciesConfigService.getTemperatureThreshold("SEA_CUCUMBER");
        assertNotNull(cucumberTempThreshold);
        assertEquals(10.0, cucumberTempThreshold.get("min"));
        assertEquals(15.0, cucumberTempThreshold.get("max"));
        System.out.println("海参水温阈值: " + cucumberTempThreshold);
    }

    /**
     * 测试水温适宜性检查
     */
    @Test
    void testCheckTemperatureSuitability() {
        // 测试大黄鱼水温适宜性
        assertTrue(speciesConfigService.checkTemperatureSuitability("LARGE_YELLOW_CROAKER", 25.0));
        assertFalse(speciesConfigService.checkTemperatureSuitability("LARGE_YELLOW_CROAKER", 15.0));
        assertFalse(speciesConfigService.checkTemperatureSuitability("LARGE_YELLOW_CROAKER", 30.0));
        
        // 测试海参水温适宜性
        assertTrue(speciesConfigService.checkTemperatureSuitability("SEA_CUCUMBER", 12.0));
        assertFalse(speciesConfigService.checkTemperatureSuitability("SEA_CUCUMBER", 8.0));
        assertFalse(speciesConfigService.checkTemperatureSuitability("SEA_CUCUMBER", 20.0));
    }

    /**
     * 测试获取病害信息
     */
    @Test
    void testGetDiseaseInfo() {
        // 测试获取大黄鱼白点病信息
        Map<String, Object> whiteSpotDisease = speciesConfigService.getDiseaseInfo("LARGE_YELLOW_CROAKER", "WHITE_SPOT");
        assertNotNull(whiteSpotDisease);
        assertEquals("白点病", whiteSpotDisease.get("disease_name"));
        System.out.println("大黄鱼白点病信息: " + whiteSpotDisease);
        
        // 测试获取海参腐皮综合征信息
        Map<String, Object> skinRotDisease = speciesConfigService.getDiseaseInfo("SEA_CUCUMBER", "SKIN_ROT");
        assertNotNull(skinRotDisease);
        assertEquals("腐皮综合征", skinRotDisease.get("disease_name"));
        System.out.println("海参腐皮综合征信息: " + skinRotDisease);
    }

    /**
     * 测试获取投喂策略
     */
    @Test
    void testGetFeedingStrategy() {
        // 测试获取大黄鱼成鱼期投喂策略
        Map<String, Object> yellowCroakerStrategy = speciesConfigService.getFeedingStrategy("LARGE_YELLOW_CROAKER", "adult");
        assertNotNull(yellowCroakerStrategy);
        assertEquals(2.5, ((Number) yellowCroakerStrategy.get("feeding_rate")).doubleValue());
        System.out.println("大黄鱼成鱼期投喂策略: " + yellowCroakerStrategy);
        
        // 测试获取海参成鱼期投喂策略
        Map<String, Object> cucumberStrategy = speciesConfigService.getFeedingStrategy("SEA_CUCUMBER", "adult");
        assertNotNull(cucumberStrategy);
        assertEquals(4.0, ((Number) cucumberStrategy.get("feeding_rate")).doubleValue());
        System.out.println("海参成鱼期投喂策略: " + cucumberStrategy);
    }

    /**
     * 测试计算投喂量
     */
    @Test
    void testCalculateFeedingAmount() {
        // 测试计算大黄鱼投喂量（1000kg）
        Double yellowCroakerAmount = speciesConfigService.calculateFeedingAmount("LARGE_YELLOW_CROAKER", 1000.0, "adult");
        assertNotNull(yellowCroakerAmount);
        assertEquals(25.0, yellowCroakerAmount); // 1000kg × 2.5% = 25kg
        System.out.println("1000kg大黄鱼成鱼期投喂量: " + yellowCroakerAmount + "kg");
        
        // 测试计算海参投喂量（1000kg）
        Double cucumberAmount = speciesConfigService.calculateFeedingAmount("SEA_CUCUMBER", 1000.0, "adult");
        assertNotNull(cucumberAmount);
        assertEquals(40.0, cucumberAmount); // 1000kg × 4% = 40kg
        System.out.println("1000kg海参成鱼期投喂量: " + cucumberAmount + "kg");
    }

    /**
     * 测试获取品种名称
     */
    @Test
    void testGetSpeciesName() {
        assertEquals("大黄鱼", speciesConfigService.getSpeciesName("LARGE_YELLOW_CROAKER"));
        assertEquals("海参", speciesConfigService.getSpeciesName("SEA_CUCUMBER"));
    }
}