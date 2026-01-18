package com.fjnd.aquaculture.emergency.management.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 灾害预警实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_disaster_warning")
@Schema(description = "")
public class DisasterWarning extends BaseEntity {

    /**
     * 预警编号
     */
    private String warningNo;

    /**
     * 灾害类型（台风、寒潮、赤潮等）
     */
    private String disasterType;

    /**
     * 预警等级（1：蓝色，2：黄色，3：橙色，4：红色）
     */
    private Integer warningLevel;

    /**
     * 预警内容
     */
    private String warningContent;

    /**
     * 预警发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 预警发布单位
     */
    private String publishUnit;

    /**
     * 影响区域
     */
    private String affectedArea;

    /**
     * 预计影响时间
     */
    private LocalDateTime expectedTime;

    /**
     * 应对措施
     */
    private String responseMeasures;

    /**
     * 预警状态（0：未发布，1：已发布，2：已解除）
     */
    private Integer status;

    /**
     * 解除时间
     */
    private LocalDateTime releaseTime;

    public String getWarningNo() {
        return warningNo;
    }

    public void setWarningNo(String warningNo) {
        this.warningNo = warningNo;
    }

    public String getDisasterType() {
        return disasterType;
    }

    public void setDisasterType(String disasterType) {
        this.disasterType = disasterType;
    }

    public Integer getWarningLevel() {
        return warningLevel;
    }

    public void setWarningLevel(Integer warningLevel) {
        this.warningLevel = warningLevel;
    }

    public String getWarningContent() {
        return warningContent;
    }

    public void setWarningContent(String warningContent) {
        this.warningContent = warningContent;
    }

    public LocalDateTime getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(LocalDateTime publishTime) {
        this.publishTime = publishTime;
    }

    public String getPublishUnit() {
        return publishUnit;
    }

    public void setPublishUnit(String publishUnit) {
        this.publishUnit = publishUnit;
    }

    public String getAffectedArea() {
        return affectedArea;
    }

    public void setAffectedArea(String affectedArea) {
        this.affectedArea = affectedArea;
    }

    public LocalDateTime getExpectedTime() {
        return expectedTime;
    }

    public void setExpectedTime(LocalDateTime expectedTime) {
        this.expectedTime = expectedTime;
    }

    public String getResponseMeasures() {
        return responseMeasures;
    }

    public void setResponseMeasures(String responseMeasures) {
        this.responseMeasures = responseMeasures;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getReleaseTime() {
        return releaseTime;
    }

    public void setReleaseTime(LocalDateTime releaseTime) {
        this.releaseTime = releaseTime;
    }
}
