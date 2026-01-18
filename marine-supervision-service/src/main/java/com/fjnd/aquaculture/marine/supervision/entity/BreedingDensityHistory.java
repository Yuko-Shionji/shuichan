package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 养殖密度历史记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_breeding_density_history")
public class BreedingDensityHistory extends BaseEntity {

    /**
     * 养殖区域ID
     */
    private Long areaId;

    /**
     * 养殖品种
     */
    private String breedType;

    /**
     * 养殖密度（尾/立方米）
     */
    private Double density;

    /**
     * 记录时间
     */
    private LocalDateTime recordTime;

    /**
     * 数据类型（1：小时，2：天，3：周，4：月）
     */
    private Integer dataType;

    /**
     * 备注
     */
    private String remark;
}
