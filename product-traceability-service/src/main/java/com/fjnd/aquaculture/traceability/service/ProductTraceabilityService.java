package com.fjnd.aquaculture.traceability.service;

import com.fjnd.aquaculture.traceability.entity.ProductTraceability;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 产品溯源服务接口
 */
public interface ProductTraceabilityService extends IService<ProductTraceability> {

    /**
     * 根据溯源码查询产品溯源信息
     */
    ProductTraceability getByTraceabilityCode(String traceabilityCode);

    /**
     * 根据批次号查询产品溯源信息
     */
    ProductTraceability getByBatchNumber(String batchNumber);

    /**
     * 查询养殖基地的所有产品溯源信息
     */
    List<ProductTraceability> getByFarmId(Long farmId);

    /**
     * 更新产品溯源状态
     */
    Boolean updateStatus(Long id, Integer status);

    /**
     * 创建产品溯源信息
     */
    ProductTraceability createTraceability(ProductTraceability traceability);

    /**
     * 更新产品溯源物流信息
     */
    Boolean updateLogisticsInfo(Long id, String logisticsInfo);

    /**
     * 生成溯源码
     */
    String generateTraceabilityCode(ProductTraceability traceability);
}
