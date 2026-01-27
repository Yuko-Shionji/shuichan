package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensity;
import com.fjnd.aquaculture.marine.supervision.entity.BreedDensityStandard;
import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;
import com.fjnd.aquaculture.marine.supervision.mapper.*;
import com.fjnd.aquaculture.marine.supervision.service.AlarmService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * 养殖密度服务实现类单元测试
 */
@ExtendWith(MockitoExtension.class)
public class BreedingDensityServiceImplTest {
    
    @InjectMocks
    private BreedingDensityServiceImpl breedingDensityService;
    
    @Mock
    private BreedingDensityMapper breedingDensityMapper;
    
    @Mock
    private BreedingDensityHistoryMapper breedingDensityHistoryMapper;
    
    @Mock
    private BreedDensityStandardMapper breedDensityStandardMapper;
    
    @Mock
    private EnvironmentalFactorMapper environmentalFactorMapper;
    
    @Mock
    private BreedingAreaMapper breedingAreaMapper;
    
    @Mock
    private AlarmService alarmService;
    
    private BreedingArea testArea;
    private EnvironmentalFactor testEnvFactor;
    
    @BeforeEach
    void setUp() {
        // 创建测试数据
        testArea = new BreedingArea();
        testArea.setId(1L);
        testArea.setAreaName("测试养殖区");
        testArea.setArea(1000.0); // 1000平方米
        testArea.setMaxDensity(1000); // 最大允许密度1000尾/立方米
        
        testEnvFactor = new EnvironmentalFactor();
        testEnvFactor.setWaterTemperature(25.0);
        testEnvFactor.setSalinity(30.0);
        testEnvFactor.setDissolvedOxygen(8.0);
        testEnvFactor.setPhValue(7.5);
    }
    
    /**
     * 测试密度计算功能
     */
    @Test
    void testCalculateBreedingDensity() {
        // 模拟数据
        when(breedingAreaMapper.selectById(1L)).thenReturn(testArea);
        
        // 执行测试
        Map<String, Object> result = breedingDensityService.calculateBreedingDensity(
            1L, 3000000, testEnvFactor
        );
        
        // 验证结果
        assertTrue((Boolean) result.get("success"));
        assertEquals(1L, result.get("areaId"));
        assertEquals(3000000, result.get("currentCount"));
        
        // 计算预期密度：3000000尾 / (1000平方米 * 3米水深) = 1000尾/立方米
        double expectedBaseDensity = 3000000.0 / (1000.0 * 3.0);
        double actualBaseDensity = (Double) result.get("baseDensity");
        assertEquals(expectedBaseDensity, actualBaseDensity, 0.01);
        
        // 验证密度状态为预警
        assertEquals("warning", result.get("densityStatus"));
    }
    
    /**
     * 测试密度超标情况
     */
    @Test
    void testCalculateBreedingDensityExceed() {
        // 模拟数据
        when(breedingAreaMapper.selectById(1L)).thenReturn(testArea);
        
        // 执行测试：养殖数量超过最大允许密度
        Map<String, Object> result = breedingDensityService.calculateBreedingDensity(
            1L, 3500000, testEnvFactor // 3500000尾，预期密度约1166.67尾/立方米
        );
        
        // 验证结果
        assertTrue((Boolean) result.get("success"));
        double actualDensity = (Double) result.get("actualDensity");
        assertTrue(actualDensity > 1000.0); // 密度应该超过最大允许值
        
        // 验证密度状态为超标
        assertEquals("exceed", result.get("densityStatus"));
    }
    
    /**
     * 测试密度预警情况
     */
    @Test
    void testCalculateBreedingDensityWarning() {
        // 模拟数据
        when(breedingAreaMapper.selectById(1L)).thenReturn(testArea);
        
        // 执行测试：养殖数量接近最大允许密度
        Map<String, Object> result = breedingDensityService.calculateBreedingDensity(
            1L, 2600000, testEnvFactor // 2600000尾，预期密度约866.67尾/立方米
        );
        
        // 验证结果
        assertTrue((Boolean) result.get("success"));
        double actualDensity = (Double) result.get("actualDensity");
        assertTrue(actualDensity > 850.0 && actualDensity <= 1000.0); // 密度应该在预警范围内
        
        // 验证密度状态为预警
        assertEquals("warning", result.get("densityStatus"));
    }
    
    /**
     * 测试密度偏低情况
     */
    @Test
    void testCalculateBreedingDensityLow() {
        // 模拟数据
        when(breedingAreaMapper.selectById(1L)).thenReturn(testArea);
        
        // 执行测试：养殖数量远低于最小允许密度
        Map<String, Object> result = breedingDensityService.calculateBreedingDensity(
            1L, 300000, testEnvFactor // 300000尾，预期密度约100尾/立方米
        );
        
        // 验证结果
        assertTrue((Boolean) result.get("success"));
        double actualDensity = (Double) result.get("actualDensity");
        assertTrue(actualDensity < 150.0); // 密度应该偏低
        
        // 验证密度状态为偏低
        assertEquals("low", result.get("densityStatus"));
    }
    
    /**
     * 测试环境因素影响系数计算
     */
    @Test
    void testCalculateDensityInfluenceCoefficient() {
        // 正常环境条件
        testEnvFactor.setWaterTemperature(25.0);
        testEnvFactor.setSalinity(30.0);
        testEnvFactor.setDissolvedOxygen(8.0);
        testEnvFactor.setPhValue(7.5);
        double normalCoeff = breedingDensityService.calculateDensityInfluenceCoefficient(testEnvFactor);
        assertEquals(1.0, normalCoeff, 0.01);
        
        // 水温偏高
        testEnvFactor.setWaterTemperature(30.0);
        double highTempCoeff = breedingDensityService.calculateDensityInfluenceCoefficient(testEnvFactor);
        assertTrue(highTempCoeff < 1.0);
        
        // 溶解氧偏低
        testEnvFactor.setWaterTemperature(25.0);
        testEnvFactor.setDissolvedOxygen(4.5);
        double lowDocCoeff = breedingDensityService.calculateDensityInfluenceCoefficient(testEnvFactor);
        assertTrue(lowDocCoeff < 1.0);
        
        // pH值偏高
        testEnvFactor.setDissolvedOxygen(8.0);
        testEnvFactor.setPhValue(9.0);
        double highPhCoeff = breedingDensityService.calculateDensityInfluenceCoefficient(testEnvFactor);
        assertTrue(highPhCoeff < 1.0);
    }
    
    /**
     * 测试密度趋势预测功能
     */
    @Test
    void testPredictDensityTrend() {
        // 创建测试数据
        BreedingDensity testDensity = new BreedingDensity();
        testDensity.setId(1L);
        testDensity.setAreaId(1L);
        testDensity.setCurrentCount(3000000);
        testDensity.setDensity(1000.0);
        testDensity.setBreedType("fish");
        
        BreedDensityStandard testStandard = new BreedDensityStandard();
        testStandard.setId(1L);
        testStandard.setBreedType("fish");
        testStandard.setGrowthStage(2);
        testStandard.setMaxDensity(1000.0);
        testStandard.setMinDensity(300.0);
        
        // 模拟数据
        when(breedingAreaMapper.selectById(1L)).thenReturn(testArea);
        when(breedingDensityMapper.selectOne(any())).thenReturn(testDensity);
        when(breedDensityStandardMapper.selectOne(any())).thenReturn(testStandard);
        when(environmentalFactorMapper.selectList(any())).thenReturn(List.of(testEnvFactor));
        
        List<Map<String, Object>> result = breedingDensityService.predictDensityTrend(1L, 7);
        
        // 验证结果
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(7, result.size());
    }
}