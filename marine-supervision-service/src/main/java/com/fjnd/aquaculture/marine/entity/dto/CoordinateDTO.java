package com.fjnd.aquaculture.marine.entity.dto;

import lombok.Data;

/**
 * 坐标DTO
 * 用于表示地理坐标信息
 */
@Data
public class CoordinateDTO {
    /**
     * 经度
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 海拔高度（可选）
     */
    private Double altitude;

    /**
     * 坐标类型（WGS84、GCJ02等）
     */
    private String coordinateType;
}