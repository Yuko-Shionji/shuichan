#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
NB-IoT水质传感器数据上报脚本
功能：实现NB-IoT传感器数据的采集、处理和上报
版本：v1.0
日期：2026-01-15
"""

import time
import json
import random
import paho.mqtt.client as mqtt
import logging
from datetime import datetime, timezone
from typing import Dict, List, Any

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    filename='nbiot_sensor_log.log'
)
logger = logging.getLogger(__name__)

class NB_IoT_Sensor:
    """
    NB-IoT水质传感器类
    """
    
    def __init__(self, device_id: str, area_id: str):
        """
        初始化传感器
        
        Args:
            device_id: 设备ID
            area_id: 所属养殖区ID
        """
        self.device_id = device_id
        self.area_id = area_id
        self.device_type = "nbiot_sensor"
        self.battery_level = random.randint(70, 100)  # 初始电池电量
        self.signal_strength = random.randint(-90, -60)  # 初始信号强度
        
        # 传感器测量范围
        self.measurement_ranges = {
            "water_temperature": (15.0, 30.0),  # °C
            "dissolved_oxygen": (5.0, 9.0),     # mg/L
            "ph": (7.0, 9.0),                   # pH
            "salinity": (25.0, 35.0),           # ‰
            "ammonia_nitrogen": (0.0, 0.5)      # mg/L
        }
        
        # 上次测量值，用于模拟数据变化
        self.last_measurements = {
            "water_temperature": random.uniform(*self.measurement_ranges["water_temperature"]),
            "dissolved_oxygen": random.uniform(*self.measurement_ranges["dissolved_oxygen"]),
            "ph": random.uniform(*self.measurement_ranges["ph"]),
            "salinity": random.uniform(*self.measurement_ranges["salinity"]),
            "ammonia_nitrogen": random.uniform(*self.measurement_ranges["ammonia_nitrogen"])
        }
    
    def generate_sensor_data(self) -> List[Dict[str, Any]]:
        """
        生成传感器数据
        
        Returns:
            传感器数据列表
        """
        sensor_data = []
        
        for sensor_type, (min_val, max_val) in self.measurement_ranges.items():
            # 基于上次测量值生成新值，变化范围不超过±5%
            last_val = self.last_measurements[sensor_type]
            change = random.uniform(-0.05, 0.05) * last_val
            new_val = last_val + change
            
            # 确保在测量范围内
            new_val = max(min_val, min(new_val, max_val))
            
            # 更新上次测量值
            self.last_measurements[sensor_type] = new_val
            
            # 添加到传感器数据列表
            sensor_data.append({
                "sensorType": sensor_type,
                "value": round(new_val, 1),
                "unit": self._get_unit(sensor_type)
            })
        
        return sensor_data
    
    def _get_unit(self, sensor_type: str) -> str:
        """
        获取传感器类型对应的单位
        
        Args:
            sensor_type: 传感器类型
            
        Returns:
            单位字符串
        """
        units = {
            "water_temperature": "°C",
            "dissolved_oxygen": "mg/L",
            "ph": "pH",
            "salinity": "‰",
            "ammonia_nitrogen": "mg/L"
        }
        return units.get(sensor_type, "")
    
    def generate_device_data(self) -> Dict[str, Any]:
        """
        生成设备完整数据
        
        Returns:
            设备数据字典
        """
        # 更新电池电量（缓慢下降）
        if random.random() < 0.1:  # 10%概率降低电量
            self.battery_level = max(0, self.battery_level - 1)
        
        # 更新信号强度
        self.signal_strength = random.randint(-90, -60)
        
        # 生成数据
        device_data = {
            "deviceId": self.device_id,
            "deviceType": self.device_type,
            "areaId": self.area_id,
            "timestamp": datetime.now(timezone.utc).isoformat(),
            "sensorData": self.generate_sensor_data(),
            "batteryLevel": self.battery_level,
            "signalStrength": self.signal_strength
        }
        
        return device_data

class MQTT_Client:
    """
    MQTT客户端类
    """
    
    def __init__(self, broker_url: str, port: int, username: str, password: str, client_id: str):
        """
        初始化MQTT客户端
        
        Args:
            broker_url: MQTT broker地址
            port: MQTT broker端口
            username: 用户名
            password: 密码
            client_id: 客户端ID
        """
        self.broker_url = broker_url
        self.port = port
        self.username = username
        self.password = password
        self.client_id = client_id
        
        # 创建MQTT客户端
        self.client = mqtt.Client(client_id=client_id, clean_session=True)
        self.client.username_pw_set(username, password)
        
        # 设置回调函数
        self.client.on_connect = self._on_connect
        self.client.on_publish = self._on_publish
        self.client.on_disconnect = self._on_disconnect
    
    def _on_connect(self, client, userdata, flags, rc):
        """
        连接回调函数
        """
        if rc == 0:
            logger.info(f"MQTT连接成功，broker: {self.broker_url}:{self.port}")
        else:
            logger.error(f"MQTT连接失败，错误代码: {rc}")
    
    def _on_publish(self, client, userdata, mid):
        """
        发布消息回调函数
        """
        logger.info(f"消息发布成功，消息ID: {mid}")
    
    def _on_disconnect(self, client, userdata, rc):
        """
        断开连接回调函数
        """
        logger.info(f"MQTT断开连接，错误代码: {rc}")
    
    def connect(self):
        """
        连接MQTT broker
        """
        try:
            self.client.connect(self.broker_url, self.port, keepalive=60)
            self.client.loop_start()
            logger.info(f"MQTT客户端启动成功")
        except Exception as e:
            logger.error(f"MQTT客户端启动失败: {str(e)}")
            raise
    
    def disconnect(self):
        """
        断开MQTT连接
        """
        self.client.loop_stop()
        self.client.disconnect()
        logger.info("MQTT客户端已断开连接")
    
    def publish(self, topic: str, payload: Dict[str, Any], qos: int = 1):
        """
        发布消息
        
        Args:
            topic: 主题
            payload: 消息内容
            qos: QoS级别
        """
        try:
            payload_str = json.dumps(payload, ensure_ascii=False)
            result = self.client.publish(topic, payload_str, qos=qos)
            
            # 等待消息发布完成
            result.wait_for_publish()
            
            if result.rc == mqtt.MQTT_ERR_SUCCESS:
                logger.info(f"消息发布成功: topic={topic}, deviceId={payload['deviceId']}")
                return True
            else:
                logger.error(f"消息发布失败: topic={topic}, 错误代码={result.rc}")
                return False
                
        except Exception as e:
            logger.error(f"消息发布异常: topic={topic}, 错误信息={str(e)}")
            return False

def main():
    """
    主函数
    """
    # MQTT配置
    mqtt_config = {
        "broker_url": "localhost",
        "port": 1883,
        "username": "mqtt_user",
        "password": "mqtt_password",
        "client_id": "nbiot_sensor_client",
        "topic": "sensor/data/nbiot"
    }
    
    # 传感器配置
    sensors = [
        NB_IoT_Sensor("SENSOR_NB001", "AREA001"),
        NB_IoT_Sensor("SENSOR_NB002", "AREA001"),
        NB_IoT_Sensor("SENSOR_NB003", "AREA002"),
        NB_IoT_Sensor("SENSOR_NB004", "AREA002"),
        NB_IoT_Sensor("SENSOR_NB005", "AREA003")
    ]
    
    # 连接MQTT
    mqtt_client = MQTT_Client(
        mqtt_config["broker_url"],
        mqtt_config["port"],
        mqtt_config["username"],
        mqtt_config["password"],
        mqtt_config["client_id"]
    )
    
    try:
        mqtt_client.connect()
        
        # 模拟传感器数据上报
        logger.info("开始模拟传感器数据上报...")
        
        while True:
            for sensor in sensors:
                # 生成传感器数据
                device_data = sensor.generate_device_data()
                
                # 发布数据
                mqtt_client.publish(mqtt_config["topic"], device_data)
                
                # 随机延迟，模拟真实传感器的测量间隔
                time.sleep(random.randint(30, 60))
                
    except KeyboardInterrupt:
        logger.info("用户中断，停止数据上报")
    except Exception as e:
        logger.error(f"发生异常: {str(e)}")
    finally:
        mqtt_client.disconnect()

if __name__ == "__main__":
    main()