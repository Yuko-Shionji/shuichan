package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 养殖品种密度标准实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_breed_density_standard")
public class BreedDensityStandard extends BaseEntity {

    /**
     * 养殖品种
     */
    private String breedType;

    /**
     * 品种名称
     */
    private String breedName;

    /**
     * 生长阶段（1：幼苗，2：成长期，3：成熟期）
     */
    private Integer growthStage;

    /**
     * 最小建议密度（尾/立方米）
     */
    private Double minDensity;

    /**
     * 最大建议密度（尾/立方米）
     */
    private Double maxDensity;

    /**
     * 最佳密度（尾/立方米）
     */
    private Double optimalDensity;

    /**
     * 说明
     */
    private String description;

    /**
     * 状态（0：禁用，1：启用）
     */
    private Integer status;
}
