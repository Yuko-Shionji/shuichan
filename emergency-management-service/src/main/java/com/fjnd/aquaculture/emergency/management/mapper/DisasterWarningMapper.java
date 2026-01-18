package com.fjnd.aquaculture.emergency.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.emergency.management.entity.DisasterWarning;
import org.apache.ibatis.annotations.Mapper;

/**
 * 灾害预警Mapper接口
 */
@Mapper
public interface DisasterWarningMapper extends BaseMapper<DisasterWarning> {

    /**
     * 查询最新的灾害预警
     */
    DisasterWarning selectLatest();

    /**
     * 根据灾害类型查询预警
     */
    java.util.List<DisasterWarning> selectByDisasterType(String disasterType);
}
