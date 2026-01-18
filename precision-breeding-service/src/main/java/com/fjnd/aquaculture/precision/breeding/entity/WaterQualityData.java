package com.fjnd.aquaculture.precision.breeding.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 水质监测数据实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_water_quality_data")
public class WaterQualityData extends BaseEntity {

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 养殖区域ID
     */
    private String areaId;

    /**
     * 溶解氧（mg/L）
     */
    private Double dissolvedOxygen;

    /**
     * 水温（°C）
     */
    private Double waterTemperature;

    /**
     * pH值
     */
    private Double ph;

    /**
     * 氨氮（mg/L）
     */
    private Double ammoniaNitrogen;

    /**
     * 亚硝酸盐（mg/L）
     */
    private Double nitrite;

    /**
     * 硝酸盐（mg/L）
     */
    private Double nitrate;

    /**
     * 盐度（‰）
     */
    private Double salinity;

    /**
     * 浊度（NTU）
     */
    private Double turbidity;

    /**
     * 水深（米）
     */
    private Double depth;

    /**
     * 浮游生物含量（个/升）
     */
    private Double planktonContent;

    /**
     * 监测时间
     */
    private LocalDateTime monitoringTime;

    /**
     * 数据状态（0：正常，1：异常）
     */
    private Integer status;
}
