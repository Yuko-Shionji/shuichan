package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 追溯信息DTO
 */
@Data
public class TraceabilityInfoDTO {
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
     * 产品类别
     */
    private String productCategory;

    /**
     * 生产企业ID
     */
    private String enterpriseId;

    /**
     * 生产企业名称
     */
    private String enterpriseName;

    /**
     * 生产地址
     */
    private String productionAddress;

    /**
     * 养殖区域ID
     */
    private String breedingAreaId;

    /**
     * 养殖区域名称
     */
    private String breedingAreaName;

    /**
     * 养殖品种
     */
    private String breedingSpecies;

    /**
     * 养殖方式
     */
    private String breedingMethod;

    /**
     * 苗种来源
     */
    private String larvaeSource;

    /**
     * 苗种批次
     */
    private String larvaeBatch;

    /**
     * 投放时间
     */
    private LocalDate stockingDate;

    /**
     * 收获时间
     */
    private LocalDate harvestDate;

    /**
     * 加工时间
     */
    private LocalDate processingDate;

    /**
     * 包装时间
     */
    private LocalDate packagingDate;

    /**
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 检验检疫信息
     */
    private String inspectionInfo;

    /**
     * 检验检疫机构
     */
    private String inspectionOrganization;

    /**
     * 检验检疫时间
     */
    private LocalDate inspectionDate;

    /**
     * 运输信息
     */
    private String transportationInfo;

    /**
     * 销售信息
     */
    private String salesInfo;

    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;

    /**
     * 数据来源
     */
    private String dataSource;

    /**
     * 是否跨省互认
     */
    private Boolean crossProvinceRecognition;
}