package com.fjnd.aquaculture.industry.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 金融保险实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_financial_insurance")
public class FinancialInsurance extends BaseEntity {

    /**
     * 服务类型（贷款、保险等）
     */
    private String serviceType;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 服务机构
     */
    private String serviceInstitution;

    /**
     * 服务描述
     */
    private String serviceDescription;

    /**
     * 申请条件
     */
    private String applicationConditions;

    /**
     * 贷款利率/保险费率
     */
    private BigDecimal rate;

    /**
     * 最高额度
     */
    private BigDecimal maxAmount;

    /**
     * 期限
     */
    private Integer period;

    /**
     * 期限单位（天、月、年）
     */
    private String periodUnit;

    /**
     * 申请材料
     */
    private String applicationMaterials;

    /**
     * 申请流程
     */
    private String applicationProcess;

    /**
     * 服务状态（0：停用，1：启用）
     */
    private Integer status;

    /**
     * 联系方式
     */
    private String contactInfo;
}
