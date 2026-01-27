package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingAreaMapper;
import com.fjnd.aquaculture.marine.supervision.service.BreedingAreaService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 养殖区域服务实现类
 */
@Service
public class BreedingAreaServiceImpl extends ServiceImpl<BreedingAreaMapper, BreedingArea> implements BreedingAreaService {

    @Override
    public List<BreedingArea> getAllAreas() {
        QueryWrapper<BreedingArea> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public BreedingArea getAreaById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public BreedingArea getAreaByCode(String areaCode) {
        QueryWrapper<BreedingArea> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("area_code", areaCode)
                .eq("deleted", 0);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public BreedingArea getAreaByName(String areaName) {
        QueryWrapper<BreedingArea> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("area_name", areaName)
                .eq("deleted", 0);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean addArea(BreedingArea area) {
        // 检查区域编码和名称是否已存在
        if (getAreaByCode(area.getAreaCode()) != null) {
            throw new RuntimeException("区域编码已存在");
        }
        if (getAreaByName(area.getAreaName()) != null) {
            throw new RuntimeException("区域名称已存在");
        }

        // 设置默认值
        if (area.getStatus() == null) {
            area.setStatus(1); // 默认启用
        }
        area.setDeleted(0);

        return baseMapper.insert(area) > 0;
    }

    @Override
    public boolean updateArea(BreedingArea area) {
        // 检查区域是否存在
        BreedingArea existingArea = getAreaById(area.getId());
        if (existingArea == null) {
            throw new RuntimeException("区域不存在");
        }

        // 检查区域编码是否已被其他区域使用
        BreedingArea areaByCode = getAreaByCode(area.getAreaCode());
        if (areaByCode != null && !areaByCode.getId().equals(area.getId())) {
            throw new RuntimeException("区域编码已被其他区域使用");
        }

        // 检查区域名称是否已被其他区域使用
        BreedingArea areaByName = getAreaByName(area.getAreaName());
        if (areaByName != null && !areaByName.getId().equals(area.getId())) {
            throw new RuntimeException("区域名称已被其他区域使用");
        }

        return baseMapper.updateById(area) > 0;
    }

    @Override
    public boolean deleteArea(Long id) {
        // 逻辑删除
        BreedingArea area = new BreedingArea();
        area.setId(id);
        area.setDeleted(1);
        return baseMapper.updateById(area) > 0;
    }

    @Override
    public boolean batchDeleteAreas(List<Long> ids) {
        // 批量逻辑删除
        for (Long id : ids) {
            deleteArea(id);
        }
        return true;
    }

    @Override
    public boolean updateAreaStatus(Long id, Integer status) {
        BreedingArea area = new BreedingArea();
        area.setId(id);
        area.setStatus(status);
        return baseMapper.updateById(area) > 0;
    }
}