package com.fjnd.aquaculture.traceability.service.impl;

import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.fjnd.aquaculture.traceability.mapper.ProductGradeMapper;
import com.fjnd.aquaculture.traceability.service.ProductGradeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 产品分级服务实现类
 */
@Service
public class ProductGradeServiceImpl extends ServiceImpl<ProductGradeMapper, ProductGrade>
        implements ProductGradeService {

    @Autowired
    private ProductGradeMapper productGradeMapper;

    @Override
    public List<ProductGrade> getByTraceabilityId(Long traceabilityId) {
        // Get product grade records by traceability ID from database
        return productGradeMapper.selectByTraceabilityId(traceabilityId);
    }

    @Override
    public List<ProductGrade> getByBatchNumber(String batchNumber) {
        // Get product grade records by batch number from database
        return productGradeMapper.selectByBatchNumber(batchNumber);
    }

    @Override
    public List<ProductGrade> getByGradeLevel(String gradeLevel) {
        // Get product grade records by grade level from database
        return productGradeMapper.selectByGradeLevel(gradeLevel);
    }

    @Override
    public ProductGrade createGrade(ProductGrade grade) {
        // Save product grade record to database
        this.save(grade);
        return grade;
    }

    @Override
    public Boolean updateGrade(ProductGrade grade) {
        // Update product grade record in database
        int result = this.updateById(grade);
        return result > 0;
    }

    @Override
    public List<ProductGrade> batchGenerateGrades(List<ProductGrade> gradeList) {
        // Batch save product grade records to database
        this.saveBatch(gradeList);
        return gradeList;
    }
}
