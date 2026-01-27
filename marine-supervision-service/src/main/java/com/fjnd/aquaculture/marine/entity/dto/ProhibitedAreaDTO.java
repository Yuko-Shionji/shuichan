package com.fjnd.aquaculture.marine.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 禁养区DTO
 */
@Data
public class ProhibitedAreaDTO {
    /**
     * 禁养区名称
     */
    private String areaName;

    /**
     * 禁养区类型（1-自然保护区，2-水源保护区，3-航道，4-其他）
     */
    private Integer areaType;

    /**
     * 边界坐标（JSON格式）
     */
    private String boundaryCoordinates;

    /**
     * 边界坐标列表（用于前端展示）
     */
    private List<CoordinateDTO> boundaryCoordinateList;

    /**
     * 面积（平方米）
     */
    private Double area;

    /**
     * 所属区域ID
     */
    private String regionId;

    /**
     * 所属区域名称
     */
    private String regionName;

    /**
     * 依据政策ID
     */
    private Long policyId;

    /**
     * 依据政策名称
     */
    private String policyName;

    /**
     * 依据政策条款
     */
    private String policyClause;

    /**
     * 状态（0-无效，1-有效）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}