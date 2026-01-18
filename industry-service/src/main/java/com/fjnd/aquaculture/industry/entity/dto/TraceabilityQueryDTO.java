package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 追溯查询DTO
 */
@Data
public class TraceabilityQueryDTO {
    /**
     * 追溯码
     */
    private String traceabilityCode;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 生产企业名称
     */
    private String enterpriseName;

    /**
     * 养殖品种
     */
    private String breedingSpecies;

    /**
     * 生产批次
     */
    private String batchNumber;

    /**
     * 生产日期开始
     */
    private LocalDate productionDateStart;

    /**
     * 生产日期结束
     */
    private LocalDate productionDateEnd;

    /**
     * 收获日期开始
     */
    private LocalDate harvestDateStart;

    /**
     * 收获日期结束
     */
    private LocalDate harvestDateEnd;

    /**
     * 养殖区域ID
     */
    private String breedingAreaId;

    /**
     * 数据来源
     */
    private String dataSource;
}