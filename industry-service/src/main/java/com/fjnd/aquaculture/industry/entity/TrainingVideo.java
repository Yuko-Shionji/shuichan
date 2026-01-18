package com.fjnd.aquaculture.industry.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 培训视频实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_training_video")
public class TrainingVideo extends BaseEntity {
    
    /**
     * 培训课程ID
     */
    private Long trainingId;
    
    /**
     * 视频标题
     */
    private String videoTitle;
    
    /**
     * 视频描述
     */
    private String videoDescription;
    
    /**
     * 视频时长（秒）
     */
    private Integer duration;
    
    /**
     * 视频播放地址
     */
    private String videoUrl;
    
    /**
     * 视频封面图片地址
     */
    private String coverImageUrl;
    
    /**
     * 播放次数
     */
    private Integer playCount;
    
    /**
     * 视频顺序
     */
    private Integer sortOrder;
    
    /**
     * 视频状态（0：停用，1：启用）
     */
    private Integer status;
}
