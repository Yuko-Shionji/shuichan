package com.fjnd.aquaculture.traceability.mapper;

import com.fjnd.aquaculture.traceability.entity.QualityInspection;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 质量检测Mapper接口
 */
public interface QualityInspectionMapper extends BaseMapper<QualityInspection> {

    /**
     * 根据产品溯源ID查询质量检测记录
     */
    List<QualityInspection> selectByTraceabilityId(@Param("traceabilityId") Long traceabilityId);

    /**
     * 根据批次号查询质量检测记录
     */
    List<QualityInspection> selectByBatchNumber(@Param("batchNumber") String batchNumber);
}
