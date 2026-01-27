package com.fjnd.aquaculture.marine.supervision.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.marine.supervision.entity.IllegalBreeding;
import org.apache.ibatis.annotations.Mapper;

/**
 * 违规养殖Mapper接口
 */
@Mapper
public interface IllegalBreedingMapper extends BaseMapper<IllegalBreeding> {

    /**
     * 根据时间范围查询违规养殖记录
     */
    java.util.List<IllegalBreeding> selectByTimeRange(java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);

    /**
     * 根据违规类型统计数量
     */
    java.util.Map<String, Object> countByIllegalType(java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);

    /**
     * 查询指定区域内的违规养殖记录
     */
    java.util.List<IllegalBreeding> selectByArea(String areaGeometry);
}
