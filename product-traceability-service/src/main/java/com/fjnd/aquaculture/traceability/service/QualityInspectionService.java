package com.fjnd.aquaculture.traceability.service;

import com.fjnd.aquaculture.traceability.entity.QualityInspection;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 质量检测服务接口
 */
public interface QualityInspectionService extends IService<QualityInspection> {

    /**
     * 根据产品溯源ID查询质量检测记录
     */
    List<QualityInspection> getByTraceabilityId(Long traceabilityId);

    /**
     * 根据批次号查询质量检测记录
     */
    List<QualityInspection> getByBatchNumber(String batchNumber);

    /**
     * 创建质量检测记录
     */
    QualityInspection createInspection(QualityInspection inspection);

    /**
     * 更新质量检测记录
     */
    Boolean updateInspection(QualityInspection inspection);

    /**
     * 删除质量检测记录
     */
    Boolean deleteInspection(Long id);

    /**
     * 批量导入质量检测记录
     */
    Boolean batchImportInspections(List<QualityInspection> inspectionList);
}
