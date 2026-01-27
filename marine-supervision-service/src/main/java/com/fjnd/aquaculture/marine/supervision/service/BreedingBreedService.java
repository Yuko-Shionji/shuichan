package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingBreed;

import java.util.List;

/**
 * 养殖品种服务接口
 */
public interface BreedingBreedService extends IService<BreedingBreed> {

    /**
     * 获取所有养殖品种
     * @return 养殖品种列表
     */
    List<BreedingBreed> getAllBreeds();

    /**
     * 根据ID获取养殖品种
     * @param id 品种ID
     * @return 养殖品种
     */
    BreedingBreed getBreedById(Long id);

    /**
     * 根据品种编码获取养殖品种
     * @param breedCode 品种编码
     * @return 养殖品种
     */
    BreedingBreed getBreedByCode(String breedCode);

    /**
     * 根据品种名称获取养殖品种
     * @param breedName 品种名称
     * @return 养殖品种
     */
    BreedingBreed getBreedByName(String breedName);

    /**
     * 添加养殖品种
     * @param breed 养殖品种
     * @return 添加结果
     */
    boolean addBreed(BreedingBreed breed);

    /**
     * 更新养殖品种
     * @param breed 养殖品种
     * @return 更新结果
     */
    boolean updateBreed(BreedingBreed breed);

    /**
     * 删除养殖品种
     * @param id 品种ID
     * @return 删除结果
     */
    boolean deleteBreed(Long id);

    /**
     * 批量删除养殖品种
     * @param ids 品种ID列表
     * @return 删除结果
     */
    boolean batchDeleteBreeds(List<Long> ids);

    /**
     * 启用/禁用养殖品种
     * @param id 品种ID
     * @param status 状态（0：禁用，1：启用）
     * @return 更新结果
     */
    boolean updateBreedStatus(Long id, Integer status);
}