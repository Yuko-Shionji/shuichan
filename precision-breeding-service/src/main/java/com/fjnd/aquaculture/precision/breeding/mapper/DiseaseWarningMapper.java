package com.fjnd.aquaculture.precision.breeding.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.precision.breeding.entity.DiseaseWarning;
import org.apache.ibatis.annotations.Mapper;

/**
 * 病害预警Mapper接口
 */
@Mapper
public interface DiseaseWarningMapper extends BaseMapper<DiseaseWarning> {

    /**
     * 查询指定区域的最新病害预警
     */
    DiseaseWarning selectLatestByAreaId(String areaId);

    /**
     * 查询指定时间范围的病害预警
     */
    java.util.List<DiseaseWarning> selectByTimeRange(String areaId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);
}
