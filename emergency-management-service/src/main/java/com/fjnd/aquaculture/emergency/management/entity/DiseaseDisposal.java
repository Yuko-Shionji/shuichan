package com.fjnd.aquaculture.emergency.management.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 病害处置实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_disease_disposal")
@Schema(description = "")
public class DiseaseDisposal extends BaseEntity {

    /**
     * 处置编号
     */
    private String disposalNo;

    /**
     * 病害类型
     */
    private String diseaseType;

    /**
     * 发生区域
     */
    private String occurrenceArea;

    /**
     * 发生时间
     */
    private LocalDateTime occurrenceTime;

    /**
     * 病害描述
     */
    private String diseaseDescription;

    /**
     * 处置方案
     */
    private String disposalPlan;

    /**
     * 处置状态（0：未处置，1：处置中，2：已完成）
     */
    private Integer disposalStatus;

    /**
     * 处置结果
     */
    private String disposalResult;

    /**
     * 处置时间
     */
    private LocalDateTime disposalTime;

    /**
     * 处置人
     */
    private String disposer;

    /**
     * 损失评估
     */
    private String lossAssessment;

    /**
     * 预防措施
     */
    private String preventionMeasures;

    public String getDisposalNo() {
        return disposalNo;
    }

    public void setDisposalNo(String disposalNo) {
        this.disposalNo = disposalNo;
    }

    public String getDiseaseType() {
        return diseaseType;
    }

    public void setDiseaseType(String diseaseType) {
        this.diseaseType = diseaseType;
    }

    public String getOccurrenceArea() {
        return occurrenceArea;
    }

    public void setOccurrenceArea(String occurrenceArea) {
        this.occurrenceArea = occurrenceArea;
    }

    public LocalDateTime getOccurrenceTime() {
        return occurrenceTime;
    }

    public void setOccurrenceTime(LocalDateTime occurrenceTime) {
        this.occurrenceTime = occurrenceTime;
    }

    public String getDiseaseDescription() {
        return diseaseDescription;
    }

    public void setDiseaseDescription(String diseaseDescription) {
        this.diseaseDescription = diseaseDescription;
    }

    public String getDisposalPlan() {
        return disposalPlan;
    }

    public void setDisposalPlan(String disposalPlan) {
        this.disposalPlan = disposalPlan;
    }

    public Integer getDisposalStatus() {
        return disposalStatus;
    }

    public void setDisposalStatus(Integer disposalStatus) {
        this.disposalStatus = disposalStatus;
    }

    public String getDisposalResult() {
        return disposalResult;
    }

    public void setDisposalResult(String disposalResult) {
        this.disposalResult = disposalResult;
    }

    public LocalDateTime getDisposalTime() {
        return disposalTime;
    }

    public void setDisposalTime(LocalDateTime disposalTime) {
        this.disposalTime = disposalTime;
    }

    public String getDisposer() {
        return disposer;
    }

    public void setDisposer(String disposer) {
        this.disposer = disposer;
    }

    public String getLossAssessment() {
        return lossAssessment;
    }

    public void setLossAssessment(String lossAssessment) {
        this.lossAssessment = lossAssessment;
    }

    public String getPreventionMeasures() {
        return preventionMeasures;
    }

    public void setPreventionMeasures(String preventionMeasures) {
        this.preventionMeasures = preventionMeasures;
    }
}
