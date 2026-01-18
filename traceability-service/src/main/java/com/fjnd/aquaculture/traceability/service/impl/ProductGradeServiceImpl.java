package com.fjnd.aquaculture.traceability.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.fjnd.aquaculture.traceability.mapper.ProductGradeMapper;
import com.fjnd.aquaculture.traceability.service.ProductGradeService;
import com.fjnd.aquaculture.traceability.entity.vo.ProductTraceabilityVO;
import com.fjnd.aquaculture.traceability.service.SeedTraceabilityService;
import com.fjnd.aquaculture.traceability.service.BreedingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fjnd.aquaculture.traceability.entity.BreedingRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * 产品分级服务实现类
 */
@Service
public class ProductGradeServiceImpl extends ServiceImpl<ProductGradeMapper, ProductGrade> implements ProductGradeService {

    private static final Logger log = LoggerFactory.getLogger(ProductGradeServiceImpl.class);

    @Autowired
    private ProductGradeMapper productGradeMapper;
    
    @Autowired
    private SeedTraceabilityService seedTraceabilityService;
    
    @Autowired
    private BreedingRecordService breedingRecordService;

    /**
     * 根据产品ID查询产品分级信息
     */
    @Override
    public ProductGrade queryByProductId(String productId) {
        return this.lambdaQuery()
                .eq(ProductGrade::getProductId, productId)
                .one();
    }
    
    /**
     * 根据溯源码查询产品信息
     */
    @Override
    public ProductGrade queryByTraceabilityCode(String traceabilityCode) {
        return productGradeMapper.selectByTraceabilityCode(traceabilityCode);
    }
    
    /**
     * 生成产品溯源码
     */
    @Override
    public String generateTraceabilityCode(String productId, String areaId) {
        // 生成唯一的溯源码
        // 格式: FJND-T-[产品ID前4位]-[区域ID前3位]-[时间戳后8位]-[随机4位]
        String timestamp = String.valueOf(System.currentTimeMillis());
        String randomStr = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        String productPrefix = productId != null && productId.length() >= 4 ? productId.substring(0, 4) : "0000";
        String areaPrefix = areaId != null && areaId.length() >= 3 ? areaId.substring(0, 3) : "000";
        String timestampSuffix = timestamp.substring(timestamp.length() - 8);
        
        String traceabilityCode = String.format("FJND-T-%s-%s-%s-%s", 
                                               productPrefix, areaPrefix, timestampSuffix, randomStr);
        
        log.info("生成产品溯源码: {}", traceabilityCode);
        return traceabilityCode;
    }
    
    /**
     * 记录产品分级信息
     */
    @Override
    public Boolean recordProductGrade(ProductGrade productGrade) {
        try {
            // 生成溯源码
            String traceabilityCode = generateTraceabilityCode(productGrade.getProductId(), productGrade.getAreaId());
            productGrade.setTraceabilityCode(traceabilityCode);
            
            // 保存记录
            boolean success = this.save(productGrade);
            
            if (success) {
                log.info("记录产品分级信息成功: productId={}, traceabilityCode={}", 
                         productGrade.getProductId(), traceabilityCode);
            }
            
            return success;
        } catch (Exception e) {
            log.error("记录产品分级信息失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 查询全流程溯源信息
     */
    @Override
    public Map<String, Object> queryFullTraceability(String traceabilityCode) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            log.info("查询全流程溯源信息: traceabilityCode={}", traceabilityCode);
            
            // 1. 查询产品分级信息
            ProductGrade productGrade = queryByTraceabilityCode(traceabilityCode);
            if (productGrade == null) {
                result.put("success", false);
                result.put("message", "未找到溯源信息");
                return result;
            }
            
            // 2. 查询苗种溯源信息
            List<Map<String, Object>> seedTraceList = seedTraceabilityService.queryTraceByAreaId(productGrade.getAreaId());
            
            // 3. 查询养殖记录
            List<BreedingRecord> breedingRecordList = breedingRecordService.queryByAreaId(productGrade.getAreaId());
            List<Map<String, Object>> breedingRecords = new ArrayList<>();
            for (BreedingRecord record : breedingRecordList) {
                Map<String, Object> recordMap = new HashMap<>();
                recordMap.put("id", record.getId());
                recordMap.put("areaId", record.getAreaId());
                recordMap.put("recordType", record.getRecordType());
                recordMap.put("recordContent", record.getRecordContent());
                recordMap.put("recordDate", record.getRecordTime());
                breedingRecords.add(recordMap);
            }
            
            // 4. 组装全流程溯源信息
            Map<String, Object> traceabilityData = new HashMap<>();
            traceabilityData.put("productInfo", productGrade);
            traceabilityData.put("seedTraceability", seedTraceList);
            traceabilityData.put("breedingRecords", breedingRecords);
            
            result.put("success", true);
            result.put("data", traceabilityData);
            
            log.info("查询全流程溯源信息成功: traceabilityCode={}", traceabilityCode);
            
        } catch (Exception e) {
            log.error("查询全流程溯源信息失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 查询养殖区域的产品信息
     */
    @Override
    public List<ProductGrade> queryByAreaId(String areaId) {
        return this.lambdaQuery()
                .eq(ProductGrade::getAreaId, areaId)
                .list();
    }
}
