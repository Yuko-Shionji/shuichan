package com.fjnd.aquaculture.industry.service;

import com.fjnd.aquaculture.industry.entity.TechnicalTraining;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 技术培训服务接口
 */
public interface TechnicalTrainingService extends IService<TechnicalTraining> {

    /**
     * 获取热门培训课程
     */
    List<TechnicalTraining> getHotCourses();

    /**
     * 根据类型查询培训课程
     */
    List<TechnicalTraining> getByType(String trainingType);

    /**
     * 在线学习培训课程
     */
    Boolean studyOnline(Long trainingId, String userId);

    /**
     * 增加培训课程浏览量
     */
    Boolean increaseViewCount(Long trainingId);
}
