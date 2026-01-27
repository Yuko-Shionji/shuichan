package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.BreedDensityStandard;

import java.util.List;
import java.util.Map;

/**
 * 养殖品种密度标准Service接口
 */
public interface BreedDensityStandardService extends IService<BreedDensityStandard> {

    /**
     * 获取所有养殖品种密度标准
     * @return 养殖品种密度标准列表
     */
    List<BreedDensityStandard> getAllStandards();

    /**
     * 根据ID获取养殖品种密度标准
     * @param id 养殖品种密度标准ID
     * @return 养殖品种密度标准
     */
    BreedDensityStandard getStandardById(Long id);

    /**
     * 根据养殖品种和生长阶段获取密度标准
     * @param breedType 养殖品种
     * @param growthStage 生长阶段
     * @return 密度标准
     */
    BreedDensityStandard getStandardByBreedAndStage(String breedType, Integer growthStage);

    /**
     * 添加养殖品种密度标准
     * @param standard 养殖品种密度标准
     * @return 是否添加成功
     */
    boolean addStandard(BreedDensityStandard standard);

    /**
     * 更新养殖品种密度标准
     * @param standard 养殖品种密度标准
     * @return 是否更新成功
     */
    boolean updateStandard(BreedDensityStandard standard);

    /**
     * 删除养殖品种密度标准
     * @param id 养殖品种密度标准ID
     * @return 是否删除成功
     */
    boolean deleteStandard(Long id);

    /**
     * 批量删除养殖品种密度标准
     * @param ids 养殖品种密度标准ID列表
     * @return 是否删除成功
     */
    boolean batchDeleteStandards(List<Long> ids);

    /**
     * 启用/禁用养殖品种密度标准
     * @param id 养殖品种密度标准ID
     * @param status 状态（0：禁用，1：启用）
     * @return 是否操作成功
     */
    boolean updateStandardStatus(Long id, Integer status);

    /**
     * 获取养殖品种密度标准统计信息
     * @return 统计信息
     */
    Map<String, Object> getStandardStatistics();

    /**
     * 根据条件查询养殖品种密度标准
     * @param breedType 养殖品种（可选）
     * @param growthStage 生长阶段（可选）
     * @param status 状态（可选）
     * @return 养殖品种密度标准列表
     */
    List<BreedDensityStandard> queryStandards(String breedType, Integer growthStage, Integer status);
}