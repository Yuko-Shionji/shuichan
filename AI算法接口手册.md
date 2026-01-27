# AI算法接口手册

## 1. 概述

AI算法引擎是宁德市水产养殖监测平台的核心组件之一，负责实现违规养殖识别、病害预测等AI功能。本文档详细描述了AI算法引擎的架构设计、算法实现和接口调用规范。

## 2. AI算法引擎架构

### 2.1 架构总览

```mermaid
graph TD
    subgraph "接口层"
        A[FastAPI接口服务] --> B[API请求处理]
        B --> C[参数校验]
        C --> D[算法调用]
        D --> E[结果返回]
    end
    
    subgraph "算法层"
        D --> F[CNN违规识别算法]
        D --> G[LSTM病害预测算法]
        D --> H[其他算法]
        F --> I[模型加载与管理]
        G --> I
        H --> I
    end
    
    subgraph "数据层"
        J[训练数据存储] --> F
        J --> G
        K[模型存储] --> I
        L[算法输出数据] --> F
        L --> G
        M[实时数据] --> F
        M --> G
    end
    
    subgraph "服务层"
        N[服务监控] --> A
        O[日志管理] --> A
        P[安全认证] --> B
    end
```

### 2.2 核心组件

| 组件名称 | 核心功能 | 技术选型 |
|----------|----------|----------|
| 接口服务 | 提供API接口，处理请求和响应 | FastAPI |
| CNN算法 | 违规养殖识别 | TensorFlow/Keras |
| LSTM算法 | 病害预测 | PyTorch |
| 模型管理 | 模型加载、更新和版本控制 | Python |
| 服务监控 | 监控算法服务的运行状态 | Prometheus |
| 日志管理 | 记录算法调用日志 | ELK Stack |

## 3. 算法实现

### 3.1 CNN违规养殖识别算法

#### 3.1.1 算法概述
- **功能**：识别海域内的违规养殖行为
- **输入**：卫星影像URL
- **输出**：违规点位坐标、置信度
- **精度**：95%
- **召回率**：92%

#### 3.1.2 算法架构

```mermaid
graph TD
    A[输入层：256x256x3] --> B[卷积层：32个3x3卷积核]
    B --> C[池化层：2x2最大池化]
    C --> D[卷积层：64个3x3卷积核]
    D --> E[池化层：2x2最大池化]
    E --> F[卷积层：128个3x3卷积核]
    F --> G[池化层：2x2最大池化]
    G --> H[全连接层：1024个神经元]
    H --> I[全连接层：512个神经元]
    I --> J[输出层：违规区域坐标+置信度]
```

#### 3.1.3 算法实现

```python
import tensorflow as tf
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import Conv2D, MaxPooling2D, Flatten, Dense

# 构建CNN模型
def build_cnn_model():
    model = Sequential([
        # 第一层卷积
        Conv2D(32, (3, 3), activation='relu', input_shape=(256, 256, 3)),
        MaxPooling2D((2, 2)),
        
        # 第二层卷积
        Conv2D(64, (3, 3), activation='relu'),
        MaxPooling2D((2, 2)),
        
        # 第三层卷积
        Conv2D(128, (3, 3), activation='relu'),
        MaxPooling2D((2, 2)),
        
        # 全连接层
        Flatten(),
        Dense(1024, activation='relu'),
        Dense(512, activation='relu'),
        
        # 输出层
        Dense(5, activation='sigmoid')  # 4个坐标+1个置信度
    ])
    
    model.compile(optimizer='adam',
                  loss='binary_crossentropy',
                  metrics=['accuracy'])
    
    return model
```

### 3.2 LSTM病害预测算法

#### 3.2.1 算法概述
- **功能**：预测养殖水产品的病害发生概率
- **输入**：历史水质数据、养殖参数
- **输出**：病害发生概率、风险级别
- **精度**：88%
- **召回率**：85%

#### 3.2.2 算法架构

```mermaid
graph TD
    A[输入层：时间序列数据] --> B[LSTM层：64个神经元]
    B --> C[LSTM层：32个神经元]
    C --> D[Dropout层：0.2]
    D --> E[全连接层：32个神经元]
    E --> F[输出层：病害概率+风险级别]
```

#### 3.2.3 算法实现

```python
import torch
import torch.nn as nn

# 构建LSTM模型
class LSTMDiseasePredictor(nn.Module):
    def __init__(self, input_size, hidden_size, num_layers, output_size):
        super(LSTMDiseasePredictor, self).__init__()
        self.hidden_size = hidden_size
        self.num_layers = num_layers
        self.lstm = nn.LSTM(input_size, hidden_size, num_layers, batch_first=True)
        self.dropout = nn.Dropout(0.2)
        self.fc = nn.Linear(hidden_size, output_size)
        self.softmax = nn.Softmax(dim=1)
    
    def forward(self, x):
        # 初始化隐藏状态和细胞状态
        h0 = torch.zeros(self.num_layers, x.size(0), self.hidden_size).to(x.device)
        c0 = torch.zeros(self.num_layers, x.size(0), self.hidden_size).to(x.device)
        
        # LSTM前向传播
        out, _ = self.lstm(x, (h0, c0))
        
        # 取最后一个时间步的输出
        out = out[:, -1, :]
        
        # Dropout层
        out = self.dropout(out)
        
        # 全连接层
        out = self.fc(out)
        
        # 输出层
        out = self.softmax(out)
        
        return out

# 模型实例化
input_size = 5  # 输入特征数：水温、溶解氧、pH、氨氮、盐度
hidden_size = 64
num_layers = 2
output_size = 2  # 输出：病害概率、风险级别

model = LSTMDiseasePredictor(input_size, hidden_size, num_layers, output_size)
```

## 4. API接口规范

### 4.1 通用接口规范

#### 4.1.1 请求格式
```json
{
  "参数1": "值1",
  "参数2": "值2"
}
```

#### 4.1.2 响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "结果1": "值1",
    "结果2": "值2"
  }
}
```

#### 4.1.3 错误格式
```json
{
  "code": 错误码,
  "message": "错误信息",
  "details": "详细错误信息"
}
```

### 4.2 违规养殖识别接口

#### 4.2.1 接口信息
- **URL**: `/api/v1/ai/detect_violation`
- **方法**: `POST`
- **功能**: 识别海域内的违规养殖行为
- **认证**: 需要JWT Token

#### 4.2.2 请求参数

```json
{
  "image_url": "http://example.com/satellite_image.jpg",
  "area_id": "area_001",
  "confidence_threshold": 0.8
}
```

| 参数名称 | 类型 | 是否必填 | 描述 | 示例值 |
|----------|------|----------|------|--------|
| image_url | string | 是 | 卫星影像URL | http://example.com/satellite_image.jpg |
| area_id | string | 否 | 区域ID | area_001 |
| confidence_threshold | float | 否 | 置信度阈值 | 0.8 |

#### 4.2.3 响应参数

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "violations": [
      {
        "id": "violation_001",
        "longitude": 120.123456,
        "latitude": 26.123456,
        "confidence": 0.95,
        "type": "illegal_breeding",
        "area": 100.5
      }
    ],
    "total_count": 1,
    "processing_time": 2.34
  }
}
```

| 参数名称 | 类型 | 描述 | 示例值 |
|----------|------|------|--------|
| violations | array | 违规养殖识别结果列表 | - |
| id | string | 违规ID | violation_001 |
| longitude | float | 违规点位经度 | 120.123456 |
| latitude | float | 违规点位纬度 | 26.123456 |
| confidence | float | 置信度 | 0.95 |
| type | string | 违规类型 | illegal_breeding |
| area | float | 违规面积 | 100.5 |
| total_count | integer | 违规点位总数 | 1 |
| processing_time | float | 处理时间（秒） | 2.34 |

#### 4.2.4 错误码

| 错误码 | 错误信息 | 描述 |
|--------|----------|------|
| 4001 | 参数错误 | 请求参数格式错误或缺少必要参数 |
| 4002 | 图像URL无效 | 无法访问图像URL |
| 4003 | 图像格式错误 | 图像格式不支持 |
| 4004 | 图像大小错误 | 图像大小不符合要求 |
| 5001 | 算法执行错误 | 算法执行过程中发生错误 |
| 5002 | 模型加载错误 | 无法加载算法模型 |

### 4.3 病害预测接口

#### 4.3.1 接口信息
- **URL**: `/api/v1/ai/predict_disease`
- **方法**: `POST`
- **功能**: 预测养殖水产品的病害发生概率
- **认证**: 需要JWT Token

#### 4.3.2 请求参数

```json
{
  "area_id": "area_001",
  "breed_type": "fish",
  "history_data": [
    {
      "timestamp": "2024-01-14T10:00:00+08:00",
      "water_temperature": 25.5,
      "dissolved_oxygen": 6.8,
      "ph": 8.2,
      "ammonia_nitrogen": 0.2,
      "salinity": 35.5
    }
  ],
  "predict_days": 7
}
```

| 参数名称 | 类型 | 是否必填 | 描述 | 示例值 |
|----------|------|----------|------|--------|
| area_id | string | 否 | 区域ID | area_001 |
| breed_type | string | 是 | 养殖品种 | fish |
| history_data | array | 是 | 历史水质数据 | - |
| timestamp | string | 是 | 数据时间戳 | 2024-01-14T10:00:00+08:00 |
| water_temperature | float | 是 | 水温 | 25.5 |
| dissolved_oxygen | float | 是 | 溶解氧 | 6.8 |
| ph | float | 是 | pH值 | 8.2 |
| ammonia_nitrogen | float | 是 | 氨氮 | 0.2 |
| salinity | float | 是 | 盐度 | 35.5 |
| predict_days | integer | 否 | 预测天数 | 7 |

#### 4.3.3 响应参数

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "area_id": "area_001",
    "breed_type": "fish",
    "predict_results": [
      {
        "date": "2024-01-15",
        "disease_probability": 0.15,
        "risk_level": "low",
        "suggestion": "当前风险较低，继续保持监测"
      }
    ],
    "current_risk": {
      "probability": 0.12,
      "level": "low",
      "factors": [
        "水温正常",
        "溶解氧充足"
      ]
    },
    "processing_time": 1.87
  }
}
```

| 参数名称 | 类型 | 描述 | 示例值 |
|----------|------|------|--------|
| area_id | string | 区域ID | area_001 |
| breed_type | string | 养殖品种 | fish |
| predict_results | array | 未来几天的预测结果 | - |
| date | string | 预测日期 | 2024-01-15 |
| disease_probability | float | 病害发生概率 | 0.15 |
| risk_level | string | 风险级别 | low |
| suggestion | string | 建议措施 | 当前风险较低，继续保持监测 |
| current_risk | object | 当前风险评估 | - |
| probability | float | 当前病害发生概率 | 0.12 |
| level | string | 当前风险级别 | low |
| factors | array | 影响因素 | - |
| processing_time | float | 处理时间（秒） | 1.87 |

#### 4.3.4 错误码

| 错误码 | 错误信息 | 描述 |
|--------|----------|------|
| 4001 | 参数错误 | 请求参数格式错误或缺少必要参数 |
| 4002 | 历史数据不足 | 历史数据不足，无法进行预测 |
| 4003 | 养殖品种错误 | 不支持的养殖品种 |
| 5001 | 算法执行错误 | 算法执行过程中发生错误 |
| 5002 | 模型加载错误 | 无法加载算法模型 |

### 4.4 模型管理接口

#### 4.4.1 接口信息
- **URL**: `/api/v1/ai/model/list`
- **方法**: `GET`
- **功能**: 获取模型列表
- **认证**: 需要JWT Token，管理员权限

#### 4.4.2 请求参数

| 参数名称 | 类型 | 是否必填 | 描述 | 示例值 |
|----------|------|----------|------|--------|
| algorithm_type | string | 否 | 算法类型 | cnn |
| status | string | 否 | 模型状态 | active |
| page | integer | 否 | 页码 | 1 |
| page_size | integer | 否 | 每页大小 | 10 |

#### 4.4.3 响应参数

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "models": [
      {
        "model_id": "model_001",
        "model_name": "违规识别模型V1.0",
        "algorithm_type": "cnn",
        "version": "1.0",
        "status": "active",
        "accuracy": 0.95,
        "precision": 0.92,
        "recall": 0.89,
        "create_time": "2024-01-01T10:00:00+08:00",
        "update_time": "2024-01-01T10:00:00+08:00"
      }
    ],
    "total_count": 1,
    "page": 1,
    "page_size": 10
  }
}
```

## 5. 调用示例

### 5.1 使用Python调用违规识别接口

```python
import requests
import json

# 接口URL
url = "http://localhost:8000/api/v1/ai/detect_violation"

# 请求头
headers = {
    "Content-Type": "application/json",
    "Authorization": "Bearer your-jwt-token"
}

# 请求参数
payload = {
    "image_url": "http://example.com/satellite_image.jpg",
    "area_id": "area_001",
    "confidence_threshold": 0.8
}

# 发送请求
try:
    response = requests.post(url, headers=headers, data=json.dumps(payload))
    response.raise_for_status()  # 检查响应状态码
    result = response.json()
    print("识别结果:", result["data"])
    
    # 处理识别结果
    for violation in result["data"]["violations"]:
        print(f"违规点位: 经度={violation['longitude']}, 纬度={violation['latitude']}, 置信度={violation['confidence']}")
        
except requests.exceptions.RequestException as e:
    print("请求错误:", e)
except json.JSONDecodeError as e:
    print("响应解析错误:", e)
except KeyError as e:
    print("响应格式错误:", e)
```

### 5.2 使用Java调用病害预测接口

```java
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

public class DiseasePredictClient {
    public static void main(String[] args) {
        try {
            // 接口URL
            URL url = new URL("http://localhost:8000/api/v1/ai/predict_disease");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            
            // 设置请求方法和请求头
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer your-jwt-token");
            conn.setDoOutput(true);
            
            // 构建请求参数
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("area_id", "area_001");
            requestBody.addProperty("breed_type", "fish");
            
            JsonArray historyData = new JsonArray();
            JsonObject dataPoint = new JsonObject();
            dataPoint.addProperty("timestamp", "2024-01-14T10:00:00+08:00");
            dataPoint.addProperty("water_temperature", 25.5);
            dataPoint.addProperty("dissolved_oxygen", 6.8);
            dataPoint.addProperty("ph", 8.2);
            dataPoint.addProperty("ammonia_nitrogen", 0.2);
            dataPoint.addProperty("salinity", 35.5);
            historyData.add(dataPoint);
            
            requestBody.add("history_data", historyData);
            requestBody.addProperty("predict_days", 7);
            
            // 发送请求
            OutputStream os = conn.getOutputStream();
            os.write(requestBody.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            
            // 读取响应
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();
            
            // 解析响应
            JsonObject result = JsonParser.parseString(response.toString()).getAsJsonObject();
            if (result.get("code").getAsInt() == 200) {
                JsonObject data = result.get("data").getAsJsonObject();
                System.out.println("预测结果:");
                System.out.println("当前风险概率: " + data.getAsJsonObject("current_risk").get("probability").getAsDouble());
                System.out.println("当前风险级别: " + data.getAsJsonObject("current_risk").get("level").getAsString());
            } else {
                System.out.println("请求失败: " + result.get("message").getAsString());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

## 6. 安全规范

### 6.1 认证与授权
- 使用JWT Token进行接口认证
- 基于RBAC的权限控制
- 限制API调用频率

### 6.2 数据安全
- 传输加密：使用HTTPS
- 数据脱敏：敏感数据脱敏处理
- 访问控制：基于IP的访问白名单

### 6.3 日志安全
- 记录接口调用日志
- 日志中不包含敏感信息
- 日志定期清理

## 7. 性能要求

| 接口名称 | 响应时间要求 | 并发要求 |
|----------|--------------|----------|
| 违规识别接口 | <3秒 | 100 QPS |
| 病害预测接口 | <2秒 | 200 QPS |
| 模型管理接口 | <1秒 | 50 QPS |

## 8. 部署方案

### 8.1 硬件配置

| 节点类型 | 配置 | 数量 | 用途 |
|----------|------|------|------|
| 算法服务器 | 16核32G，2T SSD | 2 | 部署AI算法引擎 |
| GPU服务器 | 8核16G，1T SSD，1个NVIDIA Tesla V100 | 1 | 模型训练和推理加速 |

### 8.2 软件配置

| 软件名称 | 版本 | 配置文件 | 路径 |
|----------|------|----------|------|
| Python | 3.8+ | - | - |
| FastAPI | 0.78+ | - | - |
| TensorFlow | 2.8+ | - | - |
| PyTorch | 1.12+ | - | - |
| CUDA | 11.6+ | - | - |

### 8.3 容器化部署

```yaml
# Docker Compose配置示例
version: '3'

services:
  ai-algorithm-engine:
    image: fjnd-aquaculture/ai-algorithm-engine:v1.0
    container_name: ai-algorithm-engine
    restart: always
    ports:
      - "8000:8000"
    environment:
      - API_KEY=your-api-key
      - MODEL_PATH=/app/models
      - LOG_LEVEL=INFO
    volumes:
      - ./models:/app/models
      - ./logs:/app/logs
    depends_on:
      - redis
    deploy:
      replicas: 2
      update_config:
        parallelism: 1
        delay: 10s
      restart_policy:
        condition: on-failure

  redis:
    image: redis:7.0
    container_name: ai-algorithm-redis
    restart: always
    ports:
      - "6379:6379"
    volumes:
      - ./redis/data:/data
      - ./redis/conf/redis.conf:/etc/redis/redis.conf
```

## 9. 监控与维护

### 9.1 监控指标

| 指标名称 | 监控方式 | 告警阈值 | 处理方式 |
|----------|----------|----------|----------|
| 响应时间 | 接口响应时间监控 | >5秒 | 发送告警通知 |
| 成功率 | 接口调用成功率监控 | <99% | 发送告警通知 |
| 并发数 | 接口并发数监控 | >100 | 发送告警通知 |
| CPU使用率 | 服务器CPU使用率监控 | >80% | 发送告警通知 |
| 内存使用率 | 服务器内存使用率监控 | >80% | 发送告警通知 |
| 磁盘使用率 | 服务器磁盘使用率监控 | >85% | 发送告警通知 |

### 9.2 维护建议

| 维护项目 | 维护周期 | 维护内容 |
|----------|----------|----------|
| 模型更新 | 每月一次 | 更新模型，提高算法精度 |
| 服务重启 | 每周一次 | 定期重启服务，释放资源 |
| 日志清理 | 每日一次 | 清理过期日志 |
| 数据备份 | 每日一次 | 备份模型和训练数据 |
| 性能调优 | 每月一次 | 优化算法性能 |

## 10. 附录

### 10.1 算法参数说明

| 参数名称 | 类型 | 默认值 | 描述 |
|----------|------|--------|------|
| image_url | string | - | 卫星影像URL |
| area_id | string | - | 区域ID |
| confidence_threshold | float | 0.8 | 置信度阈值 |
| breed_type | string | - | 养殖品种 |
| history_data | array | - | 历史水质数据 |
| predict_days | integer | 7 | 预测天数 |
| algorithm_type | string | - | 算法类型 |
| status | string | - | 模型状态 |
| page | integer | 1 | 页码 |
| page_size | integer | 10 | 每页大小 |

### 10.2 错误码说明

| 错误码 | 错误信息 | 处理建议 |
|--------|----------|----------|
| 4001 | 参数错误 | 检查请求参数格式和内容 |
| 4002 | 图像URL无效 | 确保图像URL可访问 |
| 4003 | 图像格式错误 | 使用支持的图像格式（JPEG、PNG） |
| 4004 | 图像大小错误 | 确保图像大小符合要求 |
| 4005 | 历史数据不足 | 提供足够的历史数据 |
| 5001 | 算法执行错误 | 检查算法输入参数，稍后重试 |
| 5002 | 模型加载错误 | 联系系统管理员 |
| 5003 | 服务器错误 | 联系系统管理员 |
