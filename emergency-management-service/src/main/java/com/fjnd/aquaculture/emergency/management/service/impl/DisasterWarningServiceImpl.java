package com.fjnd.aquaculture.emergency.management.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.emergency.management.entity.DisasterWarning;
import com.fjnd.aquaculture.emergency.management.mapper.DisasterWarningMapper;
import com.fjnd.aquaculture.emergency.management.service.DisasterWarningService;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 灾害预警服务实现类
 */
@Service
public class DisasterWarningServiceImpl extends ServiceImpl<DisasterWarningMapper, DisasterWarning> implements DisasterWarningService {

    @Autowired
    private DisasterWarningMapper disasterWarningMapper;

    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;

    private static final String WARNING_TOPIC = "disaster-warning-topic";

    /**
     * 发布灾害预警
     */
    @Override
    public Boolean publishDisasterWarning(DisasterWarning disasterWarning) {
        // 生成预警编号
        String warningNo = "WARNING-" + System.currentTimeMillis();
        disasterWarning.setWarningNo(warningNo);
        
        // 设置预警状态为已发布
        disasterWarning.setStatus(1);
        disasterWarning.setPublishTime(LocalDateTime.now());
        
        // 保存预警记录
        Boolean saved = this.save(disasterWarning);
        
        if (saved) {
            // 发送预警通知
            sendWarningNotification(disasterWarning.getId());
        }
        
        return saved;
    }

    /**
     * 查询最新的灾害预警
     */
    @Override
    public DisasterWarning queryLatestWarning() {
        return disasterWarningMapper.selectLatest();
    }

    /**
     * 根据灾害类型查询预警
     */
    @Override
    public List<DisasterWarning> queryByDisasterType(String disasterType) {
        return disasterWarningMapper.selectByDisasterType(disasterType);
    }

    /**
     * 解除灾害预警
     */
    @Override
    public Boolean releaseDisasterWarning(Long id) {
        DisasterWarning warning = this.getById(id);
        if (warning != null) {
            warning.setStatus(2);
            warning.setReleaseTime(LocalDateTime.now());
            return this.updateById(warning);
        }
        return false;
    }

    /**
     * 发送灾害预警通知
     */
    @Override
    public Boolean sendWarningNotification(Long id) {
        DisasterWarning warning = this.getById(id);
        if (warning != null) {
            // 通过RocketMQ发送预警通知
            rocketMQTemplate.send(WARNING_TOPIC, MessageBuilder.withPayload(warning).build());
            System.out.println("已发送灾害预警通知：" + warning.getWarningNo());
            return true;
        }
        return false;
    }
}
