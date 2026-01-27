package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 流通溯源实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_circulation_traceability")
public class CirculationTraceability extends BaseEntity {

    /**
     * 关联的产品溯源ID
     */
    private Long productTraceabilityId;

    /**
     * 产品批次号
     */
    private String batchNumber;

    /**
     * 溯源码
     */
    private String traceabilityCode;

    /**
     * 流通环节类型：1-出库，2-运输，3-入库
     */
    private Integer circulationType;

    /**
     * 出库信息
     */
    private String outboundInfo;

    /**
     * 出库时间
     */
    private LocalDateTime outboundTime;

    /**
     * 出库负责人
     */
    private String outboundPerson;

    /**
     * 运输信息
     */
    private String transportationInfo;

    /**
     * 运输方式：1-冷链运输，2-普通运输
     */
    private Integer transportationMode;

    /**
     * 运输车辆信息
     */
    private String vehicleInfo;

    /**
     * 运输司机
     */
    private String driverName;

    /**
     * 司机联系方式
     */
    private String driverContact;

    /**
     * 起点
     */
    private String startPoint;

    /**
     * 终点
     */
    private String endPoint;

    /**
     * 运输开始时间
     */
    private LocalDateTime transportationStartTime;

    /**
     * 运输结束时间
     */
    private LocalDateTime transportationEndTime;

    /**
     * 冷链温度（摄氏度）
     */
    private Double coldChainTemperature;

    /**
     * 冷链湿度（百分比）
     */
    private Double coldChainHumidity;

    /**
     * 实时位置
     */
    private String realTimeLocation;

    /**
     * 入库信息
     */
    private String inboundInfo;

    /**
     * 入库时间
     */
    private LocalDateTime inboundTime;

    /**
     * 入库负责人
     */
    private String inboundPerson;

    /**
     * 流通状态：0-未开始，1-进行中，2-已完成
     */
    private Integer status;

    /**
     * 备注信息
     */
    private String remark;
}
