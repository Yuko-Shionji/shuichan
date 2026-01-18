package com.fjnd.aquaculture.data.integration.entity;

import com.influxdb.annotations.Column;
import com.influxdb.annotations.Measurement;
import lombok.Data;

import java.time.Instant;

/**
 * 传感器数据实体类
 */
@Data
@Measurement(name = "sensor_data")
public class SensorData {

    /**
     * 时间戳
     */
    @Column(timestamp = true)
    private Instant time;

    /**
     * 设备ID
     */
    @Column(tag = true)
    private String deviceId;

    /**
     * 设备类型
     */
    @Column(tag = true)
    private String deviceType;

    /**
     * 养殖区域ID
     */
    @Column(tag = true)
    private String areaId;

    /**
     * 传感器类型
     */
    @Column(tag = true)
    private String sensorType;

    /**
     * 数据值
     */
    @Column
    private Double value;

    /**
     * 单位
     */
    @Column
    private String unit;

    /**
     * 数据状态（0：正常，1：异常）
     */
    @Column
    private Integer status;
}
