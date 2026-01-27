#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
无人船数据采集上传脚本
功能：实现无人船搭载的传感器数据采集、处理和上报
"""

import time
import random
import json
import logging
import paho.mqtt.client as mqtt

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    filename='unmanned_ship_data_upload.log'
)
logger = logging.getLogger('unmanned_ship_data_upload')

class UnmannedShipSensor:
    """无人船传感器类"""
    
    def __init__(self, device_id, area_id):
        """
        初始化无人船传感器
        :param device_id: 设备ID
        :param area_id: 区域ID
        """
        self.device_id = device_id
        self.area_id = area_id
        self.sensor_types = [
            "water_temperature",
            "dissolved_oxygen",
            "ph",
            "salinity",
            "ammonia_nitrogen",
            "turbidity",
            "chlorophyll_a"
        ]
    
    def generate_device_data(self):
        """
        生成设备数据
        :return: 设备数据（JSON格式）
        """
        sensor_data = []
        
        # 生成传感器数据
        for sensor_type in self.sensor_types:
            if sensor_type == "water_temperature":
                value = round(random.uniform(18.0, 30.0), 2)
                unit = "°C"
            elif sensor_type == "dissolved_oxygen":
                value = round(random.uniform(4.0, 8.0), 2)
                unit = "mg/L"
            elif sensor_type == "ph":
                value = round(random.uniform(6.5, 8.5), 2)
                unit = "pH"
            elif sensor_type == "salinity":
                value = round(random.uniform(20.0, 35.0), 2)
                unit = "‰"
            elif sensor_type == "ammonia_nitrogen":
                value = round(random.uniform(0.01, 1.0), 3)
                unit = "mg/L"
            elif sensor_type == "turbidity":
                value = round(random.uniform(1.0, 50.0), 2)
                unit = "NTU"
            elif sensor_type == "chlorophyll_a":
                value = round(random.uniform(0.1, 10.0), 3)
                unit = "μg/L"
            
            sensor_data.append({
                "sensorType": sensor_type,
                "value": value,
                "unit": unit
            })
        
        # 生成鱼群数据
        fish_school_data = {
            "density": round(random.uniform(10, 100), 2),
            "average_size": round(random.uniform(10, 50), 2),
            "species": random.choice(["草鱼", "鲤鱼", "鲫鱼", "鳙鱼", "鲢鱼"]),
            "behavior": random.choice(["正常", "活跃", "不活跃", "聚集"])
        }
        
        # 生成设备状态数据
        device_status = {
            "batteryLevel": round(random.uniform(70, 100), 2),
            "signalStrength": round(random.uniform(70, 100), 2),
            "speed": round(random.uniform(0, 5), 2),
            "direction": random.randint(0, 360),
            "latitude": round(random.uniform(26.0, 27.0), 6),
            "longitude": round(random.uniform(119.0, 120.0), 6)
        }
        
        # 构建完整数据
        device_data = {
            "deviceId": self.device_id,
            "deviceType": "unmanned_ship",
            "areaId": self.area_id,
            "timestamp": time.strftime("%Y-%m-%dT%H:%M:%S+08:00"),
            "sensorData": sensor_data,
            "fishSchoolData": fish_school_data,
            "deviceStatus": device_status
        }
        
        return json.dumps(device_data, ensure_ascii=False)

class MQTT_Client:
    """MQTT客户端类"""
    
    def __init__(self, broker_url, port, username, password, client_id):
        """
        初始化MQTT客户端
        :param broker_url: MQTT broker地址
        :param port: MQTT broker端口
        :param username: 用户名
        :param password: 密码
        :param client_id: 客户端ID
        """
        self.broker_url = broker_url
        self.port = port
        self.username = username
        self.password = password
        self.client_id = client_id
        
        # 创建MQTT客户端
        self.client = mqtt.Client(client_id=self.client_id, clean_session=True)
        self.client.username_pw_set(self.username, self.password)
        
        # 设置回调函数
        self.client.on_connect = self._on_connect
        self.client.on_disconnect = self._on_disconnect
        self.client.on_publish = self._on_publish
    
    def _on_connect(self, client, userdata, flags, rc):
        """
        连接回调函数
        """
        if rc == 0:
            logger.info(f"MQTT连接成功")
        else:
            logger.error(f"MQTT连接失败，错误代码: {rc}")
    
    def _on_disconnect(self, client, userdata, rc):
        """
        断开连接回调函数
        """
        logger.info(f"MQTT断开连接，错误代码: {rc}")
    
    def _on_publish(self, client, userdata, mid):
        """
        发布回调函数
        """
        logger.info(f"MQTT消息发布成功，消息ID: {mid}")
    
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
        try:
            self.client.loop_stop()
            self.client.disconnect()
            logger.info(f"MQTT客户端断开连接成功")
        except Exception as e:
            logger.error(f"MQTT客户端断开连接失败: {str(e)}")
    
    def publish(self, topic, message):
        """
        发布消息
        :param topic: 主题
        :param message: 消息内容
        """
        try:
            result = self.client.publish(topic, message, qos=1)
            logger.info(f"MQTT消息发布中，消息ID: {result.mid}")
        except Exception as e:
            logger.error(f"MQTT消息发布失败: {str(e)}")
            raise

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
        "client_id": "unmanned_ship_client",
        "topic": "sensor/data/unmanned_ship"
    }
    
    # 无人船配置
    unmanned_ships = [
        UnmannedShipSensor("SHIP_001", "AREA001"),
        UnmannedShipSensor("SHIP_002", "AREA002"),
        UnmannedShipSensor("SHIP_003", "AREA003")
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
        logger.info("开始模拟无人船数据上报...")
        
        while True:
            for ship in unmanned_ships:
                # 生成传感器数据
                device_data = ship.generate_device_data()
                
                # 发布数据
                mqtt_client.publish(mqtt_config["topic"], device_data)
                
                # 随机延迟，模拟真实传感器的测量间隔
                time.sleep(random.randint(60, 120))
                
    except KeyboardInterrupt:
        logger.info("用户中断，停止数据上报")
    except Exception as e:
        logger.error(f"发生异常: {str(e)}")
    finally:
        mqtt_client.disconnect()

if __name__ == "__main__":
    main()
