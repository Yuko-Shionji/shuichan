package com.fjnd.aquaculture.precision.breeding.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 病害预警实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_disease_warning")
public class DiseaseWarning extends BaseEntity {

    /**
     * 预警编号
     */
    private String warningNo;

    /**
     * 养殖区域ID
     */
    private String areaId;

    /**
     * 病害类型
     */
    private String diseaseType;

    /**
     * 预警等级（1：低风险，2：中风险，3：高风险）
     */
    private Integer warningLevel;

    /**
     * 预警概率（%）
     */
    private Double warningProbability;

    /**
     * 预警时间
     */
    private LocalDateTime warningTime;

    /**
     * 预警原因
     */
    private String warningReason;

    /**
     * 智能处方
     */
    private String smartPrescription;

    /**
     * 处理状态（0：未处理，1：处理中，2：已处理）
     */
    private Integer handleStatus;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理人
     */
    private String handler;
}
