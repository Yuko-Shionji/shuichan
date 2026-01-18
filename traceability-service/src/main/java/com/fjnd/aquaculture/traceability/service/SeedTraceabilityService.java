package com.fjnd.aquaculture.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.traceability.entity.SeedTraceability;

import java.util.List;
import java.util.Map;

/**
 * 苗种溯源服务接口
 */
public interface SeedTraceabilityService extends IService<SeedTraceability> {

    /**
     * 根据批次号查询苗种溯源信息
     */
    SeedTraceability queryByBatchNo(String batchNo);

    /**
     * 记录苗种入库信息
     */
    Boolean recordSeedStorage(SeedTraceability seedTraceability);

    /**
     * 查询养殖区域的苗种信息
     */
    List<SeedTraceability> queryByAreaId(String areaId);
    
    /**
     * 查询养殖区域的苗种溯源信息（返回Map格式用于全流程溯源）
     */
    List<Map<String, Object>> queryTraceByAreaId(String areaId);
}
