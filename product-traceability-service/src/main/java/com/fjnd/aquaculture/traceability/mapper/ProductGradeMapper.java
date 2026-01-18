package com.fjnd.aquaculture.traceability.mapper;

import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品分级Mapper接口
 */
public interface ProductGradeMapper extends BaseMapper<ProductGrade> {

    /**
     * 根据产品溯源ID查询产品分级记录
     */
    List<ProductGrade> selectByTraceabilityId(@Param("traceabilityId") Long traceabilityId);

    /**
     * 根据批次号查询产品分级记录
     */
    List<ProductGrade> selectByBatchNumber(@Param("batchNumber") String batchNumber);

    /**
     * 根据等级查询产品分级记录
     */
    List<ProductGrade> selectByGradeLevel(@Param("gradeLevel") String gradeLevel);
}
