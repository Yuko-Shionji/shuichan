package com.fjnd.aquaculture.emergency.management.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.emergency.management.entity.LawEnforcementDispatch;
import com.fjnd.aquaculture.emergency.management.mapper.LawEnforcementDispatchMapper;
import com.fjnd.aquaculture.emergency.management.service.LawEnforcementDispatchService;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 执法调度服务实现类
 */
@Service
public class LawEnforcementDispatchServiceImpl extends ServiceImpl<LawEnforcementDispatchMapper, LawEnforcementDispatch> implements LawEnforcementDispatchService {

    @Autowired
    private LawEnforcementDispatchMapper lawEnforcementDispatchMapper;

    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;

    private static final String DISPATCH_TOPIC = "law-enforcement-dispatch-topic";

    /**
     * 创建执法调度任务
     */
    @Override
    public Boolean createDispatchTask(LawEnforcementDispatch dispatch) {
        // 生成调度编号
        String dispatchNo = "DISPATCH-" + System.currentTimeMillis();
        dispatch.setDispatchNo(dispatchNo);
        
        // 设置调度状态为已调度
        dispatch.setDispatchStatus(1);
        dispatch.setDispatchTime(LocalDateTime.now());
        
        // 保存调度记录
        Boolean saved = this.save(dispatch);
        
        if (saved) {
            // 发送调度通知
            rocketMQTemplate.send(DISPATCH_TOPIC, MessageBuilder.withPayload(dispatch).build());
            System.out.println("已发送执法调度通知：" + dispatch.getDispatchNo());
        }
        
        return saved;
    }

    /**
     * 查询待处理的执法调度
     */
    @Override
    public List<LawEnforcementDispatch> queryPendingDispatch() {
        return lawEnforcementDispatchMapper.selectPendingDispatch();
    }

    /**
     * 查询已完成的执法调度
     */
    @Override
    public List<LawEnforcementDispatch> queryCompletedDispatch() {
        return lawEnforcementDispatchMapper.selectCompletedDispatch();
    }

    /**
     * 更新执法调度状态
     */
    @Override
    public Boolean updateDispatchStatus(Long id, Integer status) {
        LawEnforcementDispatch dispatch = this.getById(id);
        if (dispatch != null) {
            dispatch.setDispatchStatus(status);
            if (status == 2) {
                dispatch.setEnforcementTime(LocalDateTime.now());
            }
            return this.updateById(dispatch);
        }
        return false;
    }

    /**
     * 记录执法结果
     */
    @Override
    public Boolean recordEnforcementResult(Long id, String result) {
        LawEnforcementDispatch dispatch = this.getById(id);
        if (dispatch != null) {
            dispatch.setEnforcementResult(result);
            dispatch.setDispatchStatus(2);
            dispatch.setEnforcementTime(LocalDateTime.now());
            return this.updateById(dispatch);
        }
        return false;
    }
}
