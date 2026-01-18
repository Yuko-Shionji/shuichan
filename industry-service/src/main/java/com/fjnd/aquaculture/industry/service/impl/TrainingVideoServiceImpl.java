package com.fjnd.aquaculture.industry.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.industry.entity.TrainingVideo;
import com.fjnd.aquaculture.industry.mapper.TrainingVideoMapper;
import com.fjnd.aquaculture.industry.service.TrainingVideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 培训视频服务实现类
 */
@Service
public class TrainingVideoServiceImpl extends ServiceImpl<TrainingVideoMapper, TrainingVideo> implements TrainingVideoService {
    
    @Autowired
    private TrainingVideoMapper trainingVideoMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String TRAINING_VIDEOS_KEY_PREFIX = "training_videos_";
    private static final String VIDEO_KEY_PREFIX = "training_video_";
    private static final String VIDEO_PLAY_COUNT_KEY_PREFIX = "training_video_play_count_";
    private static final long CACHE_EXPIRE_TIME = 3600L; // 缓存过期时间，单位：秒
    
    @Override
    public List<TrainingVideo> getByTrainingId(Long trainingId) {
        String cacheKey = TRAINING_VIDEOS_KEY_PREFIX + trainingId;
        List<TrainingVideo> videos = (List<TrainingVideo>) redisTemplate.opsForValue().get(cacheKey);
        if (videos != null) {
            return videos;
        }
        
        // 如果缓存中没有，从数据库查询
        videos = trainingVideoMapper.selectByTrainingId(trainingId);
        if (videos != null) {
            // 将结果存入缓存
            redisTemplate.opsForValue().set(cacheKey, videos, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        return videos;
    }
    
    @Override
    public TrainingVideo getVideo(Long videoId) {
        String cacheKey = VIDEO_KEY_PREFIX + videoId;
        TrainingVideo video = (TrainingVideo) redisTemplate.opsForValue().get(cacheKey);
        if (video != null) {
            return video;
        }
        
        // 如果缓存中没有，从数据库查询
        video = trainingVideoMapper.selectWithPlayCount(videoId);
        if (video != null) {
            // 将结果存入缓存
            redisTemplate.opsForValue().set(cacheKey, video, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        return video;
    }
    
    @Override
    public boolean increasePlayCount(Long videoId) {
        boolean result = trainingVideoMapper.increasePlayCount(videoId) > 0;
        
        if (result) {
            // 清除相关缓存
            clearVideoCache(videoId);
        }
        
        return result;
    }
    
    @Override
    public Integer getPlayCount(Long videoId) {
        TrainingVideo video = getVideo(videoId);
        return video != null ? video.getPlayCount() : 0;
    }
    
    @Override
    public boolean saveOrUpdateVideo(TrainingVideo video) {
        boolean result;
        
        if (video.getId() != null) {
            // 更新视频信息
            result = trainingVideoMapper.updateById(video) > 0;
        } else {
            // 添加新视频
            result = trainingVideoMapper.insert(video) > 0;
        }
        
        if (result) {
            // 清除相关缓存
            clearVideoCache(video.getId());
            clearTrainingVideosCache(video.getTrainingId());
        }
        
        return result;
    }
    
    /**
     * 清除视频缓存
     */
    private void clearVideoCache(Long videoId) {
        if (videoId != null) {
            String cacheKey = VIDEO_KEY_PREFIX + videoId;
            redisTemplate.delete(cacheKey);
            
            String playCountCacheKey = VIDEO_PLAY_COUNT_KEY_PREFIX + videoId;
            redisTemplate.delete(playCountCacheKey);
        }
    }
    
    /**
     * 清除培训课程视频列表缓存
     */
    private void clearTrainingVideosCache(Long trainingId) {
        if (trainingId != null) {
            String cacheKey = TRAINING_VIDEOS_KEY_PREFIX + trainingId;
            redisTemplate.delete(cacheKey);
        }
    }
}
