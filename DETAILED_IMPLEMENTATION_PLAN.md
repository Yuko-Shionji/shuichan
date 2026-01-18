# 海洋养殖综合管理系统详细实现计划

## 一、海域监管功能模块实现计划

### 1.1 违规养殖识别子模块

**目标**：实现AI识别规则规范和预警推送规则

**实现内容**：

1. **AI识别规则实现**：
   - 修改`IllegalBreedingServiceImpl.java`中的`recognizeBySatelliteImage`方法
   - 添加置信度阈值检查（≥92%触发告警）
   - 集成PostGIS进行空间叠加分析
   - 实现代码：
     ```java
     // 添加置信度检查
     double confidence = aiAlgorithmService.analyzeSatelliteImage(imageUrl);
     if (confidence < 0.92) {
         return false;
     }
     
     // 空间叠加分析
     List<ProhibitedArea> prohibitedAreas = prohibitedAreaService.findProhibitedAreasByGeometry(geometry);
     if (CollectionUtils.isEmpty(prohibitedAreas)) {
         return false; // 不在禁养区
     }
     ```

2. **预警推送规则实现**：
   - 修改`AlarmServiceImpl.java`添加差异化推送逻辑
   - 市级监管员：10分钟内短信+APP推送
   - 乡镇监管员：5分钟内APP推送带详细信息

**修改文件**：
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/service/impl/IllegalBreedingServiceImpl.java`
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/service/AlarmService.java`
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/service/impl/AlarmServiceImpl.java`

### 1.2 养殖密度管控子模块

**目标**：实现宁德地区品种密度阈值标准和密度超限响应机制

**实现内容**：

1. **密度阈值标准实现**：
   - 在`BreedDensityStandard`表中添加宁德地区标准：
     - 大黄鱼深水网箱：≤20尾/立方米
     - 海参养殖区域：≤15头/平方米
   - 修改`BreedDensityStandardServiceImpl.java`加载标准

2. **密度超限响应机制实现**：
   - 修改`BreedingDensityServiceImpl.java`添加自动控制逻辑
   - 超过阈值时向投喂设备发送暂停指令
   - 实现养殖户APP推送预警

**修改文件**：
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/service/impl/BreedingDensityServiceImpl.java`
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/mapper/BreedDensityStandardMapper.java`

### 1.3 尾水排放监测子模块

**目标**：实现排放标准对接和超标处理机制

**实现内容**：

1. **排放标准对接**：
   - 在`TailWaterMonitor`类中添加氨氮阈值≤0.2mg/L
   - 修改`TailWaterMonitorServiceImpl.java`实现标准检查

2. **超标处理机制实现**：
   - 添加自动关闭排放阀门功能
   - 实现超标事件记录到监管台账

**修改文件**：
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/service/impl/TailWaterMonitorServiceImpl.java`
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/entity/TailWaterMonitor.java`

## 二、精准养殖功能模块实现计划

### 2.1 环境监测子模块

**目标**：实现宁德海域环境预警阈值设定和海上弱网环境适配

**实现内容**：

1. **环境预警阈值设定**：
   - 在`WaterQualityData`类中添加大黄鱼养殖阈值：
     - 水温：18-28℃
     - 溶解氧：≥5mg/L
   - 修改`EnvironmentMonitoringServiceImpl.java`实现自动增氧机控制

2. **海上弱网环境适配**：
   - 修改前端APP添加7天数据缓存功能
   - 实现网络恢复后自动同步机制

**修改文件**：
- `precision-breeding-service/src/main/java/com/fjnd/aquaculture/precision/breeding/service/impl/EnvironmentMonitoringServiceImpl.java`
- `precision-breeding-service/src/main/java/com/fjnd/aquaculture/precision/breeding/entity/WaterQualityData.java`
- `admin-web/src/views/precision-breeding/EnvironmentMonitor.vue`

### 2.2 病害预警子模块

**目标**：实现病害预测系统和智能处方生成

**实现内容**：

1. **病害预测系统**：
   - 集成宁德地区大黄鱼/海参常见病害库
   - 实现LSTM深度学习算法进行病害预测
   - 修改`DiseaseWarningServiceImpl.java`添加7天预测功能

2. **智能处方生成**：
   - 添加常见病害治疗方案库
   - 实现违禁渔药过滤机制
   - 修改`DiseaseWarningServiceImpl.java`添加处方生成功能

**修改文件**：
- `precision-breeding-service/src/main/java/com/fjnd/aquaculture/precision/breeding/service/impl/DiseaseWarningServiceImpl.java`
- `precision-breeding-service/src/main/java/com/fjnd/aquaculture/precision/breeding/entity/DiseaseWarning.java`

### 2.3 智能投喂子模块

**目标**：实现投喂策略制定

**实现内容**：

1. **差异化投喂策略**：
   - 鱼苗期：每日投喂4次
   - 成鱼期：每日投喂2次

2. **投喂量计算**：
   - 实现公式：投喂量=鱼体总重×3%
   - 根据定期更新的鱼体重量数据自动调整

**修改文件**：
- `precision-breeding-service/src/main/java/com/fjnd/aquaculture/precision/breeding/service/impl/SmartFeedingServiceImpl.java`
- `precision-breeding-service/src/main/java/com/fjnd/aquaculture/precision/breeding/entity/SmartFeeding.java`

## 三、全链条延伸功能模块实现计划

### 3.1 冷链物流追踪子模块

**目标**：实现冷链监测系统和追溯码管理

**实现内容**：

1. **冷链监测系统**：
   - 安装温湿度传感器（0-4℃）和GPS定位
   - 实现数据上传至InfluxDB
   - 添加温度＞4℃告警机制

2. **追溯码管理**：
   - 生成唯一冷链追溯码
   - 关联养殖和运输记录

**修改文件**：
- `traceability-service/src/main/java/com/fjnd/aquaculture/traceability/service/ColdChainService.java`
- `traceability-service/src/main/java/com/fjnd/aquaculture/traceability/entity/ColdChainRecord.java`

### 3.2 产销需求预测子模块

**目标**：实现数据整合和预测模型应用

**实现内容**：

1. **数据整合**：
   - 整合宁德地区近3年大黄鱼销售数据
   - 建立基础预测数据库

2. **预测模型**：
   - 采用时间序列分析模型
   - 实现1-3个月市场需求量预测
   - 定向推送至养殖户及加工企业

**修改文件**：
- `industry-service/src/main/java/com/fjnd/aquaculture/industry/service/DemandForecastService.java`

### 3.3 政策对接子模块

**目标**：实现政务数据对接和精准推送机制

**实现内容**：

1. **政务数据对接**：
   - 与宁德政务数据平台建立接口
   - 自动拉取最新养殖补贴政策

2. **精准推送机制**：
   - 对符合条件的养殖户自动推送
   - 实现申报材料校验功能

**修改文件**：
- `industry-service/src/main/java/com/fjnd/aquaculture/industry/service/PolicyDockingService.java`

## 四、多角色功能适配模块实现计划

### 4.1 政府监管端功能

**目标**：实现全域态势大屏和执法记录模块

**实现内容**：

1. **全域态势大屏**：
   - 展示违规养殖趋势图、病害发生率等指标
   - 采用地理信息地图与图表结合

2. **执法记录模块**：
   - 集成北斗定位系统实现打卡
   - 支持现场照片上传与记录关联

**修改文件**：
- `admin-web/src/views/dashboard/AdminDashboard.vue`
- `emergency-management-service/src/main/java/com/fjnd/aquaculture/emergency/management/service/LawEnforcementService.java`

### 4.2 养殖户端功能

**目标**：实现操作简化优化和设备远程控制

**实现内容**：

1. **操作简化优化**：
   - 添加语音录入功能
   - 实现扫码绑定设备
   - 提供一键服务入口

2. **设备远程控制**：
   - 新增远程控制模块
   - 支持手机端控制增氧机等设备

**修改文件**：
- `admin-web/src/views/precision-breeding/SmartFeeding.vue`
- `marine-supervision-service/src/main/java/com/fjnd/aquaculture/marine/supervision/service/DeviceControlService.java`

### 4.3 公众端功能

**目标**：实现溯源查询接口和养殖全程展示

**实现内容**：

1. **溯源查询接口**：
   - 开放产品溯源查询接口
   - 支持微信小程序扫码查询

2. **养殖全程展示**：
   - 展示养殖全过程信息
   - 提升产品信任度

**修改文件**：
- `traceability-service/src/main/java/com/fjnd/aquaculture/traceability/controller/TraceabilityController.java`

## 五、实现顺序和时间安排

| 模块 | 功能点 | 预计完成时间 |
|------|--------|--------------|
| 海域监管模块 | 违规养殖识别 | 3天 |
| 海域监管模块 | 养殖密度管控 | 2天 |
| 海域监管模块 | 尾水排放监测 | 2天 |
| 精准养殖模块 | 环境监测 | 3天 |
| 精准养殖模块 | 病害预警 | 5天 |
| 精准养殖模块 | 智能投喂 | 2天 |
| 全链条延伸模块 | 冷链物流追踪 | 3天 |
| 全链条延伸模块 | 产销需求预测 | 3天 |
| 全链条延伸模块 | 政策对接 | 2天 |
| 多角色功能模块 | 政府监管端 | 4天 |
| 多角色功能模块 | 养殖户端 | 3天 |
| 多角色功能模块 | 公众端 | 2天 |
| 测试与调试 | 功能测试 | 5天 |
| 测试与调试 | 性能测试 | 2天 |
| 测试与调试 | 安全测试 | 2天 |

## 六、技术要点

1. **AI算法集成**：
   - TensorFlow/Keras实现CNN违规识别
   - PyTorch实现LSTM病害预测

2. **空间数据处理**：
   - PostGIS实现空间叠加分析
   - 矢量图层管理禁养区边界

3. **实时通信**：
   - WebSocket实现实时数据推送
   - MQTT实现设备控制指令传输

4. **数据存储**：
   - InfluxDB存储时序监测数据
   - MySQL存储业务数据
   - Redis缓存高频访问数据

## 七、测试标准

1. **功能测试**：
   - AI识别置信度≥92%时触发告警
   - 密度超过阈值时自动暂停投喂
   - 氨氮超标时自动关闭排放阀门
   - 水温异常时自动开启增氧机

2. **性能测试**：
   - API响应时间≤500ms
   - 数据更新频率≤5秒
   - 支持1000并发用户

3. **安全测试**：
   - 数据传输加密
   - 权限控制有效
   - 操作日志完整

## 八、风险评估

1. **技术风险**：
   - 风险：AI算法精度不达标
   - 应对：优化模型训练，增加样本数据

2. **数据风险**：
   - 风险：海上网络不稳定导致数据丢失
   - 应对：加强本地缓存，实现断点续传

3. **进度风险**：
   - 风险：第三方接口对接延误
   - 应对：提前规划，预留对接时间

## 九、交付物

1. **代码交付物**：
   - 完整实现的后端代码
   - 优化的前端代码
   - 数据库脚本

2. **文档交付物**：
   - 实现详细说明文档
   - API接口文档
   - 用户操作手册

3. **演示交付物**：
   - 功能演示视频
   - 系统上线演示

---

本计划将严格按照功能规范实现，确保系统满足宁德市水产养殖监测平台的需求。