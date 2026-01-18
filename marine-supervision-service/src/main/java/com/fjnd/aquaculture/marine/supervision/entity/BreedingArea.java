package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 养殖区域实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_breeding_area")
public class BreedingArea extends BaseEntity {

    /**
     * 区域名称
     */
    private String areaName;

    /**
     * 区域编码
     */
    private String areaCode;

    /**
     * 区域类型（1：养殖区，2：禁养区，3：限养区）
     */
    private Integer areaType;

    /**
     * 地理坐标（PostGIS Geometry类型）
     */
    private String geometry;

    /**
     * 面积（平方米）
     */
    private Double area;

    /**
     * 最大养殖密度（尾/立方米）
     */
    private Integer maxDensity;

    /**
     * 负责人
     */
    private String responsiblePerson;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 状态（0：禁用，1：启用）
     */
    private Integer status;
}
