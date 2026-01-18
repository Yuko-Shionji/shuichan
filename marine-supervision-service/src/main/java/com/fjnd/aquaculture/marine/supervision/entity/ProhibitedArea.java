package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 禁养区实体类
 */
@TableName("prohibited_area")
public class ProhibitedArea extends BaseEntity {

    /**
     * 禁养区名称
     */
    private String areaName;

    /**
     * 禁养区类型：1-自然保护区，2-水源保护区，3-航道，4-军事禁区，5-其他
     */
    private Integer areaType;

    /**
     * 禁养区描述
     */
    private String description;

    /**
     * 边界坐标（JSON格式，包含多个经纬度点）
     */
    private String boundaryCoordinates;

    /**
     * 禁养区面积（平方米）
     */
    private Double area;

    /**
     * 禁养开始时间
     */
    private String startTime;

    /**
     * 禁养结束时间
     */
    private String endTime;

    /**
     * 禁养区状态：0-无效，1-有效
     */
    private Integer status;

    /**
     * 所属行政区划
     */
    private String administrativeDivision;

    /**
     * 监管单位
     */
    private String regulatoryUnit;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 备注信息
     */
    private String remark;

    // Getters and Setters
    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public Integer getAreaType() {
        return areaType;
    }

    public void setAreaType(Integer areaType) {
        this.areaType = areaType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBoundaryCoordinates() {
        return boundaryCoordinates;
    }

    public void setBoundaryCoordinates(String boundaryCoordinates) {
        this.boundaryCoordinates = boundaryCoordinates;
    }

    public Double getArea() {
        return area;
    }

    public void setArea(Double area) {
        this.area = area;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getAdministrativeDivision() {
        return administrativeDivision;
    }

    public void setAdministrativeDivision(String administrativeDivision) {
        this.administrativeDivision = administrativeDivision;
    }

    public String getRegulatoryUnit() {
        return regulatoryUnit;
    }

    public void setRegulatoryUnit(String regulatoryUnit) {
        this.regulatoryUnit = regulatoryUnit;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}