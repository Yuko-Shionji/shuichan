package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 实时养殖密度数据实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_breeding_density")
public class BreedingDensity extends BaseEntity {

    /**
     * 养殖区域ID
     */
    private Long areaId;

    /**
     * 养殖品种
     */
    private String breedType;

    /**
     * 当前养殖数量
     */
    private Integer currentCount;

    /**
     * 单位面积养殖量（尾/立方米）
     */
    private Double density;

    /**
     * 监测时间
     */
    private LocalDateTime monitorTime;

    /**
     * 监测设备ID
     */
    private String deviceId;

    /**
     * 数据状态（0：无效，1：有效）
     */
    private Integer status;
}
