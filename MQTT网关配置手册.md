# MQTT网关配置手册

## 1. 网关概述

### 1.1 网关功能
MQTT边缘网关是连接感知层设备和平台层的核心设备，主要功能包括：
- 数据本地汇聚和预处理
- 协议转换（如Modbus→MQTT、串口数据→JSON）
- 本地数据缓存（网络中断时可存储7天数据）
- 数据加密和压缩
- 设备管理和监控

### 1.2 适用范围
本手册适用于宁德市水产养殖监测平台的MQTT边缘网关配置，包括岸基网关和海上网关。

## 2. 硬件配置

### 2.1 硬件规格
| 参数 | 配置 |
|------|------|
| CPU | ARM Cortex-A72 四核 1.5GHz |
| 内存 | 2GB DDR4 |
| 存储 | 16GB eMMC + 可扩展SD卡（最大1TB） |
| 网络接口 | 2个千兆以太网端口 |
| 串口 | 2个RS485接口，2个RS232接口 |
| 无线接口 | LoRaWAN模块（支持868MHz/915MHz） |
| 供电 | DC 12V/2A，支持太阳能+锂电池供电 |
| 工作温度 | -20℃~60℃ |
| 防护等级 | IP65（防水防尘） |

### 2.2 硬件连接
1. **电源连接**：将12V电源适配器连接到网关的电源接口
2. **网络连接**：使用网线将网关的ETH0接口连接到路由器或交换机
3. **串口设备连接**：将Modbus设备或串口设备连接到网关的RS485/RS232接口
4. **LoRa设备连接**：确保LoRa设备在网关的覆盖范围内

## 3. 软件配置

### 3.1 网关操作系统
- 基于Linux的嵌入式操作系统
- 支持Docker容器化部署
- 支持远程SSH登录

### 3.2 软件安装
1. 登录网关管理界面（默认地址：http://192.168.1.1，用户名：admin，密码：admin123）
2. 进入"系统设置"→"软件更新"，下载并安装最新版本的网关软件
3. 安装完成后，重启网关

### 3.3 MQTT客户端配置

#### 3.3.1 基本配置
```json
{
  "mqtt": {
    "broker": "mqtt.fjnd-aquaculture.com",
    "port": 1883,
    "username": "gateway_user",
    "password": "gateway_password",
    "client_id": "GW-宁德-霞浦-网箱001-001",
    "keepalive": 60,
    "qos": 1
  }
}
```

#### 3.3.2 消息重试配置
```json
{
  "retry": {
    "max_attempts": 3,
    "interval": 5,
    "backoff_factor": 1.5
  }
}
```

## 4. 网络配置

### 4.1 以太网配置

#### 4.1.1 静态IP配置
```bash
# 编辑网络配置文件
sudo nano /etc/network/interfaces

# 配置ETH0接口
auto eth0
iface eth0 inet static
address 192.168.1.100
netmask 255.255.255.0
gateway 192.168.1.1
dns-nameservers 8.8.8.8 114.114.114.114

# 重启网络服务
sudo systemctl restart networking
```

#### 4.1.2 DHCP配置
```bash
# 编辑网络配置文件
sudo nano /etc/network/interfaces

# 配置ETH0接口
auto eth0
iface eth0 inet dhcp

# 重启网络服务
sudo systemctl restart networking
```

### 4.2 无线配置

#### 4.2.1 LoRaWAN配置
```json
{
  "lora": {
    "mode": "gateway",
    "frequency_band": "CN470",
    "rx_channels": [
      { "freq": 470.3, "sf": 7 },
      { "freq": 470.5, "sf": 8 },
      { "freq": 470.7, "sf": 9 },
      { "freq": 470.9, "sf": 10 }
    ],
    "tx_power": 17,
    "duty_cycle": 10
  }
}
```

## 5. 协议转换配置

### 5.1 Modbus→MQTT转换配置

#### 5.1.1 Modbus设备配置
```json
{
  "modbus_devices": [
    {
      "id": "ZG-宁德-霞浦-网箱001-001",
      "type": "rtu",
      "port": "/dev/ttyUSB0",
      "baudrate": 9600,
      "parity": "none",
      "stopbits": 1,
      "slave_id": 1,
      "scan_interval": 60,
      "registers": [
        {
          "name": "runningStatus",
          "address": 0,
          "type": "holding",
          "length": 1,
          "unit": "",
          "factor": 1.0
        },
        {
          "name": "power",
          "address": 1,
          "type": "holding",
          "length": 1,
          "unit": "kW",
          "factor": 0.1
        },
        {
          "name": "oxygenIncrease",
          "address": 2,
          "type": "holding",
          "length": 1,
          "unit": "kg/h",
          "factor": 0.1
        },
        {
          "name": "waterLevel",
          "address": 3,
          "type": "holding",
          "length": 1,
          "unit": "m",
          "factor": 0.01
        }
      ]
    }
  ]
}
```

#### 5.1.2 Modbus→MQTT映射配置
```json
{
  "modbus_to_mqtt": {
    "device_id": "ZG-宁德-霞浦-网箱001-001",
    "topic": "devices/ZG-宁德-霞浦-网箱001-001/data",
    "data_type": "aeratorStatus",
    "mapping": {
      "runningStatus": "runningStatus",
      "power": "power",
      "oxygenIncrease": "oxygenIncrease",
      "waterLevel": "waterLevel"
    }
  }
}
```

### 5.2 串口数据→JSON转换配置

#### 5.2.1 串口设备配置
```json
{
  "serial_devices": [
    {
      "id": "CW-宁德-福安-育苗池001-001",
      "port": "/dev/ttyUSB1",
      "baudrate": 115200,
      "parity": "none",
      "stopbits": 1,
      "databits": 8,
      "timeout": 1
    }
  ]
}
```

#### 5.2.2 串口数据解析配置
```json
{
  "serial_to_json": {
    "device_id": "CW-宁德-福安-育苗池001-001",
    "topic": "devices/CW-宁德-福安-育苗池001-001/data",
    "data_type": "waterQuality",
    "delimiter": ",",
    "mapping": {
      "temp": {
        "name": "waterTemperature",
        "unit": "℃",
        "type": "float"
      },
      "do": {
        "name": "dissolvedOxygen",
        "unit": "mg/L",
        "type": "float"
      },
      "ph": {
        "name": "phValue",
        "unit": "",
        "type": "float"
      },
      "salinity": {
        "name": "salinity",
        "unit": "‰",
        "type": "float"
      }
    }
  }
}
```

## 6. 本地缓存配置

### 6.1 缓存配置
```json
{
  "cache": {
    "enabled": true,
    "storage_path": "/data/cache",
    "max_size": "10GB",
    "max_age": 7,
    "compression": "gzip",
    "sync_interval": 300
  }
}
```

### 6.2 数据补发配置
```json
{
  "retransmission": {
    "enabled": true,
    "batch_size": 100,
    "max_retries": 5,
    "retry_interval": 300
  }
}
```

## 7. 安全配置

### 7.1 数据加密配置
```json
{
  "security": {
    "tls": {
      "enabled": true,
      "ca_cert": "/etc/certs/ca.crt",
      "client_cert": "/etc/certs/client.crt",
      "client_key": "/etc/certs/client.key"
    },
    "data_encryption": {
      "enabled": true,
      "algorithm": "AES-256-CBC",
      "key": "your_encryption_key_here"
    }
  }
}
```

### 7.2 访问控制配置
```json
{
  "access_control": {
    "ssh": {
      "enabled": true,
      "port": 22,
      "allow_root_login": false,
      "allowed_ips": ["192.168.1.0/24"]
    },
    "web": {
      "enabled": true,
      "port": 80,
      "ssl_port": 443,
      "ssl_enabled": true,
      "allowed_ips": ["192.168.1.0/24"]
    }
  }
}
```

## 8. 监控与维护

### 8.1 系统监控

#### 8.1.1 监控界面
通过网关管理界面可以查看：
- CPU使用率、内存使用率、磁盘使用率
- 网络连接状态和流量
- 设备连接状态
- 数据传输统计

#### 8.1.2 日志配置
```json
{
  "logging": {
    "level": "info",
    "file": "/var/log/gateway.log",
    "max_size": "10MB",
    "max_backups": 5
  }
}
```

### 8.2 定期维护
- **每周**：检查网关运行状态和设备连接状态
- **每月**：清理日志文件和临时文件
- **每季度**：升级网关软件到最新版本
- **每半年**：检查硬件设备和连接线

## 9. 故障排除

### 9.1 常见故障

#### 9.1.1 网关无法连接到MQTT服务器
**症状**：网关日志显示"MQTT connection failed"
**排查步骤**：
1. 检查网络连接是否正常
2. 检查MQTT服务器地址和端口是否正确
3. 检查MQTT用户名和密码是否正确
4. 检查防火墙设置是否允许MQTT流量

#### 9.1.2 Modbus设备数据无法采集
**症状**：网关日志显示"Modbus read failed"
**排查步骤**：
1. 检查Modbus设备电源是否正常
2. 检查Modbus设备地址和波特率是否正确
3. 检查RS485/RS232连接线是否松动
4. 检查Modbus寄存器地址和类型是否正确

#### 9.1.3 数据缓存溢出
**症状**：网关日志显示"Cache overflow"
**排查步骤**：
1. 检查缓存配置是否合理
2. 增加网关存储容量
3. 调整数据采集频率
4. 清理旧的缓存数据

### 9.2 故障恢复

#### 9.2.1 网关重启
```bash
# 软重启
sudo reboot

# 硬重启（电源重启）
# 断开电源，等待30秒后重新连接电源
```

#### 9.2.2 恢复出厂设置
```bash
# 通过命令行恢复出厂设置
sudo gateway reset factory

# 通过Web界面恢复出厂设置
# 进入"系统设置"→"恢复出厂设置"
```

## 10. 附录

### 10.1 配置文件路径
- MQTT配置：/etc/gateway/mqtt.json
- 网络配置：/etc/gateway/network.json
- 协议转换配置：/etc/gateway/protocol.json
- 设备配置：/etc/gateway/devices.json
- 安全配置：/etc/gateway/security.json

### 10.2 常用命令
```bash
# 查看网关状态
gateway status

# 查看MQTT连接状态
gateway mqtt status

# 查看Modbus设备状态
gateway modbus status

# 重启MQTT服务
gateway mqtt restart

# 重启Modbus服务
gateway modbus restart

# 查看日志
gateway log
```
