package com.fjnd.aquaculture.industry.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.industry.entity.FinancialInsurance;
import com.fjnd.aquaculture.industry.mapper.FinancialInsuranceMapper;
import com.fjnd.aquaculture.industry.service.FinancialInsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * 金融保险服务实现类
 */
@Service
public class FinancialInsuranceServiceImpl extends ServiceImpl<FinancialInsuranceMapper, FinancialInsurance> implements FinancialInsuranceService {

    private static final Logger log = LoggerFactory.getLogger(FinancialInsuranceServiceImpl.class);

    @Autowired
    private FinancialInsuranceMapper financialInsuranceMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String HOT_SERVICES_KEY = "financial_hot_services";
    private static final String SERVICE_BY_TYPE_KEY_PREFIX = "financial_service_by_type_";
    private static final long CACHE_EXPIRE_TIME = 3600L;

    /**
     * 根据服务类型查询金融保险服务
     */
    @Override
    public List<FinancialInsurance> getByServiceType(String serviceType) {
        // 构建缓存键
        String cacheKey = SERVICE_BY_TYPE_KEY_PREFIX + serviceType;
        
        // 先从Redis缓存获取
        List<FinancialInsurance> services = (List<FinancialInsurance>) redisTemplate.opsForValue().get(cacheKey);
        
        if (services == null) {
            // 缓存不存在，从数据库查询
            services = financialInsuranceMapper.selectByServiceType(serviceType);
            // 存入缓存，设置过期时间
            redisTemplate.opsForValue().set(cacheKey, services, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        
        return services;
    }

    /**
     * 获取热门金融保险服务
     */
    @Override
    public List<FinancialInsurance> getHotServices() {
        // 先从Redis缓存获取
        List<FinancialInsurance> hotServices = (List<FinancialInsurance>) redisTemplate.opsForValue().get(HOT_SERVICES_KEY);
        
        if (hotServices == null) {
            // 缓存不存在，从数据库查询
            hotServices = financialInsuranceMapper.selectHotServices();
            // 存入缓存，设置过期时间
            redisTemplate.opsForValue().set(HOT_SERVICES_KEY, hotServices, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        
        return hotServices;
    }

    /**
     * 一键申请金融保险服务
     */
    @Override
    public Boolean applyService(Long serviceId, String userId, Map<String, Object> applicationData) {
        try {
            // 这里简化实现，实际项目中应该保存申请记录到数据库
            log.info("用户 {} 申请金融保险服务 {}，申请数据: {}", userId, serviceId, applicationData);
            
            // 可以在这里调用第三方API或发送申请信息到相关机构
            
            return true;
        } catch (Exception e) {
            log.error("申请金融保险服务失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取申请记录
     */
    @Override
    public List<Map<String, Object>> getApplicationRecords(String userId) {
        try {
            // 这里简化实现，实际项目中应该从数据库查询申请记录
            log.info("获取用户 {} 的金融保险申请记录", userId);
            
            // 模拟返回申请记录
            List<Map<String, Object>> records = new ArrayList<>();
            Map<String, Object> record1 = new HashMap<>();
            record1.put("id", 1L);
            record1.put("serviceId", 1L);
            record1.put("serviceName", "水产养殖保险");
            record1.put("serviceType", "insurance");
            record1.put("applicationTime", "2026-01-01 10:00:00");
            record1.put("status", "pending");
            records.add(record1);
            
            Map<String, Object> record2 = new HashMap<>();
            record2.put("id", 2L);
            record2.put("serviceId", 2L);
            record2.put("serviceName", "水产养殖贷款");
            record2.put("serviceType", "loan");
            record2.put("applicationTime", "2026-01-05 14:30:00");
            record2.put("status", "approved");
            records.add(record2);
            
            return records;
        } catch (Exception e) {
            log.error("获取申请记录失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}
