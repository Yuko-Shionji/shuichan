package com.fjnd.aquaculture.industry.service.impl;

import com.fjnd.aquaculture.industry.entity.TechnicalTraining;
import com.fjnd.aquaculture.industry.mapper.TechnicalTrainingMapper;
import com.fjnd.aquaculture.industry.service.TechnicalTrainingService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 技术培训服务实现类
 */
@Service
public class TechnicalTrainingServiceImpl extends ServiceImpl<TechnicalTrainingMapper, TechnicalTraining>
        implements TechnicalTrainingService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TechnicalTrainingMapper technicalTrainingMapper;

    private static final String HOT_COURSES_KEY = "industry:technical:training:hot_courses";
    private static final long HOT_COURSES_EXPIRE = 1; // 1 hour

    @Override
    public List<TechnicalTraining> getHotCourses() {
        // Try to get from Redis cache first
        List<TechnicalTraining> hotCourses = (List<TechnicalTraining>) redisTemplate.opsForValue().get(HOT_COURSES_KEY);
        if (hotCourses != null && !hotCourses.isEmpty()) {
            return hotCourses;
        }

        // If not in cache, get from database (order by view count descending)
        hotCourses = technicalTrainingMapper.selectHotCourses();

        // Cache the result
        if (hotCourses != null && !hotCourses.isEmpty()) {
            redisTemplate.opsForValue().set(HOT_COURSES_KEY, hotCourses, HOT_COURSES_EXPIRE, TimeUnit.HOURS);
        } else {
            // Return empty list if no hot courses
            hotCourses = new ArrayList<>();
        }

        return hotCourses;
    }

    @Override
    public List<TechnicalTraining> getByType(String trainingType) {
        // Get by type from database
        return technicalTrainingMapper.selectByType(trainingType);
    }

    @Override
    public Boolean studyOnline(Long trainingId, String userId) {
        // In a real system, we would record the learning history here
        // For now, we'll just return true as a success indicator
        return true;
    }

    @Override
    public Boolean increaseViewCount(Long trainingId) {
        // Increase view count in database
        int result = technicalTrainingMapper.increaseViewCount(trainingId);
        
        // If view count was successfully increased, invalidate the hot courses cache
        if (result > 0) {
            redisTemplate.delete(HOT_COURSES_KEY);
        }

        return result > 0;
    }
}
