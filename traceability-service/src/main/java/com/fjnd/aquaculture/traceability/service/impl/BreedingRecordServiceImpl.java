package com.fjnd.aquaculture.traceability.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.traceability.entity.BreedingRecord;
import com.fjnd.aquaculture.traceability.mapper.BreedingRecordMapper;
import com.fjnd.aquaculture.traceability.service.BreedingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 养殖记录服务实现类
 */
@Service
public class BreedingRecordServiceImpl extends ServiceImpl<BreedingRecordMapper, BreedingRecord> implements BreedingRecordService {

    @Autowired
    private BreedingRecordMapper breedingRecordMapper;

    /**
     * 填报养殖记录
     */
    @Override
    public Boolean fillBreedingRecord(BreedingRecord breedingRecord) {
        // 生成记录编号
        String recordNo = "RECORD-" + System.currentTimeMillis();
        breedingRecord.setRecordNo(recordNo);
        
        // 设置记录时间
        breedingRecord.setRecordTime(LocalDateTime.now());
        
        // 保存记录
        return this.save(breedingRecord);
    }

    /**
     * 查询养殖区域的养殖记录
     */
    @Override
    public List<BreedingRecord> queryByAreaId(String areaId) {
        return breedingRecordMapper.selectByAreaId(areaId);
    }

    /**
     * 根据记录类型查询养殖记录
     */
    @Override
    public List<BreedingRecord> queryByRecordType(String recordType) {
        return breedingRecordMapper.selectByRecordType(recordType);
    }

    /**
     * 批量导入养殖记录
     */
    @Override
    public Boolean batchImportBreedingRecords(List<BreedingRecord> breedingRecords) {
        // 批量保存记录
        return this.saveBatch(breedingRecords);
    }
    
    /**
     * 查询养殖区域的养殖记录（返回Map格式用于全流程溯源）
     */
    @Override
    public List<Map<String, Object>> queryTraceByAreaId(String areaId) {
        List<BreedingRecord> recordList = queryByAreaId(areaId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (BreedingRecord record : recordList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("recordNo", record.getRecordNo());
            map.put("recordType", record.getRecordType());
            map.put("recordContent", record.getRecordContent());
            map.put("recordTime", record.getRecordTime());
            map.put("recorder", record.getRecorder());
            map.put("attachmentUrl", record.getAttachmentUrl());
            map.put("createTime", record.getCreateTime());
            result.add(map);
        }
        
        return result;
    }
}
