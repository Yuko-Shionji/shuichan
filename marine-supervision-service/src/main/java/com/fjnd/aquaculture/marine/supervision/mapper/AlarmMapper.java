package com.fjnd.aquaculture.marine.supervision.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.marine.supervision.entity.Alarm;
import org.apache.ibatis.annotations.Mapper;

/**
 * 养殖密度报警Mapper接口
 */
@Mapper
public interface AlarmMapper extends BaseMapper<Alarm> {
}