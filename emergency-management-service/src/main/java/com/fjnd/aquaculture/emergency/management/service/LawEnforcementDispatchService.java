package com.fjnd.aquaculture.emergency.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.emergency.management.entity.LawEnforcementDispatch;

/**
 * 执法调度服务接口
 */
public interface LawEnforcementDispatchService extends IService<LawEnforcementDispatch> {

    /**
     * 创建执法调度任务
     */
    Boolean createDispatchTask(LawEnforcementDispatch dispatch);

    /**
     * 查询待处理的执法调度
     */
    java.util.List<LawEnforcementDispatch> queryPendingDispatch();

    /**
     * 查询已完成的执法调度
     */
    java.util.List<LawEnforcementDispatch> queryCompletedDispatch();

    /**
     * 更新执法调度状态
     */
    Boolean updateDispatchStatus(Long id, Integer status);

    /**
     * 记录执法结果
     */
    Boolean recordEnforcementResult(Long id, String result);
}
