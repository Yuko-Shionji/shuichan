package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensity;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensityHistory;
import com.fjnd.aquaculture.marine.supervision.entity.BreedDensityStandard;
import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 养殖密度数据Service接口
 */
public interface BreedingDensityService extends IService<BreedingDensity> {

    /**
     * 获取实时密度数据
     * @param areaId 养殖区域ID
     * @return 实时密度数据
     */
    BreedingDensity getRealTimeDensity(Long areaId);

    /**
     * 获取区域密度统计
     * @return 区域密度统计
     */
    Map<String, Object> getAreaDensityStatistics();

    /**
     * 获取历史密度趋势
     * @param areaId 养殖区域ID
     * @param breedType 养殖品种
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param dataType 数据类型（1：小时，2：天，3：周，4：月）
     * @return 历史密度趋势数据
     */
    List<BreedingDensityHistory> getDensityTrend(Long areaId, String breedType, LocalDateTime startTime, LocalDateTime endTime, Integer dataType);

    /**
     * 获取养殖品种密度标准
     * @param breedType 养殖品种
     * @param growthStage 生长阶段
     * @return 密度标准
     */
    BreedDensityStandard getBreedDensityStandard(String breedType, Integer growthStage);

    /**
     * 获取环境因素数据
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 环境因素数据
     */
    List<EnvironmentalFactor> getEnvironmentalFactors(Long areaId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 计算密度影响系数
     * @param environmentalFactor 环境因素数据
     * @return 密度影响系数
     */
    Double calculateDensityInfluenceCoefficient(EnvironmentalFactor environmentalFactor);

    /**
     * 生成密度调整建议
     * @param areaId 养殖区域ID
     * @return 密度调整建议
     */
    List<Map<String, Object>> generateDensityAdjustmentSuggestions(Long areaId);
    
    /**
     * 导入养殖区域基础数据
     * @param file Excel文件
     * @return 导入结果
     */
    Map<String, Object> importBreedingAreaData(MultipartFile file);
    
    /**
     * 导入养殖密度标准数据
     * @param file Excel文件
     * @return 导入结果
     */
    Map<String, Object> importDensityStandardData(MultipartFile file);
    
    /**
     * 整合养殖区域数据
     * @param areaId 养殖区域ID
     * @return 整合结果
     */
    Map<String, Object> integrateAreaData(Long areaId);
    
    /**
     * 计算养殖密度
     * @param areaId 养殖区域ID
     * @param currentCount 当前养殖数量
     * @param environmentalFactor 环境因素
     * @return 计算结果
     */
    Map<String, Object> calculateBreedingDensity(Long areaId, Integer currentCount, EnvironmentalFactor environmentalFactor);
    
    /**
     * 评估养殖密度状态
     * @param areaId 养殖区域ID
     * @return 评估结果
     */
    Map<String, Object> evaluateDensityStatus(Long areaId);
    
    /**
     * 预测未来养殖密度变化趋势
     * @param areaId 养殖区域ID
     * @param days 预测天数
     * @return 预测结果
     */
    List<Map<String, Object>> predictDensityTrend(Long areaId, int days);
    
    /**
     * 多条件查询实时密度数据
     * @param areaId 养殖区域ID
     * @param breedType 养殖品种
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 实时密度数据列表
     */
    List<BreedingDensity> queryBreedingDensity(Long areaId, String breedType, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分析养殖密度与环境因素的相关性
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 相关性分析结果
     */
    Map<String, Object> analyzeDensityEnvironmentCorrelation(Long areaId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 检测养殖密度异常数据
     * @param areaId 养殖区域ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常检测结果
     */
    List<Map<String, Object>> detectDensityAnomalies(Long areaId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 计算最优养殖密度
     * @param areaId 养殖区域ID
     * @param environmentalFactor 环境因素
     * @return 最优密度计算结果
     */
    Map<String, Object> calculateOptimalDensity(Long areaId, EnvironmentalFactor environmentalFactor);
    
    /**
     * 添加测试数据并生成密度调整建议
     * @param areaId 养殖区域ID
     * @param testData 测试数据，包含环境因素和当前养殖数量等
     * @return 测试结果和密度调整建议
     */
    Map<String, Object> addTestDataAndGenerateSuggestions(Long areaId, Map<String, Object> testData);
}
