package com.fjnd.aquaculture.traceability.service;

import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 产品分级服务接口
 */
public interface ProductGradeService extends IService<ProductGrade> {

    /**
     * 根据产品溯源ID查询产品分级记录
     */
    List<ProductGrade> getByTraceabilityId(Long traceabilityId);

    /**
     * 根据批次号查询产品分级记录
     */
    List<ProductGrade> getByBatchNumber(String batchNumber);

    /**
     * 根据等级查询产品分级记录
     */
    List<ProductGrade> getByGradeLevel(String gradeLevel);

    /**
     * 创建产品分级记录
     */
    ProductGrade createGrade(ProductGrade grade);

    /**
     * 更新产品分级记录
     */
    Boolean updateGrade(ProductGrade grade);

    /**
     * 批量生成产品分级记录
     */
    List<ProductGrade> batchGenerateGrades(List<ProductGrade> gradeList);
}
