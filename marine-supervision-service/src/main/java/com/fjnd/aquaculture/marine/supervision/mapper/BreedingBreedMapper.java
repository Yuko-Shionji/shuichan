package com.fjnd.aquaculture.marine.supervision.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingBreed;
import org.apache.ibatis.annotations.Mapper;

/**
 * 养殖品种Mapper接口
 */
@Mapper
public interface BreedingBreedMapper extends BaseMapper<BreedingBreed> {

    /**
     * 根据品种编码查询品种
     * @param breedCode 品种编码
     * @return 品种信息
     */
    BreedingBreed selectByBreedCode(String breedCode);

    /**
     * 根据品种名称查询品种
     * @param breedName 品种名称
     * @return 品种信息
     */
    BreedingBreed selectByBreedName(String breedName);
}