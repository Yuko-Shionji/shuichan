package com.fjnd.aquaculture.industry.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.industry.entity.TrainingProgress;
import com.fjnd.aquaculture.industry.mapper.TrainingProgressMapper;
import com.fjnd.aquaculture.industry.service.TrainingProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 培训学习进度服务实现类
 */
@Service
public class TrainingProgressServiceImpl extends ServiceImpl<TrainingProgressMapper, TrainingProgress> implements TrainingProgressService {
    
    @Autowired
    private TrainingProgressMapper trainingProgressMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String USER_PROGRESS_KEY_PREFIX = "training_progress_user_";
    private static final String TRAINING_PROGRESS_KEY_PREFIX = "training_progress_";
    private static final long CACHE_EXPIRE_TIME = 3600L; // 缓存过期时间，单位：秒
    
    @Override
    public boolean saveOrUpdateProgress(TrainingProgress progress) {
        // 计算学习进度百分比
        if (progress.getTotalSeconds() > 0) {
            int percentage = (int) (progress.getWatchedSeconds() * 100 / progress.getTotalSeconds());
            progress.setProgressPercentage(Math.min(percentage, 100));
            
            // 如果进度达到100%，标记为已完成
            if (percentage >= 100) {
                progress.setCompleted(1);
            } else {
                progress.setCompleted(0);
            }
        } else {
            progress.setProgressPercentage(0);
            progress.setCompleted(0);
        }
        
        // 查询是否已存在进度记录
        TrainingProgress existingProgress = null;
        if (progress.getVideoId() != null) {
            existingProgress = trainingProgressMapper.selectByUserIdAndTrainingIdAndVideoId(
                progress.getUserId(), progress.getTrainingId(), progress.getVideoId());
        } else {
            existingProgress = trainingProgressMapper.selectByUserIdAndTrainingId(
                progress.getUserId(), progress.getTrainingId());
        }
        
        boolean result;
        if (existingProgress != null) {
            // 如果已存在，更新进度
            existingProgress.setWatchedSeconds(progress.getWatchedSeconds());
            existingProgress.setTotalSeconds(progress.getTotalSeconds());
            existingProgress.setProgressPercentage(progress.getProgressPercentage());
            existingProgress.setCompleted(progress.getCompleted());
            result = trainingProgressMapper.updateById(existingProgress) > 0;
        } else {
            // 如果不存在，添加新进度记录
            result = trainingProgressMapper.insert(progress) > 0;
        }
        
        // 清除相关缓存
        clearCache(progress.getUserId(), progress.getTrainingId());
        
        return result;
    }
    
    @Override
    public TrainingProgress getProgress(String userId, Long trainingId) {
        return trainingProgressMapper.selectByUserIdAndTrainingId(userId, trainingId);
    }
    
    @Override
    public TrainingProgress getVideoProgress(String userId, Long trainingId, Long videoId) {
        return trainingProgressMapper.selectByUserIdAndTrainingIdAndVideoId(userId, trainingId, videoId);
    }
    
    @Override
    public List<TrainingProgress> getUserProgressList(String userId) {
        String cacheKey = USER_PROGRESS_KEY_PREFIX + userId;
        List<TrainingProgress> progressList = (List<TrainingProgress>) redisTemplate.opsForValue().get(cacheKey);
        if (progressList != null) {
            return progressList;
        }
        
        // 如果缓存中没有，从数据库查询
        progressList = trainingProgressMapper.selectByUserId(userId);
        if (progressList != null) {
            // 将结果存入缓存
            redisTemplate.opsForValue().set(cacheKey, progressList, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        return progressList;
    }
    
    @Override
    public List<TrainingProgress> getTrainingProgressList(Long trainingId) {
        String cacheKey = TRAINING_PROGRESS_KEY_PREFIX + trainingId;
        List<TrainingProgress> progressList = (List<TrainingProgress>) redisTemplate.opsForValue().get(cacheKey);
        if (progressList != null) {
            return progressList;
        }
        
        // 如果缓存中没有，从数据库查询
        progressList = trainingProgressMapper.selectByTrainingId(trainingId);
        if (progressList != null) {
            // 将结果存入缓存
            redisTemplate.opsForValue().set(cacheKey, progressList, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
        return progressList;
    }
    
    @Override
    public boolean updateProgressPercentage(TrainingProgress progress) {
        if (progress.getTotalSeconds() > 0) {
            int percentage = (int) (progress.getWatchedSeconds() * 100 / progress.getTotalSeconds());
            progress.setProgressPercentage(Math.min(percentage, 100));
            
            // 如果进度达到100%，标记为已完成
            if (percentage >= 100) {
                progress.setCompleted(1);
            }
        } else {
            progress.setProgressPercentage(0);
        }
        
        boolean result = trainingProgressMapper.updateById(progress) > 0;
        
        // 清除相关缓存
        clearCache(progress.getUserId(), progress.getTrainingId());
        
        return result;
    }
    
    @Override
    public boolean markAsCompleted(String userId, Long trainingId) {
        TrainingProgress progress = trainingProgressMapper.selectByUserIdAndTrainingId(userId, trainingId);
        
        if (progress != null) {
            progress.setCompleted(1);
            progress.setProgressPercentage(100);
            boolean result = trainingProgressMapper.updateById(progress) > 0;
            
            // 清除相关缓存
            clearCache(userId, trainingId);
            
            return result;
        }
        
        return false;
    }
    
    /**
     * 清除相关缓存
     */
    private void clearCache(String userId, Long trainingId) {
        // 清除用户学习进度缓存
        if (userId != null) {
            String userCacheKey = USER_PROGRESS_KEY_PREFIX + userId;
            redisTemplate.delete(userCacheKey);
        }
        
        // 清除培训课程学习进度缓存
        if (trainingId != null) {
            String trainingCacheKey = TRAINING_PROGRESS_KEY_PREFIX + trainingId;
            redisTemplate.delete(trainingCacheKey);
        }
    }
}
