package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 产品溯源实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_traceability")
public class ProductTraceability extends BaseEntity {

    /**
     * 产品批次号
     */
    private String batchNumber;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 产品类型
     */
    private String productType;

    /**
     * 养殖基地ID
     */
    private Long farmId;

    /**
     * 养殖基地名称
     */
    private String farmName;

    /**
     * 养殖开始时间
     */
    private LocalDateTime breedingStartTime;

    /**
     * 养殖结束时间
     */
    private LocalDateTime breedingEndTime;

    /**
     * 收获时间
     */
    private LocalDateTime harvestTime;

    /**
     * 加工时间
     */
    private LocalDateTime processingTime;

    /**
     * 包装时间
     */
    private LocalDateTime packagingTime;

    /**
     * 物流信息
     */
    private String logisticsInfo;

    /**
     * 销售渠道
     */
    private String salesChannel;

    /**
     * 销售时间
     */
    private LocalDateTime salesTime;

    /**
     * 产品状态（0：养殖中，1：已收获，2：已加工，3：已包装，4：运输中，5：已销售）
     */
    private Integer status;

    /**
     * 溯源码
     */
    private String traceabilityCode;
}
