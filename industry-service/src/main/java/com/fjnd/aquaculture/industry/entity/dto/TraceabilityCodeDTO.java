package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 追溯码DTO
 */
@Data
public class TraceabilityCodeDTO {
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
     * 生成时间
     */
    private LocalDateTime generateTime;

    /**
     * 有效期开始时间
     */
    private LocalDateTime validStartTime;

    /**
     * 有效期结束时间
     */
    private LocalDateTime validEndTime;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 生成批次
     */
    private String batchNumber;

    /**
     * 生产企业
     */
    private String productionEnterprise;

    /**
     * 来源平台
     */
    private String sourcePlatform;
}