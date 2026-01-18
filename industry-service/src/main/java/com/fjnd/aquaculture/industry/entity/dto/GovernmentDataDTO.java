package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 政务数据基础DTO类
 */
@Data
public class GovernmentDataDTO {
    /**
     * 数据ID
     */
    private String dataId;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 来源系统
     */
    private String sourceSystem;

    /**
     * 数据状态
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 数据版本
     */
    private Integer version;
}