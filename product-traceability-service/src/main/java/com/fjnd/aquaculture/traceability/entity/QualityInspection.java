package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 质量检测实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_quality_inspection")
public class QualityInspection extends BaseEntity {

    /**
     * 产品溯源ID
     */
    private Long traceabilityId;

    /**
     * 产品批次号
     */
    private String batchNumber;

    /**
     * 检测项目
     */
    private String inspectionItem;

    /**
     * 检测标准
     */
    private String inspectionStandard;

    /**
     * 检测结果
     */
    private String inspectionResult;

    /**
     * 检测值
     */
    private BigDecimal inspectionValue;

    /**
     * 参考值范围
     */
    private String referenceRange;

    /**
     * 检测机构
     */
    private String inspectionInstitution;

    /**
     * 检测时间
     */
    private LocalDateTime inspectionTime;

    /**
     * 检测人员
     */
    private String inspector;

    /**
     * 检测报告URL
     */
    private String reportUrl;

    /**
     * 是否合格（0：不合格，1：合格）
     */
    private Integer isQualified;
}
