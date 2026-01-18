package com.fjnd.aquaculture.industry.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.industry.entity.TrainingProgress;
import java.util.List;

/**
 * 培训学习进度服务接口
 */
public interface TrainingProgressService extends IService<TrainingProgress> {
    
    /**
     * 保存或更新学习进度
     * @param progress 学习进度信息
     * @return 保存结果
     */
    boolean saveOrUpdateProgress(TrainingProgress progress);
    
    /**
     * 获取用户学习进度
     * @param userId 用户ID
     * @param trainingId 培训课程ID
     * @return 学习进度信息
     */
    TrainingProgress getProgress(String userId, Long trainingId);
    
    /**
     * 获取用户视频学习进度
     * @param userId 用户ID
     * @param trainingId 培训课程ID
     * @param videoId 视频ID
     * @return 学习进度信息
     */
    TrainingProgress getVideoProgress(String userId, Long trainingId, Long videoId);
    
    /**
     * 获取用户学习进度列表
     * @param userId 用户ID
     * @return 学习进度列表
     */
    List<TrainingProgress> getUserProgressList(String userId);
    
    /**
     * 获取培训课程学习进度列表
     * @param trainingId 培训课程ID
     * @return 学习进度列表
     */
    List<TrainingProgress> getTrainingProgressList(Long trainingId);
    
    /**
     * 更新学习进度百分比
     * @param progress 学习进度信息
     * @return 更新结果
     */
    boolean updateProgressPercentage(TrainingProgress progress);
    
    /**
     * 标记学习完成
     * @param userId 用户ID
     * @param trainingId 培训课程ID
     * @return 标记结果
     */
    boolean markAsCompleted(String userId, Long trainingId);
}
