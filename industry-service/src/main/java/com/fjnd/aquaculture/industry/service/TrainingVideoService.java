package com.fjnd.aquaculture.industry.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.industry.entity.TrainingVideo;
import java.util.List;

/**
 * 培训视频服务接口
 */
public interface TrainingVideoService extends IService<TrainingVideo> {
    
    /**
     * 获取培训课程的视频列表
     * @param trainingId 培训课程ID
     * @return 视频列表
     */
    List<TrainingVideo> getByTrainingId(Long trainingId);
    
    /**
     * 获取视频信息
     * @param videoId 视频ID
     * @return 视频信息
     */
    TrainingVideo getVideo(Long videoId);
    
    /**
     * 增加视频播放次数
     * @param videoId 视频ID
     * @return 增加结果
     */
    boolean increasePlayCount(Long videoId);
    
    /**
     * 获取视频播放次数
     * @param videoId 视频ID
     * @return 播放次数
     */
    Integer getPlayCount(Long videoId);
    
    /**
     * 保存或更新视频信息
     * @param video 视频信息
     * @return 保存结果
     */
    boolean saveOrUpdateVideo(TrainingVideo video);
}
