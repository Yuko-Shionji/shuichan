package com.fjnd.aquaculture.industry.service;

import com.fjnd.aquaculture.industry.entity.PolicyDocking;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 政策对接服务接口
 */
public interface PolicyDockingService extends IService<PolicyDocking> {

    /**
     * 根据政策类型查询政策列表
     */
    List<PolicyDocking> getByPolicyType(String policyType);

    /**
     * 获取最新政策列表
     */
    List<PolicyDocking> getLatestPolicies(Integer limit);

    /**
     * 搜索政策
     */
    List<PolicyDocking> searchPolicies(String keyword, String policyType);

    /**
     * 增加政策浏览量
     */
    Boolean increaseViewCount(Long policyId);

    /**
     * 收藏政策
     */
    Boolean collectPolicy(Long policyId, String userId);

    /**
     * 取消收藏政策
     */
    Boolean cancelCollectPolicy(Long policyId, String userId);

    /**
     * 判断政策是否已被收藏
     */
    Boolean isCollected(Long policyId, String userId);
}
