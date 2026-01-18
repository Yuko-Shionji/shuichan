package com.fjnd.aquaculture.emergency.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.emergency.management.entity.DisasterWarning;

/**
 * 灾害预警服务接口
 */
public interface DisasterWarningService extends IService<DisasterWarning> {

    /**
     * 发布灾害预警
     */
    Boolean publishDisasterWarning(DisasterWarning disasterWarning);

    /**
     * 查询最新的灾害预警
     */
    DisasterWarning queryLatestWarning();

    /**
     * 根据灾害类型查询预警
     */
    java.util.List<DisasterWarning> queryByDisasterType(String disasterType);

    /**
     * 解除灾害预警
     */
    Boolean releaseDisasterWarning(Long id);

    /**
     * 发送灾害预警通知
     */
    Boolean sendWarningNotification(Long id);
}
