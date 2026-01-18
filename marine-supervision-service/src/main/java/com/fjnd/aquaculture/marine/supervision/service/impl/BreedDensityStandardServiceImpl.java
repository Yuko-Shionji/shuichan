package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.BreedDensityStandard;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedDensityStandardMapper;
import com.fjnd.aquaculture.marine.supervision.service.BreedDensityStandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 养殖品种密度标准Service实现类
 */
@Service
public class BreedDensityStandardServiceImpl extends ServiceImpl<BreedDensityStandardMapper, BreedDensityStandard> implements BreedDensityStandardService {

    @Autowired
    private BreedDensityStandardMapper breedDensityStandardMapper;

    @Override
    public List<BreedDensityStandard> getAllStandards() {
        QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        return breedDensityStandardMapper.selectList(queryWrapper);
    }

    @Override
    public BreedDensityStandard getStandardById(Long id) {
        return breedDensityStandardMapper.selectById(id);
    }

    @Override
    public BreedDensityStandard getStandardByBreedAndStage(String breedType, Integer growthStage) {
        QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("breed_type", breedType);
        queryWrapper.eq("growth_stage", growthStage);
        queryWrapper.eq("status", 1);
        return breedDensityStandardMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean addStandard(BreedDensityStandard standard) {
        // 检查是否已存在相同条件的密度标准
        QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("breed_type", standard.getBreedType());
        queryWrapper.eq("growth_stage", standard.getGrowthStage());
        if (breedDensityStandardMapper.selectOne(queryWrapper) != null) {
            return false;
        }
        
        // 设置默认状态为启用
        if (standard.getStatus() == null) {
            standard.setStatus(1);
        }
        
        return breedDensityStandardMapper.insert(standard) > 0;
    }

    @Override
    public boolean updateStandard(BreedDensityStandard standard) {
        // 检查是否已存在其他相同条件的密度标准
        QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("breed_type", standard.getBreedType());
        queryWrapper.eq("growth_stage", standard.getGrowthStage());
        queryWrapper.ne("id", standard.getId());
        if (breedDensityStandardMapper.selectOne(queryWrapper) != null) {
            return false;
        }
        
        return breedDensityStandardMapper.updateById(standard) > 0;
    }

    @Override
    public boolean deleteStandard(Long id) {
        return breedDensityStandardMapper.deleteById(id) > 0;
    }

    @Override
    public boolean batchDeleteStandards(List<Long> ids) {
        return breedDensityStandardMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public boolean updateStandardStatus(Long id, Integer status) {
        BreedDensityStandard standard = new BreedDensityStandard();
        standard.setId(id);
        standard.setStatus(status);
        return breedDensityStandardMapper.updateById(standard) > 0;
    }

    @Override
    public Map<String, Object> getStandardStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总标准数
        long totalCount = breedDensityStandardMapper.selectCount(null);
        statistics.put("totalCount", totalCount);
        
        // 启用标准数
        QueryWrapper<BreedDensityStandard> enabledQuery = new QueryWrapper<>();
        enabledQuery.eq("status", 1);
        long enabledCount = breedDensityStandardMapper.selectCount(enabledQuery);
        statistics.put("enabledCount", enabledCount);
        
        // 禁用标准数
        QueryWrapper<BreedDensityStandard> disabledQuery = new QueryWrapper<>();
        disabledQuery.eq("status", 0);
        long disabledCount = breedDensityStandardMapper.selectCount(disabledQuery);
        statistics.put("disabledCount", disabledCount);
        
        // 不同生长阶段的标准数
        Map<Integer, Long> stageCountMap = new HashMap<>();
        for (int stage = 1; stage <= 3; stage++) {
            QueryWrapper<BreedDensityStandard> stageQuery = new QueryWrapper<>();
            stageQuery.eq("growth_stage", stage);
            long stageCount = breedDensityStandardMapper.selectCount(stageQuery);
            stageCountMap.put(stage, stageCount);
        }
        statistics.put("stageCount", stageCountMap);
        
        return statistics;
    }

    @Override
    public List<BreedDensityStandard> queryStandards(String breedType, Integer growthStage, Integer status) {
        QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
        
        if (breedType != null && !breedType.isEmpty()) {
            queryWrapper.like("breed_type", breedType);
        }
        
        if (growthStage != null) {
            queryWrapper.eq("growth_stage", growthStage);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("id");
        
        return breedDensityStandardMapper.selectList(queryWrapper);
    }
}