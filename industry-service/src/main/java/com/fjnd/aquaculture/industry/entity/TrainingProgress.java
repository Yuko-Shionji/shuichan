package com.fjnd.aquaculture.industry.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 培训学习进度实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_training_progress")
public class TrainingProgress extends BaseEntity {
    
    /**
     * 培训课程ID
     */
    private Long trainingId;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 视频ID（如果有的话）
     */
    private Long videoId;
    
    /**
     * 已观看秒数
     */
    private Integer watchedSeconds;
    
    /**
     * 总时长（秒）
     */
    private Integer totalSeconds;
    
    /**
     * 是否完成学习（0：未完成，1：已完成）
     */
    private Integer completed;
    
    /**
     * 学习进度百分比
     */
    private Integer progressPercentage;
}
