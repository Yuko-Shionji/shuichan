#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
无人机数据采集上传脚本
功能：实现无人机搭载的传感器数据采集、处理和上报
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
    filename='drone_data_upload.log'
)
logger = logging.getLogger('drone_data_upload')

class DroneSensor:
    """无人机传感器类"""
    
    def __init__(self, device_id, area_id):
        """
        初始化无人机传感器
        :param device_id: 设备ID
        :param area_id: 区域ID
        """
        self.device_id = device_id
        self.area_id = area_id
        self.sensor_types = [
            "water_temperature",
            "ph",
            "turbidity",
            "cod",
            "suspended_solids",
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
            elif sensor_type == "ph":
                value = round(random.uniform(6.5, 8.5), 2)
                unit = "pH"
            elif sensor_type == "turbidity":
                value = round(random.uniform(1.0, 50.0), 2)
                unit = "NTU"
            elif sensor_type == "cod":
                value = round(random.uniform(10.0, 100.0), 2)
                unit = "mg/L"
            elif sensor_type == "suspended_solids":
                value = round(random.uniform(10.0, 200.0), 2)
                unit = "mg/L"
            elif sensor_type == "chlorophyll_a":
                value = round(random.uniform(0.1, 10.0), 3)
                unit = "μg/L"
            
            sensor_data.append({
                "sensorType": sensor_type,
                "value": value,
                "unit": unit
            })
        
        # 生成鱼塘边界数据
        pond_boundary = {
            "pondId": f"POND_{random.randint(100, 999)}",
            "area": round(random.uniform(0.1, 10.0), 2),
            "perimeter": round(random.uniform(100, 1000), 2),
            "coordinates": [
                [round(random.uniform(119.0, 120.0), 6), round(random.uniform(26.0, 27.0), 6)],
                [round(random.uniform(119.0, 120.0), 6), round(random.uniform(26.0, 27.0), 6)],
                [round(random.uniform(119.0, 120.0), 6), round(random.uniform(26.0, 27.0), 6)],
                [round(random.uniform(119.0, 120.0), 6), round(random.uniform(26.0, 27.0), 6)]
            ]
        }
        
        # 生成违规行为检测数据
        violation_detection = {
            "hasViolation": random.choice([True, False]),
            "violationType": random.choice(["illegal_discharge", "overfeeding", "dead_fish", "none"]),
            "confidence": round(random.uniform(0.7, 1.0), 2),
            "location": {
                "latitude": round(random.uniform(26.0, 27.0), 6),
                "longitude": round(random.uniform(119.0, 120.0), 6)
            }
        }
        
        # 生成设备状态数据
        device_status = {
            "batteryLevel": round(random.uniform(50, 100), 2),
            "signalStrength": round(random.uniform(70, 100), 2),
            "altitude": round(random.uniform(50, 200), 2),
            "speed": round(random.uniform(0, 50), 2),
            "direction": random.randint(0, 360),
            "latitude": round(random.uniform(26.0, 27.0), 6),
            "longitude": round(random.uniform(119.0, 120.0), 6)
        }
        
        # 构建完整数据
        device_data = {
            "deviceId": self.device_id,
            "deviceType": "drone",
            "areaId": self.area_id,
            "timestamp": time.strftime("%Y-%m-%dT%H:%M:%S+08:00"),
            "sensorData": sensor_data,
            "pondBoundary": pond_boundary,
            "violationDetection": violation_detection,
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
        "client_id": "drone_client",
        "topic": "sensor/data/drone"
    }
    
    # 无人机配置
    drones = [
        DroneSensor("DRONE_001", "AREA001"),
        DroneSensor("DRONE_002", "AREA002"),
        DroneSensor("DRONE_003", "AREA003")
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
        logger.info("开始模拟无人机数据上报...")
        
        while True:
            for drone in drones:
                # 生成传感器数据
                device_data = drone.generate_device_data()
                
                # 发布数据
                mqtt_client.publish(mqtt_config["topic"], device_data)
                
                # 随机延迟，模拟真实传感器的测量间隔
                time.sleep(random.randint(120, 180))
                
    except KeyboardInterrupt:
        logger.info("用户中断，停止数据上报")
    except Exception as e:
        logger.error(f"发生异常: {str(e)}")
    finally:
        mqtt_client.disconnect()

if __name__ == "__main__":
    main()
