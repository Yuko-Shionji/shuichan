package com.fjnd.aquaculture.traceability.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.traceability.entity.SeedTraceability;
import com.fjnd.aquaculture.traceability.mapper.SeedTraceabilityMapper;
import com.fjnd.aquaculture.traceability.service.SeedTraceabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 苗种溯源服务实现类
 */
@Service
public class SeedTraceabilityServiceImpl extends ServiceImpl<SeedTraceabilityMapper, SeedTraceability> implements SeedTraceabilityService {

    @Autowired
    private SeedTraceabilityMapper seedTraceabilityMapper;

    /**
     * 根据批次号查询苗种溯源信息
     */
    @Override
    public SeedTraceability queryByBatchNo(String batchNo) {
        return seedTraceabilityMapper.selectByBatchNo(batchNo);
    }

    /**
     * 记录苗种入库信息
     */
    @Override
    public Boolean recordSeedStorage(SeedTraceability seedTraceability) {
        // 生成批次号
        String batchNo = "SEED-" + System.currentTimeMillis();
        seedTraceability.setBatchNo(batchNo);
        
        // 保存记录
        return this.save(seedTraceability);
    }

    /**
     * 查询养殖区域的苗种信息
     */
    @Override
    public List<SeedTraceability> queryByAreaId(String areaId) {
        return seedTraceabilityMapper.selectByAreaId(areaId);
    }
    
    /**
     * 查询养殖区域的苗种溯源信息（返回Map格式用于全流程溯源）
     */
    @Override
    public List<Map<String, Object>> queryTraceByAreaId(String areaId) {
        List<SeedTraceability> seedList = queryByAreaId(areaId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (SeedTraceability seed : seedList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", seed.getId());
            map.put("batchNo", seed.getBatchNo());
            map.put("seedName", seed.getSeedName());
            map.put("seedVariety", seed.getSeedVariety());
            map.put("seedSource", seed.getSeedSource());
            map.put("breedingUnit", seed.getBreedingUnit());
            map.put("breedingDate", seed.getBreedingDate());
            map.put("seedQuantity", seed.getSeedQuantity());
            map.put("seedSpecification", seed.getSeedSpecification());
            map.put("createTime", seed.getCreateTime());
            result.add(map);
        }
        
        return result;
    }
}
