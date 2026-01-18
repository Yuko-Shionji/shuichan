package com.fjnd.aquaculture.industry.mapper;

import com.fjnd.aquaculture.industry.entity.PolicyDocking;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 政策对接Mapper接口
 */
public interface PolicyDockingMapper extends BaseMapper<PolicyDocking> {

    /**
     * 根据政策类型查询政策列表
     */
    List<PolicyDocking> selectByPolicyType(@Param("policyType") String policyType);

    /**
     * 获取最新政策列表
     */
    List<PolicyDocking> selectLatestPolicies(@Param("limit") Integer limit);

    /**
     * 根据关键词和政策类型搜索政策
     */
    List<PolicyDocking> selectByKeywordAndType(@Param("keyword") String keyword, @Param("policyType") String policyType);

    /**
     * 增加政策浏览量
     */
    int increaseViewCount(@Param("id") Long id);
}
