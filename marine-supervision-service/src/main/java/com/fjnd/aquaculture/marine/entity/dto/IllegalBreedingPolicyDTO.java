package com.fjnd.aquaculture.marine.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 违规养殖政策关联DTO
 * 用于关联违规养殖行为与相关政策条款
 */
@Data
public class IllegalBreedingPolicyDTO {
    /**
     * 违规养殖ID
     */
    private Long illegalBreedingId;

    /**
     * 违规养殖编号
     */
    private String illegalNo;

    /**
     * 违规类型（1-禁养区养殖，2-超密度养殖，3-违规用药，4-其他）
     */
    private Integer illegalType;

    /**
     * 违规地点
     */
    private String illegalLocation;

    /**
     * 违规坐标JSON
     */
    private String geometry;

    /**
     * 涉及的禁养区ID
     */
    private Long prohibitedAreaId;

    /**
     * 涉及的禁养区名称
     */
    private String prohibitedAreaName;

    /**
     * 关联的政策条款ID列表
     */
    private List<Long> policyClauseIds;

    /**
     * 关联的政策条款列表
     */
    private List<PolicyClauseDTO> policyClauses;

    /**
     * 关联状态（0-待关联，1-已关联，2-已解除关联）
     */
    private Integer linkStatus;

    /**
     * 关联时间
     */
    private LocalDateTime linkTime;

    /**
     * 关联人
     */
    private String linkBy;

    /**
     * 备注
     */
    private String remarks;
}