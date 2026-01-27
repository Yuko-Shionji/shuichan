package com.fjnd.aquaculture.traceability.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品分级Mapper接口
 */
@Mapper
public interface ProductGradeMapper extends BaseMapper<ProductGrade> {

    /**
     * 根据溯源码查询产品分级信息
     */
    ProductGrade selectByTraceabilityCode(String traceabilityCode);

    /**
     * 根据产品等级查询产品
     */
    java.util.List<ProductGrade> selectByProductGrade(String productGrade);
}
