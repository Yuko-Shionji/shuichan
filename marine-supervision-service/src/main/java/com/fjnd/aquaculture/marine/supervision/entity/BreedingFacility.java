package com.fjnd.aquaculture.marine.supervision.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 养殖设施实体类
 */
@TableName("breeding_facility")
public class BreedingFacility extends BaseEntity {

    /**
     * 设施名称
     */
    private String facilityName;

    /**
     * 设施类型：1-网箱，2-养殖池，3-增氧机，4-投喂机，5-其他
     */
    private Integer facilityType;

    /**
     * 设施编号
     */
    private String facilityCode;

    /**
     * 所属养殖区域ID
     */
    private Long areaId;

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 设施状态：0-停用，1-正常使用，2-维护中，3-故障
     */
    private Integer status;

    /**
     * 安全系数：0-100，数值越高越安全
     */
    private Integer safetyFactor;

    /**
     * 网箱破损程度：0-100，数值越高破损越严重
     */
    private Integer damageDegree;

    /**
     * 支架腐蚀程度：0-100，数值越高腐蚀越严重
     */
    private Integer corrosionDegree;

    /**
     * 上次检修时间
     */
    private LocalDateTime lastInspectionTime;

    /**
     * 下次检修时间
     */
    private LocalDateTime nextInspectionTime;

    /**
     * 检修计划内容
     */
    private String inspectionPlan;

    /**
     * 维保负责人
     */
    private String maintenancePerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 备注信息
     */
    private String remark;

    // Getters and Setters
    public String getFacilityName() {
        return facilityName;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    public Integer getFacilityType() {
        return facilityType;
    }

    public void setFacilityType(Integer facilityType) {
        this.facilityType = facilityType;
    }

    public String getFacilityCode() {
        return facilityCode;
    }

    public void setFacilityCode(String facilityCode) {
        this.facilityCode = facilityCode;
    }

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSafetyFactor() {
        return safetyFactor;
    }

    public void setSafetyFactor(Integer safetyFactor) {
        this.safetyFactor = safetyFactor;
    }

    public Integer getDamageDegree() {
        return damageDegree;
    }

    public void setDamageDegree(Integer damageDegree) {
        this.damageDegree = damageDegree;
    }

    public Integer getCorrosionDegree() {
        return corrosionDegree;
    }

    public void setCorrosionDegree(Integer corrosionDegree) {
        this.corrosionDegree = corrosionDegree;
    }

    public LocalDateTime getLastInspectionTime() {
        return lastInspectionTime;
    }

    public void setLastInspectionTime(LocalDateTime lastInspectionTime) {
        this.lastInspectionTime = lastInspectionTime;
    }

    public LocalDateTime getNextInspectionTime() {
        return nextInspectionTime;
    }

    public void setNextInspectionTime(LocalDateTime nextInspectionTime) {
        this.nextInspectionTime = nextInspectionTime;
    }

    public String getInspectionPlan() {
        return inspectionPlan;
    }

    public void setInspectionPlan(String inspectionPlan) {
        this.inspectionPlan = inspectionPlan;
    }

    public String getMaintenancePerson() {
        return maintenancePerson;
    }

    public void setMaintenancePerson(String maintenancePerson) {
        this.maintenancePerson = maintenancePerson;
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