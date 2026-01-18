package com.fjnd.aquaculture.precision.breeding.service;

import com.fjnd.aquaculture.precision.breeding.entity.SmartFeeding;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.precision.breeding.entity.vo.SmartFeedingVO;
import java.util.List;
import java.util.Map;

/**
 * 智能投喂服务接口
 */
public interface SmartFeedingService extends IService<SmartFeeding> {
    
    /**
     * 计算智能投喂策略
     * @param areaId 养殖区域ID
     * @param waterQualityData 水质数据
     * @param fishGrowthData 鱼类生长数据
     * @return 智能投喂策略
     */
    Map<String, Object> calculateFeedingStrategy(String areaId, Map<String, Double> waterQualityData, Map<String, Object> fishGrowthData);
    
    /**
     * 执行智能投喂
     * @param areaId 养殖区域ID
     * @param feedingAmount 投喂量（kg）
     * @param feedingFrequency 投喂频率（次/天）
     * @return 投喂记录ID
     */
    Long executeSmartFeeding(String areaId, Double feedingAmount, Integer feedingFrequency);
    
    /**
     * 获取养殖区域的投喂记录
     * @param areaId 养殖区域ID
     * @param pageNum 页码
     * @param pageSize 每页记录数
     * @return 投喂记录列表
     */
    List<SmartFeedingVO> getFeedingRecords(String areaId, Integer pageNum, Integer pageSize);
    
    /**
     * 调整投喂策略
     * @param feedingId 投喂记录ID
     * @param feedingAmount 调整后的投喂量
     * @param feedingFrequency 调整后的投喂频率
     * @return 是否调整成功
     */
    Boolean adjustFeedingStrategy(Long feedingId, Double feedingAmount, Integer feedingFrequency);
    
    /**
     * 获取投喂效果分析
     * @param areaId 养殖区域ID
     * @param days 统计天数
     * @return 投喂效果分析数据
     */
    Map<String, Object> getFeedingAnalysis(String areaId, Integer days);
}
