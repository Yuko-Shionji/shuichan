package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingBreed;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingBreedMapper;
import com.fjnd.aquaculture.marine.supervision.service.BreedingBreedService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 养殖品种服务实现类
 */
@Service
public class BreedingBreedServiceImpl extends ServiceImpl<BreedingBreedMapper, BreedingBreed> implements BreedingBreedService {

    @Override
    public List<BreedingBreed> getAllBreeds() {
        QueryWrapper<BreedingBreed> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public BreedingBreed getBreedById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public BreedingBreed getBreedByCode(String breedCode) {
        QueryWrapper<BreedingBreed> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("breed_code", breedCode)
                .eq("deleted", 0);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public BreedingBreed getBreedByName(String breedName) {
        QueryWrapper<BreedingBreed> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("breed_name", breedName)
                .eq("deleted", 0);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean addBreed(BreedingBreed breed) {
        // 检查品种编码和名称是否已存在
        if (getBreedByCode(breed.getBreedCode()) != null) {
            throw new RuntimeException("品种编码已存在");
        }
        if (getBreedByName(breed.getBreedName()) != null) {
            throw new RuntimeException("品种名称已存在");
        }

        // 设置默认值
        if (breed.getStatus() == null) {
            breed.setStatus(1); // 默认启用
        }
        breed.setDeleted(0);

        return baseMapper.insert(breed) > 0;
    }

    @Override
    public boolean updateBreed(BreedingBreed breed) {
        // 检查品种是否存在
        BreedingBreed existingBreed = getBreedById(breed.getId());
        if (existingBreed == null) {
            throw new RuntimeException("品种不存在");
        }

        // 检查品种编码是否已被其他品种使用
        BreedingBreed breedByCode = getBreedByCode(breed.getBreedCode());
        if (breedByCode != null && !breedByCode.getId().equals(breed.getId())) {
            throw new RuntimeException("品种编码已被其他品种使用");
        }

        // 检查品种名称是否已被其他品种使用
        BreedingBreed breedByName = getBreedByName(breed.getBreedName());
        if (breedByName != null && !breedByName.getId().equals(breed.getId())) {
            throw new RuntimeException("品种名称已被其他品种使用");
        }

        return baseMapper.updateById(breed) > 0;
    }

    @Override
    public boolean deleteBreed(Long id) {
        // 逻辑删除
        BreedingBreed breed = new BreedingBreed();
        breed.setId(id);
        breed.setDeleted(1);
        return baseMapper.updateById(breed) > 0;
    }

    @Override
    public boolean batchDeleteBreeds(List<Long> ids) {
        // 批量逻辑删除
        for (Long id : ids) {
            deleteBreed(id);
        }
        return true;
    }

    @Override
    public boolean updateBreedStatus(Long id, Integer status) {
        BreedingBreed breed = new BreedingBreed();
        breed.setId(id);
        breed.setStatus(status);
        return baseMapper.updateById(breed) > 0;
    }
}