package com.fjnd.aquaculture.marine.supervision.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 违规养殖查询参数VO
 */
@Data
public class IllegalBreedingQueryVO {

    /**
     * 违规编号
     */
    private String illegalNo;

    /**
     * 违规类型（1：禁养区养殖，2：密度超限，3：未批先养，4：其他）
     */
    private Integer illegalType;

    /**
     * 违规程度（1：轻微，2：一般，3：严重）
     */
    private Integer severityLevel;

    /**
     * 发现方式（1：卫星影像，2：无人机航拍，3：人工巡查，4：群众举报）
     */
    private Integer discoveryMethod;

    /**
     * 处理状态（0：未处理，1：处理中，2：已处理，3：已结案）
     */
    private Integer handleStatus;

    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime endTime;

    /**
     * 区域ID
     */
    private String areaId;
}
