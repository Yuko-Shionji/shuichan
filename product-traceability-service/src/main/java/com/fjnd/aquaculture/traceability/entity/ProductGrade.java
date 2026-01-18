package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 产品分级实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_grade")
public class ProductGrade extends BaseEntity {

    /**
     * 产品溯源ID
     */
    private Long traceabilityId;

    /**
     * 产品批次号
     */
    private String batchNumber;

    /**
     * 产品等级（A, B, C, D等）
     */
    private String gradeLevel;

    /**
     * 等级标准说明
     */
    private String gradeStandard;

    /**
     * 产品重量（kg）
     */
    private BigDecimal weight;

    /**
     * 产品规格
     */
    private String specification;

    /**
     * 分级时间
     */
    private LocalDateTime gradingTime;

    /**
     * 分级人员
     */
    private String grader;

    /**
     * 分级设备ID
     */
    private Long gradingEquipmentId;

    /**
     * 分级设备名称
     */
    private String gradingEquipmentName;

    /**
     * 分级结果图片URL
     */
    private String gradingResultImageUrl;
}
