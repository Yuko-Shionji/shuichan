package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.IllegalBreeding;

/**
 * 违规养殖识别服务接口
 */
public interface IllegalBreedingService extends IService<IllegalBreeding> {

    /**
     * 卫星影像AI识别违规养殖
     */
    Boolean recognizeBySatelliteImage(String imageUrl);

    /**
     * 无人机航拍识别违规养殖
     */
    Boolean recognizeByDroneImage(String imageUrl);

    /**
     * 养殖密度超限预警
     */
    java.util.List<IllegalBreeding> densityExceedWarn();

    /**
     * 海漂垃圾清理调度
     */
    Boolean seaTrashCleaningDispatch();

    /**
     * 尾水排放监测
     */
    Boolean tailWaterDischargeMonitor();

    /**
     * 查询违规养殖列表
     */
    com.baomidou.mybatisplus.core.metadata.IPage<IllegalBreeding> listIllegalBreeding(com.baomidou.mybatisplus.extension.plugins.pagination.Page<IllegalBreeding> page, com.fjnd.aquaculture.marine.supervision.entity.vo.IllegalBreedingQueryVO queryVO);
}
