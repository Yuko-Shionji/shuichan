package com.fjnd.aquaculture.precision.breeding.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.precision.breeding.entity.WaterQualityData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 水质监测数据Mapper接口
 */
@Mapper
public interface WaterQualityDataMapper extends BaseMapper<WaterQualityData> {

    /**
     * 查询指定区域的最新水质数据
     */
    WaterQualityData selectLatestByAreaId(String areaId);

    /**
     * 查询指定时间范围的水质数据
     */
    java.util.List<WaterQualityData> selectByTimeRange(String areaId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);
}
