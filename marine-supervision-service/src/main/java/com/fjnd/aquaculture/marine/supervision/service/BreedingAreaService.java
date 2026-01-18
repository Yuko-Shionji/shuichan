package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;

import java.util.List;

/**
 * 养殖区域服务接口
 */
public interface BreedingAreaService extends IService<BreedingArea> {

    /**
     * 获取所有养殖区域
     * @return 养殖区域列表
     */
    List<BreedingArea> getAllAreas();

    /**
     * 根据ID获取养殖区域
     * @param id 区域ID
     * @return 养殖区域
     */
    BreedingArea getAreaById(Long id);

    /**
     * 根据区域编码获取养殖区域
     * @param areaCode 区域编码
     * @return 养殖区域
     */
    BreedingArea getAreaByCode(String areaCode);

    /**
     * 根据区域名称获取养殖区域
     * @param areaName 区域名称
     * @return 养殖区域
     */
    BreedingArea getAreaByName(String areaName);

    /**
     * 添加养殖区域
     * @param area 养殖区域
     * @return 添加结果
     */
    boolean addArea(BreedingArea area);

    /**
     * 更新养殖区域
     * @param area 养殖区域
     * @return 更新结果
     */
    boolean updateArea(BreedingArea area);

    /**
     * 删除养殖区域
     * @param id 区域ID
     * @return 删除结果
     */
    boolean deleteArea(Long id);

    /**
     * 批量删除养殖区域
     * @param ids 区域ID列表
     * @return 删除结果
     */
    boolean batchDeleteAreas(List<Long> ids);

    /**
     * 启用/禁用养殖区域
     * @param id 区域ID
     * @param status 状态（0：禁用，1：启用）
     * @return 更新结果
     */
    boolean updateAreaStatus(Long id, Integer status);
}