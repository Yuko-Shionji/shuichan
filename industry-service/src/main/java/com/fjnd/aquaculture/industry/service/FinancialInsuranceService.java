package com.fjnd.aquaculture.industry.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.industry.entity.FinancialInsurance;

import java.util.List;
import java.util.Map;

/**
 * 金融保险服务接口
 */
public interface FinancialInsuranceService extends IService<FinancialInsurance> {

    /**
     * 根据服务类型查询金融保险服务
     */
    List<FinancialInsurance> getByServiceType(String serviceType);

    /**
     * 获取热门金融保险服务
     */
    List<FinancialInsurance> getHotServices();

    /**
     * 一键申请金融保险服务
     */
    Boolean applyService(Long serviceId, String userId, Map<String, Object> applicationData);

    /**
     * 获取申请记录
     */
    List<Map<String, Object>> getApplicationRecords(String userId);
}
