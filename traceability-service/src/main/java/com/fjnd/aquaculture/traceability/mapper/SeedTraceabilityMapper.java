package com.fjnd.aquaculture.traceability.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.traceability.entity.SeedTraceability;
import org.apache.ibatis.annotations.Mapper;

/**
 * 苗种溯源Mapper接口
 */
@Mapper
public interface SeedTraceabilityMapper extends BaseMapper<SeedTraceability> {

    /**
     * 根据批次号查询苗种溯源信息
     */
    SeedTraceability selectByBatchNo(String batchNo);

    /**
     * 根据养殖区域ID查询苗种溯源信息
     */
    java.util.List<SeedTraceability> selectByAreaId(String areaId);
}
