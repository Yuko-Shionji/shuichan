package com.fjnd.aquaculture.emergency.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.emergency.management.entity.EmergencyEvent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应急事件Mapper
 */
@Mapper
public interface EmergencyEventMapper extends BaseMapper<EmergencyEvent> {

    /**
     * 根据事件编号查询应急事件
     *
     * @param eventNo 事件编号
     * @return 应急事件
     */
    EmergencyEvent selectByEventNo(String eventNo);
}