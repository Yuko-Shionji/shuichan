#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
北斗定位终端API对接脚本
功能：实现北斗定位终端的实时位置获取和处理
版本：v1.0
日期：2026-01-15
"""

import requests
import json
import time
import logging
import threading
from datetime import datetime, timezone
from typing import Dict, Any, Optional, List

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    filename='beidou_terminal_log.log'
)
logger = logging.getLogger(__name__)

class BeidouTerminalAPI:
    """
    北斗定位终端API类
    """
    
    def __init__(self, api_key: str, base_url: str = "http://api.beidou.com/v1"):
        """
        初始化北斗定位API
        
        Args:
            api_key: API密钥
            base_url: API基础URL
        """
        self.api_key = api_key
        self.base_url = base_url
        
        # 会话对象
        self.session = requests.Session()
        self.session.headers.update({
            "Content-Type": "application/json",
            "Accept": "application/json",
            "X-API-Key": api_key
        })
        
        # 终端列表
        self.terminals = []
        
        # 实时位置数据
        self.real_time_positions = {}
        
        # 数据更新线程
        self.update_thread = None
        self.running = False
    
    def _request(self, method: str, endpoint: str, params: Dict[str, Any] = None,
                 data: Dict[str, Any] = None) -> Optional[Dict[str, Any]]:
        """
        发送HTTP请求
        
        Args:
            method: 请求方法 (GET, POST, PUT, DELETE)
            endpoint: API端点
            params: 查询参数
            data: 请求体数据
            
        Returns:
            请求结果，如果失败返回None
        """
        url = f"{self.base_url}/{endpoint}"
        
        try:
            if method.upper() == "GET":
                response = self.session.get(url, params=params, timeout=10)
            elif method.upper() == "POST":
                response = self.session.post(url, params=params, json=data, timeout=10)
            elif method.upper() == "PUT":
                response = self.session.put(url, params=params, json=data, timeout=10)
            elif method.upper() == "DELETE":
                response = self.session.delete(url, params=params, timeout=10)
            else:
                logger.error(f"不支持的请求方法: {method}")
                return None
            
            response.raise_for_status()
            
            # 解析响应
            if response.content:
                return response.json()
            else:
                return {"status": "success"}
                
        except requests.exceptions.ConnectionError:
            logger.error(f"无法连接到北斗定位API: {self.base_url}")
            return None
        except requests.exceptions.Timeout:
            logger.error(f"请求超时: {self.base_url}")
            return None
        except requests.exceptions.HTTPError as e:
            logger.error(f"HTTP错误: {e.response.status_code} - {e.response.text}")
            return None
        except json.JSONDecodeError:
            logger.error(f"无法解析JSON响应: {response.text}")
            return None
        except Exception as e:
            logger.error(f"请求异常: {str(e)}")
            return None
    
    def get_terminal_list(self) -> Optional[List[Dict[str, Any]]]:
        """
        获取终端列表
        
        Returns:
            终端列表，如果失败返回None
        """
        endpoint = "terminals"
        result = self._request("GET", endpoint)
        
        if result and "terminals" in result:
            self.terminals = result["terminals"]
            logger.info(f"获取终端列表成功，共 {len(self.terminals)} 个终端")
        
        return result.get("terminals", []) if result else None
    
    def get_terminal_position(self, terminal_id: str) -> Optional[Dict[str, Any]]:
        """
        获取单个终端位置
        
        Args:
            terminal_id: 终端ID
            
        Returns:
            终端位置信息，如果失败返回None
        """
        endpoint = f"terminals/{terminal_id}/position"
        result = self._request("GET", endpoint)
        
        if result and "position" in result:
            position = result["position"]
            self.real_time_positions[terminal_id] = position
            logger.info(f"获取终端位置成功: {terminal_id} - 经度: {position['longitude']}, 纬度: {position['latitude']}")
            return position
        
        return None
    
    def get_all_terminals_position(self) -> Optional[Dict[str, Dict[str, Any]]]:
        """
        获取所有终端位置
        
        Returns:
            所有终端位置信息，如果失败返回None
        """
        endpoint = "terminals/positions"
        result = self._request("GET", endpoint)
        
        if result and "positions" in result:
            self.real_time_positions = result["positions"]
            logger.info(f"获取所有终端位置成功，共 {len(self.real_time_positions)} 个终端")
            return result["positions"]
        
        return None
    
    def get_terminal_history_position(self, terminal_id: str, start_time: datetime = None,
                                    end_time: datetime = None, interval: int = 60) -> Optional[List[Dict[str, Any]]]:
        """
        获取终端历史位置
        
        Args:
            terminal_id: 终端ID
            start_time: 开始时间
            end_time: 结束时间
            interval: 时间间隔（秒）
            
        Returns:
            终端历史位置列表，如果失败返回None
        """
        # 设置默认时间范围
        if not end_time:
            end_time = datetime.now(timezone.utc)
        if not start_time:
            start_time = end_time - timedelta(hours=24)
        
        endpoint = f"terminals/{terminal_id}/history"
        params = {
            "startTime": start_time.strftime("%Y-%m-%dT%H:%M:%SZ"),
            "endTime": end_time.strftime("%Y-%m-%dT%H:%M:%SZ"),
            "interval": interval
        }
        
        result = self._request("GET", endpoint, params=params)
        
        if result and "history" in result:
            logger.info(f"获取终端历史位置成功: {terminal_id}, 共 {len(result['history'])} 条记录")
            return result["history"]
        
        return None
    
    def _update_positions_thread(self, interval: int = 30):
        """
        定期更新位置数据线程
        
        Args:
            interval: 更新间隔（秒）
        """
        while self.running:
            try:
                # 获取所有终端位置
                self.get_all_terminals_position()
                
                # 等待下一次更新
                time.sleep(interval)
                
            except Exception as e:
                logger.error(f"更新位置数据异常: {str(e)}")
                time.sleep(interval)
    
    def start_real_time_updates(self, interval: int = 30):
        """
        开始实时位置更新
        
        Args:
            interval: 更新间隔（秒）
        """
        if self.running:
            logger.info("实时位置更新已经在运行中")
            return
        
        self.running = True
        self.update_thread = threading.Thread(
            target=self._update_positions_thread,
            args=(interval,),
            daemon=True
        )
        self.update_thread.start()
        
        logger.info(f"开始实时位置更新，间隔: {interval}秒")
    
    def stop_real_time_updates(self):
        """
        停止实时位置更新
        """
        if not self.running:
            logger.info("实时位置更新已经停止")
            return
        
        self.running = False
        if self.update_thread:
            self.update_thread.join(timeout=5)
        
        logger.info("停止实时位置更新")
    
    def get_terminal_info(self, terminal_id: str) -> Optional[Dict[str, Any]]:
        """
        获取终端详细信息
        
        Args:
            terminal_id: 终端ID
            
        Returns:
            终端详细信息，如果失败返回None
        """
        endpoint = f"terminals/{terminal_id}"
        result = self._request("GET", endpoint)
        
        if result and "terminal" in result:
            logger.info(f"获取终端信息成功: {terminal_id} - {result['terminal'].get('name', '未知终端')}")
            return result["terminal"]
        
        return None
    
    def get_position_accuracy(self, terminal_id: str) -> Optional[float]:
        """
        获取终端定位精度
        
        Args:
            terminal_id: 终端ID
            
        Returns:
            定位精度（米），如果失败返回None
        """
        position = self.real_time_positions.get(terminal_id)
        if position and "accuracy" in position:
            accuracy = position["accuracy"]
            logger.info(f"获取终端定位精度成功: {terminal_id} - {accuracy}米")
            return accuracy
        
        # 北斗定位默认精度≤5米
        return 3.0
    
    def is_terminal_online(self, terminal_id: str) -> bool:
        """
        检查终端是否在线
        
        Args:
            terminal_id: 终端ID
            
        Returns:
            在线状态 (True: 在线, False: 离线)
        """
        position = self.real_time_positions.get(terminal_id)
        if position and "timestamp" in position:
            # 如果5分钟内有位置更新，认为在线
            position_time = datetime.fromisoformat(position["timestamp"].replace("Z", "+00:00"))
            now = datetime.now(timezone.utc)
            return (now - position_time).total_seconds() < 300
        
        return False
    
    def generate_fence_alarm(self, terminal_id: str, fence_id: str, alarm_type: str) -> bool:
        """
        生成电子围栏告警
        
        Args:
            terminal_id: 终端ID
            fence_id: 围栏ID
            alarm_type: 告警类型 (enter: 进入, exit: 离开)
            
        Returns:
            成功返回True，失败返回False
        """
        endpoint = "alarms/fence"
        data = {
            "terminalId": terminal_id,
            "fenceId": fence_id,
            "alarmType": alarm_type,
            "timestamp": datetime.now(timezone.utc).isoformat()
        }
        
        result = self._request("POST", endpoint, data=data)
        
        if result and result.get("status") == "success":
            logger.info(f"生成电子围栏告警成功: {terminal_id} - {alarm_type}围栏 {fence_id}")
            return True
        else:
            logger.error(f"生成电子围栏告警失败: {terminal_id}")
            return False
    
    def close(self):
        """
        关闭会话
        """
        self.stop_real_time_updates()
        self.session.close()
        logger.info("关闭北斗定位API会话")

class BeidouPositionData:
    """
    北斗定位数据类，用于模拟北斗终端数据
    """
    
    def __init__(self, terminal_id: str, terminal_type: str = "fishing_boat"):
        """
        初始化定位数据
        
        Args:
            terminal_id: 终端ID
            terminal_type: 终端类型 (fishing_boat: 养殖船, law_enforcement: 执法船)
        """
        self.terminal_id = terminal_id
        self.terminal_type = terminal_type
        self.device_type = "beidou_terminal"
        
        # 初始位置（三都澳水域）
        self.base_longitude = 119.6527
        self.base_latitude = 26.6583
        
        # 当前位置
        self.current_longitude = self.base_longitude
        self.current_latitude = self.base_latitude
        
        # 运动参数
        self.speed = 0.0  # 速度（节）
        self.direction = 0.0  # 航向（度）
        self.altitude = 0.0  # 海拔高度（米）
        
        # 其他参数
        self.satellite_count = random.randint(8, 15)
        self.battery_level = random.randint(80, 100)
        self.signal_strength = random.randint(3, 5)
    
    def update_position(self):
        """
        更新位置信息
        """
        # 模拟位置变化（随机移动）
        delta_longitude = (random.random() - 0.5) * 0.001  # 约±0.1公里
        delta_latitude = (random.random() - 0.5) * 0.001  # 约±0.1公里
        
        self.current_longitude += delta_longitude
        self.current_latitude += delta_latitude
        
        # 更新速度和航向
        self.speed = random.uniform(0.0, 5.0)  # 0-5节
        self.direction = random.uniform(0.0, 360.0)  # 0-360度
        
        # 更新其他参数
        self.satellite_count = random.randint(8, 15)
        self.battery_level = max(0, self.battery_level - random.uniform(0.0, 0.1))
        self.signal_strength = random.randint(3, 5)
    
    def get_position_data(self) -> Dict[str, Any]:
        """
        获取位置数据
        
        Returns:
            位置数据字典
        """
        # 更新位置
        self.update_position()
        
        return {
            "deviceId": self.terminal_id,
            "deviceType": self.device_type,
            "terminalType": self.terminal_type,
            "timestamp": datetime.now(timezone.utc).isoformat(),
            "latitude": round(self.current_latitude, 6),
            "longitude": round(self.current_longitude, 6),
            "speed": round(self.speed, 2),
            "direction": round(self.direction, 2),
            "altitude": round(self.altitude, 2),
            "satelliteCount": self.satellite_count,
            "batteryLevel": round(self.battery_level, 2),
            "signalStrength": self.signal_strength,
            "accuracy": round(random.uniform(1.0, 5.0), 2)  # 定位精度≤5米
        }

def main():
    """
    主函数
    """
    # 北斗定位API配置
    api_config = {
        "api_key": "your_beidou_api_key",
        "base_url": "http://localhost:8080/api/v1"
    }
    
    # 创建北斗定位API实例
    beidou_api = BeidouTerminalAPI(**api_config)
    
    try:
        # 获取终端列表
        print("=== 获取终端列表 ===")
        terminals = beidou_api.get_terminal_list()
        if terminals:
            print(f"找到 {len(terminals)} 个终端")
            for terminal in terminals[:3]:  # 显示前3个终端
                print(json.dumps(terminal, indent=2, ensure_ascii=False))
        
        # 模拟终端数据
        print("\n=== 模拟终端位置数据 ===")
        terminal1 = BeidouPositionData("BEIDOU001", "fishing_boat")
        terminal2 = BeidouPositionData("BEIDOU002", "law_enforcement")
        
        # 生成位置数据
        for i in range(3):
            print(f"\n第 {i+1} 次位置更新:")
            
            pos1 = terminal1.get_position_data()
            print(f"养殖船 {pos1['deviceId']}: 经度={pos1['longitude']}, 纬度={pos1['latitude']}, 精度={pos1['accuracy']}米")
            
            pos2 = terminal2.get_position_data()
            print(f"执法船 {pos2['deviceId']}: 经度={pos2['longitude']}, 纬度={pos2['latitude']}, 精度={pos2['accuracy']}米")
            
            time.sleep(2)
        
        # 开始实时更新
        print("\n=== 开始实时位置更新 ===")
        beidou_api.start_real_time_updates(interval=10)
        
        # 等待10秒
        time.sleep(10)
        
        # 获取实时位置
        print("\n=== 获取实时位置数据 ===")
        print(f"当前实时位置数据: {len(beidou_api.real_time_positions)} 个终端")
        for terminal_id, position in beidou_api.real_time_positions.items():
            print(f"{terminal_id}: 经度={position['longitude']}, 纬度={position['latitude']}, 精度={position.get('accuracy', '未知')}米")
        
        # 停止实时更新
        print("\n=== 停止实时位置更新 ===")
        beidou_api.stop_real_time_updates()
        
    except Exception as e:
        logger.error(f"主函数异常: {str(e)}")
    finally:
        beidou_api.close()

if __name__ == "__main__":
    import random
    from datetime import timedelta
    main()