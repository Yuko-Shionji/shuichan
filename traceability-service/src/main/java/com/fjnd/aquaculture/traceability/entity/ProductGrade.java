package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 产品分级实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_grade")
public class ProductGrade extends BaseEntity {

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 产品等级
     */
    private String productGrade;

    /**
     * 检测结果
     */
    private String testResult;

    /**
     * 检测时间
     */
    private LocalDate testDate;

    /**
     * 检测机构
     */
    private String testInstitution;

    /**
     * 企业资质
     */
    private String enterpriseQualification;

    /**
     * 养殖区域ID
     */
    private String areaId;

    /**
     * 溯源码
     */
    private String traceabilityCode;

    /**
     * 出栏时间
     */
    private LocalDate slaughterDate;

    /**
     * 加工企业
     */
    private String processingEnterprise;

    /**
     * 保质期
     */
    private Integer shelfLife;
}
