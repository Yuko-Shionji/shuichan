package com.fjnd.aquaculture.marine.supervision.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import org.apache.ibatis.annotations.Mapper;

/**
 * 养殖区域Mapper接口
 */
@Mapper
public interface BreedingAreaMapper extends BaseMapper<BreedingArea> {

    /**
     * 根据坐标查询养殖区域
     */
    BreedingArea selectByCoordinate(String coordinate);

    /**
     * 查询指定区域内的所有养殖区域
     */
    java.util.List<BreedingArea> selectByArea(String areaGeometry);
}
