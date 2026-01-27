package com.fjnd.aquaculture.industry.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 政策订阅实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_policy_subscription")
public class PolicySubscription extends BaseEntity {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 政策类型
     */
    private String policyType;
    
    /**
     * 订阅关键词
     */
    private String keywords;
    
    /**
     * 通知方式（1：站内信，2：短信，3：邮件）
     */
    private Integer notificationMethod;
    
    /**
     * 订阅状态（0：已取消，1：已订阅）
     */
    private Integer status;
}
