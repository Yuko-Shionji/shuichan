package com.fjnd.aquaculture.marine.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 政策条款DTO
 */
@Data
public class PolicyClauseDTO {
    /**
     * 政策标题
     */
    private String policyTitle;

    /**
     * 政策文件编号
     */
    private String policyNumber;

    /**
     * 条款编号
     */
    private String clauseNumber;

    /**
     * 条款内容
     */
    private String clauseContent;

    /**
     * 适用违规类型（1-禁养区养殖，2-超密度养殖，3-违规用药，4-其他）
     */
    private Integer applicableIllegalType;

    /**
     * 适用禁养区类型（1-自然保护区，2-水源保护区，3-航道，4-其他）
     */
    private Integer applicableAreaType;

    /**
     * 处罚措施
     */
    private String penaltyMeasures;

    /**
     * 有效期开始日期
     */
    private LocalDateTime validStartDate;

    /**
     * 有效期结束日期
     */
    private LocalDateTime validEndDate;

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