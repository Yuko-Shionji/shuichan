package com.fjnd.aquaculture.emergency.management.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 执法调度实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_law_enforcement_dispatch")
@Schema(description = "")
public class LawEnforcementDispatch extends BaseEntity {

    /**
     * 调度编号
     */
    private String dispatchNo;

    /**
     * 违规类型
     */
    private String violationType;

    /**
     * 违规地点
     */
    private String violationLocation;

    /**
     * 违规描述
     */
    private String violationDescription;

    /**
     * 调度时间
     */
    private LocalDateTime dispatchTime;

    /**
     * 执法人员
     */
    private String lawEnforcer;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 执法车辆/船只
     */
    private String vehicle;

    /**
     * 调度状态（0：未调度，1：已调度，2：已完成）
     */
    private Integer dispatchStatus;

    /**
     * 执法结果
     */
    private String enforcementResult;

    /**
     * 执法时间
     */
    private LocalDateTime enforcementTime;

    /**
     * 执法记录
     */
    private String enforcementRecord;

    /**
     * 处理意见
     */
    private String handlingOpinion;

    public String getDispatchNo() {
        return dispatchNo;
    }

    public void setDispatchNo(String dispatchNo) {
        this.dispatchNo = dispatchNo;
    }

    public String getViolationType() {
        return violationType;
    }

    public void setViolationType(String violationType) {
        this.violationType = violationType;
    }

    public String getViolationLocation() {
        return violationLocation;
    }

    public void setViolationLocation(String violationLocation) {
        this.violationLocation = violationLocation;
    }

    public String getViolationDescription() {
        return violationDescription;
    }

    public void setViolationDescription(String violationDescription) {
        this.violationDescription = violationDescription;
    }

    public LocalDateTime getDispatchTime() {
        return dispatchTime;
    }

    public void setDispatchTime(LocalDateTime dispatchTime) {
        this.dispatchTime = dispatchTime;
    }

    public String getLawEnforcer() {
        return lawEnforcer;
    }

    public void setLawEnforcer(String lawEnforcer) {
        this.lawEnforcer = lawEnforcer;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getVehicle() {
        return vehicle;
    }

    public void setVehicle(String vehicle) {
        this.vehicle = vehicle;
    }

    public Integer getDispatchStatus() {
        return dispatchStatus;
    }

    public void setDispatchStatus(Integer dispatchStatus) {
        this.dispatchStatus = dispatchStatus;
    }

    public String getEnforcementResult() {
        return enforcementResult;
    }

    public void setEnforcementResult(String enforcementResult) {
        this.enforcementResult = enforcementResult;
    }

    public LocalDateTime getEnforcementTime() {
        return enforcementTime;
    }

    public void setEnforcementTime(LocalDateTime enforcementTime) {
        this.enforcementTime = enforcementTime;
    }

    public String getEnforcementRecord() {
        return enforcementRecord;
    }

    public void setEnforcementRecord(String enforcementRecord) {
        this.enforcementRecord = enforcementRecord;
    }

    public String getHandlingOpinion() {
        return handlingOpinion;
    }

    public void setHandlingOpinion(String handlingOpinion) {
        this.handlingOpinion = handlingOpinion;
    }
}
