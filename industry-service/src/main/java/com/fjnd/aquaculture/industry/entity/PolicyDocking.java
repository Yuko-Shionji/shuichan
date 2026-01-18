package com.fjnd.aquaculture.industry.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 政策对接实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_policy_docking")
public class PolicyDocking extends BaseEntity {

    /**
     * 政策标题
     */
    private String policyTitle;

    /**
     * 政策类型
     */
    private String policyType;

    /**
     * 政策文号
     */
    private String policyNumber;

    /**
     * 发布单位
     */
    private String publishUnit;

    /**
     * 发布时间
     */
    private LocalDate publishDate;

    /**
     * 政策内容
     */
    private String policyContent;

    /**
     * 政策附件URL
     */
    private String attachmentUrl;

    /**
     * 适用对象
     */
    private String applicableObject;

    /**
     * 政策状态（0：未发布，1：已发布，2：已过期）
     */
    private Integer status;

    /**
     * 有效期开始时间
     */
    private LocalDate validStartDate;

    /**
     * 有效期结束时间
     */
    private LocalDate validEndDate;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 收藏量
     */
    private Integer collectCount;
}
