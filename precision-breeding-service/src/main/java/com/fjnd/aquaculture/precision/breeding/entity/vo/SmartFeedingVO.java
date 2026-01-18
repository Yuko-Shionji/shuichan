package com.fjnd.aquaculture.precision.breeding.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 智能投喂VO类
 */
@Data
public class SmartFeedingVO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 设备ID
     */
    private String deviceId;
    
    /**
     * 养殖区域ID
     */
    private String areaId;
    
    /**
     * 养殖区域名称
     */
    private String areaName;
    
    /**
     * 投喂量（kg）
     */
    private Double feedingAmount;
    
    /**
     * 投喂频率（次/天）
     */
    private Integer feedingFrequency;
    
    /**
     * 投喂时间
     */
    private LocalDateTime feedingTime;
    
    /**
     * 投喂状态（0：未开始，1：进行中，2：已完成）
     */
    private Integer feedingStatus;
    
    /**
     * 投喂状态名称
     */
    private String feedingStatusName;
    
    /**
     * 饲料利用率（%）
     */
    private Double feedUtilization;
    
    /**
     * 残饵量（kg）
     */
    private Double residualFeed;
    
    /**
     * 投喂模式（1：定时投喂，2：智能投喂）
     */
    private Integer feedingMode;
    
    /**
     * 投喂模式名称
     */
    private String feedingModeName;
    
    /**
     * 智能决策依据
     */
    private String smartDecisionBasis;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
