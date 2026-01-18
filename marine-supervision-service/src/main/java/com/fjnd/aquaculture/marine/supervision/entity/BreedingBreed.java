package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 养殖品种实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_breeding_breed")
public class BreedingBreed extends BaseEntity {

    /**
     * 品种编码
     */
    private String breedCode;

    /**
     * 品种名称
     */
    private String breedName;

    /**
     * 品种类型
     */
    private String breedType;

    /**
     * 品种描述
     */
    private String description;

    /**
     * 生长周期（天）
     */
    private Integer growthCycle;

    /**
     * 适宜水温范围（摄氏度）
     */
    private String suitableTemperature;

    /**
     * 适宜盐度范围
     */
    private String suitableSalinity;

    /**
     * 品种状态（0：禁用，1：启用）
     */
    private Integer status;
}