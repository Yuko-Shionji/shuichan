package com.fjnd.aquaculture.traceability.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.traceability.entity.BreedingRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 养殖记录Mapper接口
 */
@Mapper
public interface BreedingRecordMapper extends BaseMapper<BreedingRecord> {

    /**
     * 根据养殖区域ID查询养殖记录
     */
    java.util.List<BreedingRecord> selectByAreaId(String areaId);

    /**
     * 根据记录类型查询养殖记录
     */
    java.util.List<BreedingRecord> selectByRecordType(String recordType);
}
