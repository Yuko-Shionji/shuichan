package com.fjnd.aquaculture.industry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.industry.entity.TrainingVideo;
import java.util.List;

/**
 * 培训视频Mapper接口
 */
public interface TrainingVideoMapper extends BaseMapper<TrainingVideo> {
    
    /**
     * 根据培训课程ID查询视频列表
     * @param trainingId 培训课程ID
     * @return 视频列表
     */
    List<TrainingVideo> selectByTrainingId(Long trainingId);
    
    /**
     * 增加视频播放次数
     * @param videoId 视频ID
     * @return 更新结果
     */
    int increasePlayCount(Long videoId);
    
    /**
     * 根据视频ID获取视频信息（包括播放次数）
     * @param videoId 视频ID
     * @return 视频信息
     */
    TrainingVideo selectWithPlayCount(Long videoId);
}
