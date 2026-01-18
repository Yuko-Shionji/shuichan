package com.fjnd.aquaculture.marine.supervision.service;

import com.fjnd.aquaculture.marine.supervision.entity.ProhibitedArea;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 禁养区Service接口
 */
public interface IProhibitedAreaService extends IService<ProhibitedArea> {

    /**
     * 获取所有禁养区列表
     * @return 禁养区列表
     */
    List<ProhibitedArea> getAllProhibitedAreas();

    /**
     * 根据ID获取禁养区详情
     * @param id 禁养区ID
     * @return 禁养区详情
     */
    ProhibitedArea getProhibitedAreaById(Long id);

    /**
     * 根据类型获取禁养区列表
     * @param areaType 禁养区类型
     * @return 禁养区列表
     */
    List<ProhibitedArea> getProhibitedAreasByType(Integer areaType);

    /**
     * 根据状态获取禁养区列表
     * @param status 禁养区状态
     * @return 禁养区列表
     */
    List<ProhibitedArea> getProhibitedAreasByStatus(Integer status);

    /**
     * 添加禁养区
     * @param area 禁养区信息
     * @return 操作结果
     */
    boolean addProhibitedArea(ProhibitedArea area);

    /**
     * 更新禁养区信息
     * @param area 禁养区信息
     * @return 操作结果
     */
    boolean updateProhibitedArea(ProhibitedArea area);

    /**
     * 删除禁养区
     * @param id 禁养区ID
     * @return 操作结果
     */
    boolean deleteProhibitedArea(Long id);

    /**
     * 检查位置是否在禁养区内
     * @param longitude 经度
     * @param latitude 纬度
     * @return 检查结果，包含是否在禁养区内及所在禁养区信息
     */
    Map<String, Object> checkLocationInProhibitedArea(Double longitude, Double latitude);

    /**
     * 获取禁养区类型统计信息
     * @return 类型统计信息
     */
    Map<String, Object> getProhibitedAreaTypeStatistics();

    /**
     * 获取禁养区面积统计信息
     * @return 面积统计信息
     */
    Map<String, Object> getProhibitedAreaSizeStatistics();

    /**
     * 根据行政区划获取禁养区列表
     * @param administrativeDivision 行政区划
     * @return 禁养区列表
     */
    List<ProhibitedArea> getProhibitedAreasByAdministrativeDivision(String administrativeDivision);
}
