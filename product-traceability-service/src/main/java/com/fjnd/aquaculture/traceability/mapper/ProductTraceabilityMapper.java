package com.fjnd.aquaculture.traceability.mapper;

import com.fjnd.aquaculture.traceability.entity.ProductTraceability;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品溯源Mapper接口
 */
public interface ProductTraceabilityMapper extends BaseMapper<ProductTraceability> {

    /**
     * 根据溯源码查询产品溯源信息
     */
    ProductTraceability selectByTraceabilityCode(@Param("traceabilityCode") String traceabilityCode);

    /**
     * 根据批次号查询产品溯源信息
     */
    ProductTraceability selectByBatchNumber(@Param("batchNumber") String batchNumber);

    /**
     * 查询养殖基地的所有产品溯源信息
     */
    List<ProductTraceability> selectByFarmId(@Param("farmId") Long farmId);

    /**
     * 更新产品溯源状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 更新产品溯源物流信息
     */
    int updateLogisticsInfo(@Param("id") Long id, @Param("logisticsInfo") String logisticsInfo);
}
