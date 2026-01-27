package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 违规养殖实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_illegal_breeding")
public class IllegalBreeding extends BaseEntity {

    /**
     * 违规编号
     */
    private String illegalNo;

    /**
     * 违规类型（1：禁养区养殖，2：密度超限，3：未批先养，4：其他）
     */
    private Integer illegalType;

    /**
     * 地理坐标（PostGIS Geometry类型）
     */
    private String geometry;

    /**
     * 违规面积（平方米）
     */
    private Double illegalArea;

    /**
     * 违规程度（1：轻微，2：一般，3：严重）
     */
    private Integer severityLevel;

    /**
     * 发现时间
     */
    private LocalDateTime discoveryTime;

    /**
     * 发现方式（1：卫星影像，2：无人机航拍，3：人工巡查，4：群众举报）
     */
    private Integer discoveryMethod;

    /**
     * 处理状态（0：未处理，1：处理中，2：已处理，3：已结案）
     */
    private Integer handleStatus;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理人
     */
    private String handler;

    /**
     * 备注
     */
    private String remark;
}
