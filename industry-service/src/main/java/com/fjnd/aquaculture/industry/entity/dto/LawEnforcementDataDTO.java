package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 渔业执法数据DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LawEnforcementDataDTO extends GovernmentDataDTO {
    /**
     * 执法编号
     */
    private String enforcementNumber;

    /**
     * 执法日期
     */
    private LocalDate enforcementDate;

    /**
     * 执法人员
     */
    private String enforcementOfficers;

    /**
     * 违规单位/个人
     */
    private String illegalParty;

    /**
     * 违规类型
     */
    private String illegalType;

    /**
     * 违规地点
     */
    private String illegalLocation;

    /**
     * 违规内容
     */
    private String illegalContent;

    /**
     * 处罚措施
     */
    private String penaltyMeasures;

    /**
     * 处罚金额（元）
     */
    private Double penaltyAmount;

    /**
     * 执行状态
     */
    private String executionStatus;

    /**
     * 执法机关
     */
    private String enforcementAuthority;

    /**
     * 备注
     */
    private String remarks;
}