package com.fjnd.aquaculture.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.traceability.entity.BreedingRecord;

import java.util.List;
import java.util.Map;

/**
 * 养殖记录服务接口
 */
public interface BreedingRecordService extends IService<BreedingRecord> {

    /**
     * 填报养殖记录
     */
    Boolean fillBreedingRecord(BreedingRecord breedingRecord);

    /**
     * 查询养殖区域的养殖记录
     */
    List<BreedingRecord> queryByAreaId(String areaId);

    /**
     * 根据记录类型查询养殖记录
     */
    List<BreedingRecord> queryByRecordType(String recordType);

    /**
     * 批量导入养殖记录
     */
    Boolean batchImportBreedingRecords(List<BreedingRecord> breedingRecords);
    
    /**
     * 查询养殖区域的养殖记录（返回Map格式用于全流程溯源）
     */
    List<Map<String, Object>> queryTraceByAreaId(String areaId);
}
