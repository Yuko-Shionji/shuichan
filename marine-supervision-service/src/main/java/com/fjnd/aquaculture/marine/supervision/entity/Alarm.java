package com.fjnd.aquaculture.marine.supervision.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 养殖密度报警实体类
 */
@Data
@TableName("t_alarm")
public class Alarm {
    /**
     * 主键ID
     */
    @TableId
    private Long id;
    
    /**
     * 养殖区域ID
     */
    private Long areaId;
    
    /**
     * 养殖区域名称
     */
    private String areaName;
    
    /**
     * 报警类型：1-密度超标 2-密度异常变化 3-环境因素异常
     */
    private Integer alarmType;
    
    /**
     * 报警等级：1-警告 2-严重
     */
    private Integer alarmLevel;
    
    /**
     * 当前密度值
     */
    private Double currentDensity;
    
    /**
     * 最大允许密度
     */
    private Double maxAllowedDensity;
    
    /**
     * 报警描述
     */
    private String alarmDescription;
    
    /**
     * 报警时间
     */
    private LocalDateTime alarmTime;
    
    /**
     * 处理状态：0-未处理 1-已处理 2-已忽略
     */
    private Integer status;
    
    /**
     * 处理人
     */
    private String handler;
    
    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
    
    /**
     * 处理备注
     */
    private String handleRemark;
}