package com.fjnd.aquaculture.industry.mapper;

import com.fjnd.aquaculture.industry.entity.TechnicalTraining;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 技术培训Mapper接口
 */
public interface TechnicalTrainingMapper extends BaseMapper<TechnicalTraining> {

    /**
     * 获取热门培训课程
     */
    List<TechnicalTraining> selectHotCourses();

    /**
     * 根据类型查询培训课程
     */
    List<TechnicalTraining> selectByType(@Param("trainingType") String trainingType);

    /**
     * 增加培训课程浏览量
     */
    int increaseViewCount(@Param("id") Long id);
}
