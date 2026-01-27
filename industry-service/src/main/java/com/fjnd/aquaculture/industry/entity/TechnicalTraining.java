package com.fjnd.aquaculture.industry.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 技术培训实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_technical_training")
public class TechnicalTraining extends BaseEntity {

    /**
     * 培训标题
     */
    private String trainingTitle;

    /**
     * 培训类型
     */
    private String trainingType;

    /**
     * 培训内容
     */
    private String trainingContent;

    /**
     * 培训讲师
     */
    private String trainingLecturer;

    /**
     * 培训时间
     */
    private LocalDateTime trainingTime;

    /**
     * 培训时长（分钟）
     */
    private Integer trainingDuration;

    /**
     * 培训视频URL
     */
    private String videoUrl;

    /**
     * 培训课件URL
     */
    private String coursewareUrl;

    /**
     * 培训状态（0：未发布，1：已发布，2：已结束）
     */
    private Integer status;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞量
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;
}
