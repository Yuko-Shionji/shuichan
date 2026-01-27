package com.fjnd.aquaculture.industry.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.industry.entity.PolicyDocking;
import com.fjnd.aquaculture.industry.entity.PolicySubscription;
import com.fjnd.aquaculture.industry.service.PolicyDockingService;
import com.fjnd.aquaculture.industry.service.PolicySubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 政策对接管理Controller
 */
@RestController
@RequestMapping("/api/industry/policy-docking")
public class PolicyDockingController {

    @Autowired
    private PolicyDockingService policyDockingService;
    
    @Autowired
    private PolicySubscriptionService policySubscriptionService;

    /**
     * 根据政策类型查询政策列表
     */
    @GetMapping("/by-type")
    public Result<List<PolicyDocking>> getByPolicyType(@RequestParam String policyType) {
        List<PolicyDocking> policies = policyDockingService.getByPolicyType(policyType);
        return Result.success(policies);
    }

    /**
     * 获取最新政策列表
     */
    @GetMapping("/latest")
    public Result<List<PolicyDocking>> getLatestPolicies(@RequestParam(defaultValue = "10") Integer limit) {
        List<PolicyDocking> latestPolicies = policyDockingService.getLatestPolicies(limit);
        return Result.success(latestPolicies);
    }

    /**
     * 搜索政策
     */
    @GetMapping("/search")
    public Result<List<PolicyDocking>> searchPolicies(
            @RequestParam String keyword,
            @RequestParam(required = false) String policyType) {
        List<PolicyDocking> policies = policyDockingService.searchPolicies(keyword, policyType);
        return Result.success(policies);
    }

    /**
     * 增加政策浏览量
     */
    @PutMapping("/{policyId}/increase-view")
    public Result<Boolean> increaseViewCount(@PathVariable Long policyId) {
        Boolean result = policyDockingService.increaseViewCount(policyId);
        return Result.success(result);
    }

    /**
     * 收藏政策
     */
    @PostMapping("/collect")
    public Result<Boolean> collectPolicy(@RequestBody Map<String, Object> request) {
        Long policyId = Long.valueOf(request.get("policyId").toString());
        String userId = request.get("userId").toString();
        Boolean result = policyDockingService.collectPolicy(policyId, userId);
        return Result.success(result);
    }

    /**
     * 取消收藏政策
     */
    @PostMapping("/cancel-collect")
    public Result<Boolean> cancelCollectPolicy(@RequestBody Map<String, Object> request) {
        Long policyId = Long.valueOf(request.get("policyId").toString());
        String userId = request.get("userId").toString();
        Boolean result = policyDockingService.cancelCollectPolicy(policyId, userId);
        return Result.success(result);
    }

    /**
     * 判断政策是否已被收藏
     */
    @GetMapping("/{policyId}/is-collected")
    public Result<Boolean> isCollected(@PathVariable Long policyId, @RequestParam String userId) {
        Boolean result = policyDockingService.isCollected(policyId, userId);
        return Result.success(result);
    }
    
    /**
     * 订阅政策
     */
    @PostMapping("/subscribe")
    public Result<Boolean> subscribePolicy(@RequestBody PolicySubscription subscription) {
        Boolean result = policySubscriptionService.subscribe(subscription);
        return Result.success(result);
    }
    
    /**
     * 取消订阅政策
     */
    @PostMapping("/unsubscribe/{id}")
    public Result<Boolean> unsubscribePolicy(@PathVariable Long id) {
        Boolean result = policySubscriptionService.unsubscribe(id);
        return Result.success(result);
    }
    
    /**
     * 获取用户订阅列表
     */
    @GetMapping("/subscriptions/{userId}")
    public Result<List<PolicySubscription>> getUserSubscriptions(@PathVariable String userId) {
        List<PolicySubscription> subscriptions = policySubscriptionService.getByUserId(userId);
        return Result.success(subscriptions);
    }
    
    /**
     * 检查是否已订阅政策类型
     */
    @GetMapping("/is-subscribed")
    public Result<Boolean> isSubscribed(@RequestParam String userId, @RequestParam String policyType) {
        Boolean result = policySubscriptionService.isSubscribed(userId, policyType);
        return Result.success(result);
    }
}
