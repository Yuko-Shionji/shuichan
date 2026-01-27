package com.fjnd.aquaculture.industry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.industry.entity.PolicySubscription;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 政策订阅Mapper接口
 */
public interface PolicySubscriptionMapper extends BaseMapper<PolicySubscription> {
    
    /**
     * 根据用户ID查询订阅列表
     * @param userId 用户ID
     * @return 订阅列表
     */
    List<PolicySubscription> selectByUserId(String userId);
    
    /**
     * 根据政策类型查询订阅列表
     * @param policyType 政策类型
     * @return 订阅列表
     */
    List<PolicySubscription> selectByPolicyType(String policyType);
    
    /**
     * 根据用户ID和政策类型查询订阅
     * @param userId 用户ID
     * @param policyType 政策类型
     * @return 订阅信息
     */
    PolicySubscription selectByUserIdAndPolicyType(@Param("userId") String userId, @Param("policyType") String policyType);
    
    /**
     * 根据用户ID和关键词查询订阅
     * @param userId 用户ID
     * @param keywords 关键词
     * @return 订阅信息
     */
    PolicySubscription selectByUserIdAndKeywords(@Param("userId") String userId, @Param("keywords") String keywords);
}
