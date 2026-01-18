package com.fjnd.aquaculture.industry.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.industry.entity.PolicySubscription;
import com.fjnd.aquaculture.industry.mapper.PolicySubscriptionMapper;
import com.fjnd.aquaculture.industry.service.PolicySubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 政策订阅服务实现类
 */
@Service
public class PolicySubscriptionServiceImpl extends ServiceImpl<PolicySubscriptionMapper, PolicySubscription> implements PolicySubscriptionService {
    
    @Autowired
    private PolicySubscriptionMapper policySubscriptionMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String USER_SUBSCRIPTIONS_KEY_PREFIX = "policy_subscriptions_user_";
    private static final String POLICY_TYPE_SUBSCRIPTIONS_KEY_PREFIX = "policy_subscriptions_type_";
    private static final long CACHE_EXPIRE_TIME = 3600L; // 缓存过期时间，单位：秒
    
    @Override
    public boolean subscribe(PolicySubscription subscription) {
        // 设置默认状态为已订阅
        subscription.setStatus(1);
        
        // 检查是否已存在相同的订阅
        PolicySubscription existingSubscription = policySubscriptionMapper.selectByUserIdAndPolicyType(
            subscription.getUserId(), subscription.getPolicyType());
            
        if (existingSubscription != null) {
            // 如果已存在，更新订阅信息
            existingSubscription.setKeywords(subscription.getKeywords());
            existingSubscription.setNotificationMethod(subscription.getNotificationMethod());
            existingSubscription.setStatus(1); // 恢复订阅状态
            int result = policySubscriptionMapper.updateById(existingSubscription);
            
            // 清除缓存
            clearCache(subscription.getUserId(), subscription.getPolicyType());
            
            return result > 0;
        } else {
            // 如果不存在，添加新订阅
            int result = policySubscriptionMapper.insert(subscription);
            
            // 清除缓存
            clearCache(subscription.getUserId(), subscription.getPolicyType());
            
            return result > 0;
        }
    }
    
    @Override
    public boolean unsubscribe(Long id) {
        // 查询订阅信息
        PolicySubscription subscription = policySubscriptionMapper.selectById(id);
        if (subscription == null) {
            return false;
        }
        
        // 设置状态为已取消
        subscription.setStatus(0);
        int result = policySubscriptionMapper.updateById(subscription);
        
        // 清除缓存
        clearCache(subscription.getUserId(), subscription.getPolicyType());
        
        return result > 0;
    }
    
    @Override
    public List<PolicySubscription> getByUserId(String userId) {
        String cacheKey = USER_SUBSCRIPTIONS_KEY_PREFIX + userId;
        List<PolicySubscription> subscriptions = (List<PolicySubscription>) redisTemplate.opsForValue().get(cacheKey);
        if (subscriptions != null) {
            return subscriptions;
        }
        
        // 如果缓存中没有，从数据库查询
        subscriptions = policySubscriptionMapper.selectByUserId(userId);
        if (subscriptions != null) {
            // 将结果存入缓存
            redisTemplate.opsForValue().set(cacheKey, subscriptions, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        return subscriptions;
    }
    
    @Override
    public List<PolicySubscription> getByPolicyType(String policyType) {
        String cacheKey = POLICY_TYPE_SUBSCRIPTIONS_KEY_PREFIX + policyType;
        List<PolicySubscription> subscriptions = (List<PolicySubscription>) redisTemplate.opsForValue().get(cacheKey);
        if (subscriptions != null) {
            return subscriptions;
        }
        
        // 如果缓存中没有，从数据库查询
        subscriptions = policySubscriptionMapper.selectByPolicyType(policyType);
        if (subscriptions != null) {
            // 将结果存入缓存
            redisTemplate.opsForValue().set(cacheKey, subscriptions, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        return subscriptions;
    }
    
    @Override
    public boolean isSubscribed(String userId, String policyType) {
        PolicySubscription subscription = policySubscriptionMapper.selectByUserIdAndPolicyType(userId, policyType);
        return subscription != null && subscription.getStatus() == 1;
    }
    
    /**
     * 清除相关缓存
     */
    private void clearCache(String userId, String policyType) {
        // 清除用户订阅缓存
        String userCacheKey = USER_SUBSCRIPTIONS_KEY_PREFIX + userId;
        redisTemplate.delete(userCacheKey);
        
        // 清除政策类型订阅缓存
        String typeCacheKey = POLICY_TYPE_SUBSCRIPTIONS_KEY_PREFIX + policyType;
        redisTemplate.delete(typeCacheKey);
    }
}
