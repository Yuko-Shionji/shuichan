package com.fjnd.aquaculture.industry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.industry.entity.TrainingProgress;
import java.util.List;

/**
 * 培训学习进度Mapper接口
 */
public interface TrainingProgressMapper extends BaseMapper<TrainingProgress> {
    
    /**
     * 根据用户ID和培训课程ID查询学习进度
     * @param userId 用户ID
     * @param trainingId 培训课程ID
     * @return 学习进度信息
     */
    TrainingProgress selectByUserIdAndTrainingId(String userId, Long trainingId);
    
    /**
     * 根据用户ID查询学习进度列表
     * @param userId 用户ID
     * @return 学习进度列表
     */
    List<TrainingProgress> selectByUserId(String userId);
    
    /**
     * 根据培训课程ID查询学习进度列表
     * @param trainingId 培训课程ID
     * @return 学习进度列表
     */
    List<TrainingProgress> selectByTrainingId(Long trainingId);
    
    /**
     * 根据用户ID、培训课程ID和视频ID查询学习进度
     * @param userId 用户ID
     * @param trainingId 培训课程ID
     * @param videoId 视频ID
     * @return 学习进度信息
     */
    TrainingProgress selectByUserIdAndTrainingIdAndVideoId(String userId, Long trainingId, Long videoId);
    
    /**
     * 更新学习进度
     * @param progress 学习进度信息
     * @return 更新结果
     */
    int updateProgress(TrainingProgress progress);
}
