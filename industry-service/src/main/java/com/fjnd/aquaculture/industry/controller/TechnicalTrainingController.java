package com.fjnd.aquaculture.industry.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.industry.entity.TechnicalTraining;
import com.fjnd.aquaculture.industry.entity.TrainingVideo;
import com.fjnd.aquaculture.industry.entity.TrainingProgress;
import com.fjnd.aquaculture.industry.service.TechnicalTrainingService;
import com.fjnd.aquaculture.industry.service.TrainingVideoService;
import com.fjnd.aquaculture.industry.service.TrainingProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 技术培训管理Controller
 */
@RestController
@RequestMapping("/api/industry/technical-training")
public class TechnicalTrainingController {

    @Autowired
    private TechnicalTrainingService technicalTrainingService;
    
    @Autowired
    private TrainingVideoService trainingVideoService;
    
    @Autowired
    private TrainingProgressService trainingProgressService;

    /**
     * 获取热门培训课程
     */
    @GetMapping("/hot-courses")
    public Result<List<TechnicalTraining>> getHotCourses() {
        List<TechnicalTraining> hotCourses = technicalTrainingService.getHotCourses();
        return Result.success(hotCourses);
    }

    /**
     * 根据类型查询培训课程
     */
    @GetMapping("/by-type")
    public Result<List<TechnicalTraining>> getByType(@RequestParam String trainingType) {
        List<TechnicalTraining> courses = technicalTrainingService.getByType(trainingType);
        return Result.success(courses);
    }

    /**
     * 在线学习培训课程
     */
    @PostMapping("/study-online")
    public Result<Boolean> studyOnline(@RequestBody Map<String, Object> request) {
        Long trainingId = Long.valueOf(request.get("trainingId").toString());
        String userId = request.get("userId").toString();
        Boolean result = technicalTrainingService.studyOnline(trainingId, userId);
        return Result.success(result);
    }

    /**
     * 增加培训课程浏览量
     */
    @PutMapping("/{trainingId}/increase-view")
    public Result<Boolean> increaseViewCount(@PathVariable Long trainingId) {
        Boolean result = technicalTrainingService.increaseViewCount(trainingId);
        return Result.success(result);
    }
    
    /**
     * 获取培训课程的视频列表
     */
    @GetMapping("/{trainingId}/videos")
    public Result<List<TrainingVideo>> getTrainingVideos(@PathVariable Long trainingId) {
        List<TrainingVideo> videoList = trainingVideoService.getByTrainingId(trainingId);
        return Result.success(videoList);
    }
    
    /**
     * 获取视频信息
     */
    @GetMapping("/videos/{videoId}")
    public Result<TrainingVideo> getVideo(@PathVariable Long videoId) {
        TrainingVideo video = trainingVideoService.getVideo(videoId);
        // 增加视频播放次数
        trainingVideoService.increasePlayCount(videoId);
        return Result.success(video);
    }
    
    /**
     * 记录视频播放进度
     */
    @PostMapping("/videos/progress")
    public Result<Boolean> saveVideoProgress(@RequestBody TrainingProgress progress) {
        boolean result = trainingProgressService.saveOrUpdateProgress(progress);
        return Result.success(result);
    }
    
    /**
     * 获取用户学习进度
     */
    @GetMapping("/progress")
    public Result<TrainingProgress> getProgress(@RequestParam String userId, @RequestParam Long trainingId) {
        TrainingProgress progress = trainingProgressService.getProgress(userId, trainingId);
        return Result.success(progress);
    }
    
    /**
     * 获取用户视频学习进度
     */
    @GetMapping("/videos/progress")
    public Result<TrainingProgress> getVideoProgress(@RequestParam String userId, @RequestParam Long trainingId, @RequestParam Long videoId) {
        TrainingProgress progress = trainingProgressService.getVideoProgress(userId, trainingId, videoId);
        return Result.success(progress);
    }
    
    /**
     * 获取用户学习进度列表
     */
    @GetMapping("/progress/list/{userId}")
    public Result<List<TrainingProgress>> getUserProgressList(@PathVariable String userId) {
        List<TrainingProgress> progressList = trainingProgressService.getUserProgressList(userId);
        return Result.success(progressList);
    }
    
    /**
     * 标记学习完成
     */
    @PostMapping("/progress/complete")
    public Result<Boolean> markAsCompleted(@RequestParam String userId, @RequestParam Long trainingId) {
        boolean result = trainingProgressService.markAsCompleted(userId, trainingId);
        return Result.success(result);
    }
}
