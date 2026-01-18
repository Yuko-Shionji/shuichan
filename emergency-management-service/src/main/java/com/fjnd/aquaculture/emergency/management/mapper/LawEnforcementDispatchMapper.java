package com.fjnd.aquaculture.emergency.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.emergency.management.entity.LawEnforcementDispatch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 执法调度Mapper接口
 */
@Mapper
public interface LawEnforcementDispatchMapper extends BaseMapper<LawEnforcementDispatch> {

    /**
     * 查询待处理的执法调度
     */
    java.util.List<LawEnforcementDispatch> selectPendingDispatch();

    /**
     * 查询已完成的执法调度
     */
    java.util.List<LawEnforcementDispatch> selectCompletedDispatch();
}
