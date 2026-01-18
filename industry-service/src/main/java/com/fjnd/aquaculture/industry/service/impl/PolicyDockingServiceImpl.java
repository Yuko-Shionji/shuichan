package com.fjnd.aquaculture.industry.service.impl;

import com.fjnd.aquaculture.industry.entity.PolicyDocking;
import com.fjnd.aquaculture.industry.mapper.PolicyDockingMapper;
import com.fjnd.aquaculture.industry.service.PolicyDockingService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 政策对接服务实现类
 */
@Service
public class PolicyDockingServiceImpl extends ServiceImpl<PolicyDockingMapper, PolicyDocking>
        implements PolicyDockingService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private PolicyDockingMapper policyDockingMapper;

    private static final String LATEST_POLICIES_KEY = "industry:policy:docking:latest";
    private static final long LATEST_POLICIES_EXPIRE = 2; // 2 hours

    @Override
    public List<PolicyDocking> getByPolicyType(String policyType) {
        // Get by policy type from database
        return policyDockingMapper.selectByPolicyType(policyType);
    }

    @Override
    public List<PolicyDocking> getLatestPolicies(Integer limit) {
        // Try to get from Redis cache first
        List<PolicyDocking> latestPolicies = (List<PolicyDocking>) redisTemplate.opsForValue().get(LATEST_POLICIES_KEY);
        if (latestPolicies != null && !latestPolicies.isEmpty()) {
            // Return the first 'limit' policies if cached list is larger than requested
            if (latestPolicies.size() > limit) {
                return latestPolicies.subList(0, limit);
            }
            return latestPolicies;
        }

        // If not in cache, get from database (order by release time descending)
        latestPolicies = policyDockingMapper.selectLatestPolicies(limit);

        // Cache the result
        if (latestPolicies != null && !latestPolicies.isEmpty()) {
            redisTemplate.opsForValue().set(LATEST_POLICIES_KEY, latestPolicies, LATEST_POLICIES_EXPIRE, TimeUnit.HOURS);
        } else {
            // Return empty list if no latest policies
            latestPolicies = new ArrayList<>();
        }

        return latestPolicies;
    }

    @Override
    public List<PolicyDocking> searchPolicies(String keyword, String policyType) {
        // Search policies from database by keyword and optional policy type
        return policyDockingMapper.selectByKeywordAndType(keyword, policyType);
    }

    @Override
    public Boolean increaseViewCount(Long policyId) {
        // Increase view count in database
        int result = policyDockingMapper.increaseViewCount(policyId);

        return result > 0;
    }

    @Override
    public Boolean collectPolicy(Long policyId, String userId) {
        // In a real system, we would save the collection record in a user_policy_collection table
        // For now, we'll just return true as a success indicator
        return true;
    }

    @Override
    public Boolean cancelCollectPolicy(Long policyId, String userId) {
        // In a real system, we would delete the collection record from the user_policy_collection table
        // For now, we'll just return true as a success indicator
        return true;
    }

    @Override
    public Boolean isCollected(Long policyId, String userId) {
        // In a real system, we would check if the policy is collected by the user in the user_policy_collection table
        // For now, we'll just return false as a default
        return false;
    }
}
