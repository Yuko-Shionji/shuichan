package com.fjnd.aquaculture.traceability.service.impl;

import com.fjnd.aquaculture.traceability.entity.QualityInspection;
import com.fjnd.aquaculture.traceability.mapper.QualityInspectionMapper;
import com.fjnd.aquaculture.traceability.service.QualityInspectionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 质量检测服务实现类
 */
@Service
public class QualityInspectionServiceImpl extends ServiceImpl<QualityInspectionMapper, QualityInspection>
        implements QualityInspectionService {

    @Autowired
    private QualityInspectionMapper qualityInspectionMapper;

    @Override
    public List<QualityInspection> getByTraceabilityId(Long traceabilityId) {
        // Get quality inspection records by traceability ID from database
        return qualityInspectionMapper.selectByTraceabilityId(traceabilityId);
    }

    @Override
    public List<QualityInspection> getByBatchNumber(String batchNumber) {
        // Get quality inspection records by batch number from database
        return qualityInspectionMapper.selectByBatchNumber(batchNumber);
    }

    @Override
    public QualityInspection createInspection(QualityInspection inspection) {
        // Save quality inspection record to database
        this.save(inspection);
        return inspection;
    }

    @Override
    public Boolean updateInspection(QualityInspection inspection) {
        // Update quality inspection record in database
        int result = this.updateById(inspection);
        return result > 0;
    }

    @Override
    public Boolean deleteInspection(Long id) {
        // Delete quality inspection record from database
        int result = this.removeById(id);
        return result > 0;
    }

    @Override
    public Boolean batchImportInspections(List<QualityInspection> inspectionList) {
        // Batch import quality inspection records to database
        boolean result = this.saveBatch(inspectionList);
        return result;
    }
}
