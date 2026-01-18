package com.fjnd.aquaculture.traceability.entity.vo;

import com.fjnd.aquaculture.traceability.entity.SeedTraceability;
import com.fjnd.aquaculture.traceability.entity.BreedingRecord;
import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 产品溯源VO类
 */
@Data
public class ProductTraceabilityVO {
    
    /**
     * 溯源码
     */
    private String traceabilityCode;
    
    /**
     * 苗种溯源信息
     */
    private SeedTraceability seedTraceability;
    
    /**
     * 养殖记录列表
     */
    private List<BreedingRecord> breedingRecords;
    
    /**
     * 产品分级信息
     */
    private ProductGrade productGrade;
    
    /**
     * 企业资质信息
     */
    private String enterpriseQualification;
    
    /**
     * 检测报告URL
     */
    private String testReportUrl;
    
    /**
     * 养殖区域信息
     */
    private Map<String, Object> areaInfo;
}
