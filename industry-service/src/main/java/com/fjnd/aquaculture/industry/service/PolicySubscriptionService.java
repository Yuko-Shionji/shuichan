package com.fjnd.aquaculture.industry.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.industry.entity.PolicySubscription;
import java.util.List;

/**
 * 政策订阅服务接口
 */
public interface PolicySubscriptionService extends IService<PolicySubscription> {
    
    /**
     * 订阅政策
     * @param subscription 订阅信息
     * @return 订阅结果
     */
    boolean subscribe(PolicySubscription subscription);
    
    /**
     * 取消订阅政策
     * @param id 订阅ID
     * @return 取消结果
     */
    boolean unsubscribe(Long id);
    
    /**
     * 根据用户ID获取订阅列表
     * @param userId 用户ID
     * @return 订阅列表
     */
    List<PolicySubscription> getByUserId(String userId);
    
    /**
     * 根据政策类型获取订阅列表
     * @param policyType 政策类型
     * @return 订阅列表
     */
    List<PolicySubscription> getByPolicyType(String policyType);
    
    /**
     * 检查用户是否已订阅该政策类型
     * @param userId 用户ID
     * @param policyType 政策类型
     * @return 是否已订阅
     */
    boolean isSubscribed(String userId, String policyType);
}
