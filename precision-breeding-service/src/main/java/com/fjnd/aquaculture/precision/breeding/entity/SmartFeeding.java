package com.fjnd.aquaculture.precision.breeding.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 智能投喂实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_smart_feeding")
public class SmartFeeding extends BaseEntity {

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 养殖区域ID
     */
    private String areaId;

    /**
     * 投喂量（kg）
     */
    private Double feedingAmount;

    /**
     * 投喂频率（次/天）
     */
    private Integer feedingFrequency;

    /**
     * 投喂时间
     */
    private LocalDateTime feedingTime;

    /**
     * 投喂状态（0：未开始，1：进行中，2：已完成）
     */
    private Integer feedingStatus;

    /**
     * 饲料利用率（%）
     */
    private Double feedUtilization;

    /**
     * 残饵量（kg）
     */
    private Double residualFeed;

    /**
     * 投喂模式（1：定时投喂，2：智能投喂）
     */
    private Integer feedingMode;

    /**
     * 智能决策依据
     */
    private String smartDecisionBasis;
}
