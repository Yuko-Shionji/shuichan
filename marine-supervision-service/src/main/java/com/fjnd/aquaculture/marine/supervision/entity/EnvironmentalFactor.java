package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 环境因素实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_environmental_factor")
public class EnvironmentalFactor extends BaseEntity {

    /**
     * 养殖区域ID
     */
    private Long areaId;

    /**
     * 监测时间
     */
    private LocalDateTime monitorTime;

    /**
     * 水温（摄氏度）
     */
    private Double waterTemperature;

    /**
     * 溶氧量（mg/L）
     */
    private Double dissolvedOxygen;

    /**
     * pH值
     */
    private Double phValue;

    /**
     * 盐度（‰）
     */
    private Double salinity;

    /**
     * 氨氮含量（mg/L）
     */
    private Double ammoniaNitrogen;

    /**
     * 亚硝酸氮含量（mg/L）
     */
    private Double nitriteNitrogen;

    /**
     * 密度影响系数
     */
    private Double densityInfluenceCoefficient;

    /**
     * 数据状态（0：无效，1：有效）
     */
    private Integer status;
}
