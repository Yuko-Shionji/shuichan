package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 苗种溯源实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_seed_traceability")
public class SeedTraceability extends BaseEntity {

    /**
     * 苗种批次号
     */
    private String batchNo;

    /**
     * 苗种名称
     */
    private String seedName;

    /**
     * 苗种品种
     */
    private String seedVariety;

    /**
     * 苗种来源
     */
    private String seedSource;

    /**
     * 苗种培育单位
     */
    private String breedingUnit;

    /**
     * 苗种培育日期
     */
    private LocalDate breedingDate;

    /**
     * 苗种数量
     */
    private Integer seedQuantity;

    /**
     * 苗种规格
     */
    private String seedSpecification;

    /**
     * 苗种质量检测报告
     */
    private String qualityReportUrl;

    /**
     * 苗种检疫证明
     */
    private String quarantineCertificate;

    /**
     * 接收单位
     */
    private String receivingUnit;

    /**
     * 接收日期
     */
    private LocalDate receivingDate;

    /**
     * 养殖区域ID
     */
    private String areaId;
}
