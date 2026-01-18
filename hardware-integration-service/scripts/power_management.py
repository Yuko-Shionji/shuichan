#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
电源管理脚本
功能：实现边缘服务器的电源状态监控、功耗管理和自动切换逻辑
版本：v1.0
日期：2026-01-15
"""

import time
import json
import logging
import threading
import random
from datetime import datetime
from typing import Dict, Any

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    filename='power_management_log.log'
)
logger = logging.getLogger(__name__)

# 电源管理配置
POWER_CONFIG = {
    # 电池配置
    'battery_capacity': 100,  # 电池容量 (Ah)
    'battery_voltage': 24,     # 电池电压 (V)
    'min_battery_level': 20,   # 最低电池电量 (%)
    'critical_battery_level': 10,  # 临界电池电量 (%)
    'max_battery_level': 100,  # 最高电池电量 (%)
    
    # 功耗配置
    'normal_power_consumption': 30,  # 正常功耗 (W)
    'low_power_consumption': 15,     # 低功耗模式功耗 (W)
    'critical_power_consumption': 5,  # 临界功耗模式功耗 (W)
    
    # 太阳能配置
    'max_solar_input': 200,    # 最大太阳能输入功率 (W)
    
    # 续航时间配置
    'target_battery_life': 8,   # 目标续航时间 (小时)
    
    # 检查间隔
    'check_interval': 60,       # 电源状态检查间隔 (秒)
    
    # 功耗管理策略
    'power_policies': {
        'normal': {
            'threshold': 50,    # 电池电量高于此值时使用正常模式
            'consumption': 30,  # W
            'services': ['video_monitoring', 'data_analysis', 'api_service', 'mqtt_broker']
        },
        'low_power': {
            'threshold': 20,    # 电池电量低于此值时使用低功耗模式
            'consumption': 15,  # W
            'services': ['api_service', 'mqtt_broker']
        },
        'critical_power': {
            'threshold': 10,    # 电池电量低于此值时使用临界功耗模式
            'consumption': 5,   # W
            'services': ['mqtt_broker']
        }
    }
}

class PowerManager:
    """
    电源管理器类
    """
    
    def __init__(self):
        """
        初始化电源管理器
        """
        self.battery_level = 100.0  # 电池电量 (%)
        self.solar_input = 0.0       # 太阳能输入功率 (W)
        self.power_consumption = POWER_CONFIG['normal_power_consumption']  # 当前功耗 (W)
        self.power_mode = 'normal'   # 当前电源模式
        self.is_grid_connected = True  # 是否连接电网
        self.is_charging = False     # 是否正在充电
        
        # 电源状态历史记录
        self.power_history = []
        
        # 电源状态检查线程
        self.check_thread = None
        self.is_running = False
    
    def start(self):
        """
        启动电源管理服务
        """
        self.is_running = True
        self.check_thread = threading.Thread(target=self._power_check_loop)
        self.check_thread.daemon = True
        self.check_thread.start()
        logger.info("电源管理服务已启动")
    
    def stop(self):
        """
        停止电源管理服务
        """
        self.is_running = False
        if self.check_thread:
            self.check_thread.join()
        logger.info("电源管理服务已停止")
    
    def _power_check_loop(self):
        """
        电源状态检查循环
        """
        while self.is_running:
            self.update_power_status()
            self.manage_power_mode()
            self.save_power_history()
            time.sleep(POWER_CONFIG['check_interval'])
    
    def update_power_status(self):
        """
        更新电源状态
        """
        # 在实际应用中，这里应该从硬件接口读取真实的电源状态
        # 这里使用模拟数据
        
        # 模拟电池电量变化
        if self.is_charging:
            # 充电时，电池电量增加
            charge_rate = (self.solar_input - self.power_consumption) / (POWER_CONFIG['battery_capacity'] * POWER_CONFIG['battery_voltage'] * 1000) * 3600
            self.battery_level = min(self.battery_level + charge_rate, POWER_CONFIG['max_battery_level'])
        else:
            # 放电时，电池电量减少
            discharge_rate = self.power_consumption / (POWER_CONFIG['battery_capacity'] * POWER_CONFIG['battery_voltage'] * 1000) * 3600
            self.battery_level = max(self.battery_level - discharge_rate, 0)
        
        # 模拟太阳能输入
        current_time = datetime.now().hour
        if 6 <= current_time <= 18:  # 白天有太阳能输入
            # 模拟太阳辐射强度随时间变化
            if 6 <= current_time < 12:
                solar_factor = (current_time - 6) / 6  # 从0到1递增
            else:
                solar_factor = (18 - current_time) / 6  # 从1到0递减
            self.solar_input = random.uniform(0, POWER_CONFIG['max_solar_input'] * solar_factor)
        else:  # 夜晚没有太阳能输入
            self.solar_input = 0
        
        # 判断是否连接电网
        # 这里模拟台风天气导致的电网断电
        if random.random() < 0.01:  # 1%的概率模拟电网断电
            self.is_grid_connected = False
            logger.warning("电网已断开，切换到电池供电")
        elif random.random() < 0.05 and not self.is_grid_connected:  # 5%的概率模拟电网恢复
            self.is_grid_connected = True
            logger.info("电网已恢复，切换到电网供电")
        
        # 判断是否正在充电
        if (self.is_grid_connected or self.solar_input > self.power_consumption) and self.battery_level < POWER_CONFIG['max_battery_level']:
            self.is_charging = True
        else:
            self.is_charging = False
    
    def manage_power_mode(self):
        """
        管理电源模式
        """
        # 根据电池电量和电源状态选择合适的电源模式
        new_power_mode = self.power_mode
        
        if not self.is_grid_connected:  # 电网断开时
            if self.battery_level <= POWER_CONFIG['power_policies']['critical_power']['threshold']:
                new_power_mode = 'critical_power'
            elif self.battery_level <= POWER_CONFIG['power_policies']['low_power']['threshold']:
                new_power_mode = 'low_power'
            else:
                new_power_mode = 'normal'
        else:
            # 电网连接时，使用正常模式
            new_power_mode = 'normal'
        
        # 如果电源模式发生变化，执行相应的操作
        if new_power_mode != self.power_mode:
            self.switch_power_mode(new_power_mode)
    
    def switch_power_mode(self, new_mode):
        """
        切换电源模式
        
        Args:
            new_mode: 新的电源模式
        """
        logger.info(f"切换电源模式: {self.power_mode} -> {new_mode}")
        
        # 更新电源模式
        self.power_mode = new_mode
        
        # 更新功耗设置
        self.power_consumption = POWER_CONFIG['power_policies'][new_mode]['consumption']
        
        # 执行相应的服务管理操作
        services = POWER_CONFIG['power_policies'][new_mode]['services']
        self.manage_services(services)
        
        # 记录电源模式切换
        self.log_power_event(f"Power mode switched to {new_mode}", "mode_switch")
    
    def manage_services(self, services):
        """
        管理服务
        
        Args:
            services: 需要运行的服务列表
        """
        # 在实际应用中，这里应该启动或停止相应的服务
        # 这里只记录日志
        logger.info(f"当前运行的服务: {', '.join(services)}")
    
    def calculate_battery_life(self):
        """
        计算剩余电池续航时间
        
        Returns:
            剩余续航时间 (小时)
        """
        if self.is_charging:
            return float('inf')  # 充电时，续航时间无限
        
        # 计算剩余电池容量
        remaining_capacity = (self.battery_level / 100) * POWER_CONFIG['battery_capacity']  # Ah
        
        # 计算续航时间
        battery_life = (remaining_capacity * POWER_CONFIG['battery_voltage']) / self.power_consumption  # 小时
        
        return battery_life
    
    def save_power_history(self):
        """
        保存电源状态历史记录
        """
        power_status = {
            'timestamp': datetime.now().strftime('%Y-%m-%d %H:%M:%S'),
            'battery_level': self.battery_level,
            'solar_input': self.solar_input,
            'power_consumption': self.power_consumption,
            'power_mode': self.power_mode,
            'is_grid_connected': self.is_grid_connected,
            'is_charging': self.is_charging,
            'remaining_battery_life': self.calculate_battery_life()
        }
        
        self.power_history.append(power_status)
        
        # 只保留最近24小时的历史记录
        if len(self.power_history) > 24 * 3600 // POWER_CONFIG['check_interval']:
            self.power_history.pop(0)
        
        # 保存到文件
        self._save_history_to_file()
    
    def _save_history_to_file(self):
        """
        将电源状态历史记录保存到文件
        """
        try:
            with open('power_history.json', 'w') as f:
                json.dump(self.power_history, f, indent=2, ensure_ascii=False)
        except Exception as e:
            logger.error(f"保存电源历史记录失败: {e}")
    
    def log_power_event(self, message, event_type):
        """
        记录电源事件
        
        Args:
            message: 事件消息
            event_type: 事件类型
        """
        event = {
            'timestamp': datetime.now().strftime('%Y-%m-%d %H:%M:%S'),
            'event_type': event_type,
            'message': message,
            'power_status': {
                'battery_level': self.battery_level,
                'power_mode': self.power_mode,
                'is_grid_connected': self.is_grid_connected
            }
        }
        
        logger.info(f"电源事件 [{event_type}]: {message}")
        
        # 在实际应用中，这里可以将事件发送到监控系统
    
    def get_power_status(self) -> Dict[str, Any]:
        """
        获取当前电源状态
        
        Returns:
            电源状态字典
        """
        return {
            'timestamp': datetime.now().strftime('%Y-%m-%d %H:%M:%S'),
            'battery_level': round(self.battery_level, 2),
            'solar_input': round(self.solar_input, 2),
            'power_consumption': round(self.power_consumption, 2),
            'power_mode': self.power_mode,
            'is_grid_connected': self.is_grid_connected,
            'is_charging': self.is_charging,
            'remaining_battery_life': round(self.calculate_battery_life(), 2),
            'target_battery_life': POWER_CONFIG['target_battery_life']
        }

def main():
    """
    主函数
    """
    # 创建电源管理器实例
    power_manager = PowerManager()
    
    # 启动电源管理服务
    power_manager.start()
    
    try:
        # 保持程序运行
        while True:
            # 打印当前电源状态
            power_status = power_manager.get_power_status()
            print(json.dumps(power_status, indent=2, ensure_ascii=False))
            print("-" * 50)
            time.sleep(5)
    except KeyboardInterrupt:
        # 停止电源管理服务
        power_manager.stop()
        print("程序已退出")

if __name__ == "__main__":
    main()