# 行业服务系统拓展功能实施计划

## 一、项目概述

基于对现有行业服务系统代码的分析，本计划旨在实施系统拓展功能，提升系统价值和用户体验。

## 二、技术基础分析

### 2.1 现有技术栈
- 后端框架：Spring Boot 2.7.x
- ORM框架：MyBatis-Plus
- 缓存：Redis
- 数据库：MySQL
- 前端框架：Vue.js（admin-web模块）
- 微服务架构：基于Nacos的服务注册与发现（目前已禁用）

### 2.2 现有系统架构
```
industry-service
├── config/          # 配置类
├── controller/      # 控制器层
├── entity/          # 实体类
├── mapper/          # 数据访问层
├── service/         # 业务逻辑层
│   └── impl/        # 业务逻辑实现
└── IndustryApplication.java  # 应用入口
```

## 三、实施计划

### 3.1 优先级划分

| 优先级 | 功能模块 | 具体功能 | 预期价值 |
|--------|----------|----------|----------|
| 高 | 金融保险 | 贷款计算器 | 提升用户体验，帮助用户快速估算成本 |
| 高 | 政策对接 | 政策订阅 | 增强用户粘性，及时获取政策信息 |
| 高 | 技术培训 | 在线学习 | 提升服务质量，提供完整学习体验 |
| 中 | 用户体验 | 个性化首页 | 提升用户体验，提供个性化服务 |
| 中 | 用户体验 | 搜索优化 | 提升用户体验，提高信息获取效率 |
| 中 | 性能优化 | 缓存策略优化 | 提升系统性能，减少响应时间 |
| 中 | 系统稳定 | 稳定性增强 | 提升系统可靠性，减少故障发生 |
| 低 | 业务扩展 | 市场信息服务 | 扩展业务范围，提供更多价值 |
| 低 | 系统集成 | 内部系统集成 | 提升系统协同性，优化业务流程 |

### 3.2 详细实施步骤

#### 3.2.1 高优先级功能

##### 3.2.1.1 金融保险模块 - 贷款计算器

**实现步骤：**
1. **添加计算服务**：
   - 创建 `FinancialCalculatorService.java` 接口
   - 实现 `FinancialCalculatorServiceImpl.java` 类，包含贷款计算逻辑

2. **添加控制器接口**：
   - 在 `FinancialInsuranceController.java` 中添加 `/calculate` 接口

3. **前端页面开发**：
   - 在 `admin-web/src/views/industry-service/FinancialInsurance.vue` 中添加计算器组件

**关键代码：**
```java
// FinancialCalculatorService.java
public interface FinancialCalculatorService {
    Map<String, Object> calculateLoan(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit);
    Map<String, Object> calculateInsurance(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit);
}

// FinancialCalculatorServiceImpl.java
@Service
public class FinancialCalculatorServiceImpl implements FinancialCalculatorService {
    @Override
    public Map<String, Object> calculateLoan(BigDecimal amount, BigDecimal rate, Integer period, String periodUnit) {
        // 贷款计算逻辑
        // ...
    }
}
```

**资源分配：**
- 后端开发：1人，0.5周
- 前端开发：1人，0.5周
- 测试：1人，0.2周

**时间节点：**
- 开始日期：2026-01-15
- 完成日期：2026-01-19

##### 3.2.1.2 政策对接模块 - 政策订阅

**实现步骤：**
1. **数据库设计**：
   - 创建 `t_policy_subscription` 表，存储用户订阅信息

2. **添加实体类**：
   - 创建 `PolicySubscription.java` 实体类

3. **添加Mapper**：
   - 创建 `PolicySubscriptionMapper.java` 接口和对应的XML文件

4. **添加服务**：
   - 创建 `PolicySubscriptionService.java` 接口和实现类

5. **添加控制器接口**：
   - 在 `PolicyDockingController.java` 中添加订阅相关接口

6. **前端页面开发**：
   - 在 `admin-web/src/views/industry-service/PolicyDocking.vue` 中添加订阅功能

**关键代码：**
```java
// PolicySubscription.java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_policy_subscription")
public class PolicySubscription extends BaseEntity {
    private Long policyId;
    private String userId;
    private String policyType;
    private String keywords;
}
```

**资源分配：**
- 后端开发：1人，1周
- 前端开发：1人，0.5周
- 测试：1人，0.3周

**时间节点：**
- 开始日期：2026-01-22
- 完成日期：2026-01-30

##### 3.2.1.3 技术培训模块 - 在线学习

**实现步骤：**
1. **数据库设计**：
   - 创建 `t_training_progress` 表，存储用户学习进度
   - 创建 `t_training_video` 表，存储视频信息

2. **添加实体类**：
   - 创建 `TrainingProgress.java` 和 `TrainingVideo.java` 实体类

3. **添加Mapper**：
   - 创建对应的Mapper接口和XML文件

4. **添加服务**：
   - 创建 `TrainingProgressService.java` 和 `TrainingVideoService.java` 接口和实现类

5. **添加控制器接口**：
   - 在 `TechnicalTrainingController.java` 中添加在线学习相关接口

6. **前端页面开发**：
   - 在 `admin-web/src/views/industry-service/TechnicalTraining.vue` 中添加在线学习功能

**关键代码：**
```java
// TrainingProgress.java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_training_progress")
public class TrainingProgress extends BaseEntity {
    private Long trainingId;
    private String userId;
    private Long videoId;
    private Integer watchedSeconds;
    private Boolean completed;
}
```

**资源分配：**
- 后端开发：1人，1.5周
- 前端开发：1人，1周
- 测试：1人，0.5周

**时间节点：**
- 开始日期：2026-02-02
- 完成日期：2026-02-13

#### 3.2.2 中优先级功能

##### 3.2.2.1 用户体验 - 个性化首页

**实现步骤：**
1. **数据库设计**：
   - 创建 `t_user_preference` 表，存储用户偏好设置

2. **添加实体类和服务**：
   - 创建 `UserPreference.java` 实体类
   - 创建 `UserPreferenceService.java` 接口和实现类

3. **添加控制器接口**：
   - 创建 `UserPreferenceController.java` 控制器

4. **前端页面开发**：
   - 在 `admin-web/src/views/dashboard/Index.vue` 中实现个性化首页

**资源分配：**
- 后端开发：1人，1周
- 前端开发：1人，1周
- 测试：1人，0.3周

**时间节点：**
- 开始日期：2026-02-16
- 完成日期：2026-02-27

##### 3.2.2.2 用户体验 - 搜索优化

**实现步骤：**
1. **优化搜索服务**：
   - 在各模块Service中添加高级搜索功能
   - 支持多条件组合搜索
   - 实现搜索结果排序

2. **添加全文搜索支持**：
   - 集成Elasticsearch（可选）

3. **前端页面开发**：
   - 在各页面中优化搜索界面

**关键代码：**
```java
// PolicyDockingService.java
type List<PolicyDocking> searchPolicies(PolicySearchRequest request);

// PolicySearchRequest.java
@Data
public class PolicySearchRequest {
    private String keyword;
    private String policyType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String sortBy;
    private String sortOrder;
}
```

**资源分配：**
- 后端开发：1人，1.5周
- 前端开发：1人，0.5周
- 测试：1人，0.3周

**时间节点：**
- 开始日期：2026-03-02
- 完成日期：2026-03-13

##### 3.2.2.3 性能优化 - 缓存策略优化

**实现步骤：**
1. **缓存策略分析**：
   - 分析现有缓存使用情况
   - 识别热点数据

2. **缓存策略优化**：
   - 实现分布式缓存（Redis集群）
   - 优化缓存过期时间
   - 实现缓存预热
   - 实现缓存更新机制

**关键代码：**
```java
// RedisConfig.java
@Bean
public RedisCacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
    // 实现更精细的缓存配置
    // ...
}
```

**资源分配：**
- 后端开发：1人，1周
- 测试：1人，0.5周

**时间节点：**
- 开始日期：2026-03-16
- 完成日期：2026-03-23

##### 3.2.2.4 系统稳定 - 稳定性增强

**实现步骤：**
1. **实现服务熔断和降级**：
   - 集成Sentinel
   - 配置熔断规则

2. **实现接口限流**：
   - 使用Redis实现分布式限流

3. **实现负载均衡**：
   - 配置Nginx负载均衡

**资源分配：**
- 后端开发：1人，2周
- 测试：1人，0.5周

**时间节点：**
- 开始日期：2026-03-26
- 完成日期：2026-04-06

#### 3.2.3 低优先级功能

##### 3.2.3.1 业务扩展 - 市场信息服务

**实现步骤：**
1. **数据库设计**：
   - 创建 `t_market_info` 表，存储市场信息
   - 创建 `t_price_trend` 表，存储价格趋势

2. **添加实体类、Mapper和Service**：
   - 创建对应的实体类、Mapper和Service

3. **添加控制器接口**：
   - 创建 `MarketInfoController.java` 控制器

4. **前端页面开发**：
   - 在 `admin-web/src/views/industry-service/` 中添加市场信息页面

**资源分配：**
- 后端开发：1人，2周
- 前端开发：1人，1周
- 测试：1人，0.5周

**时间节点：**
- 开始日期：2026-04-09
- 完成日期：2026-04-20

##### 3.2.3.2 系统集成 - 内部系统集成

**实现步骤：**
1. **用户系统集成**：
   - 实现统一的用户认证和授权

2. **支付系统集成**：
   - 集成第三方支付接口

3. **消息系统集成**：
   - 集成站内信、短信、邮件等通知方式

**资源分配：**
- 后端开发：1人，3周
- 测试：1人，1周

**时间节点：**
- 开始日期：2026-04-23
- 完成日期：2026-05-14

## 四、资源分配

### 4.1 人员分配
- 后端开发：1人
- 前端开发：1人
- 测试人员：1人
- 项目经理：1人（兼职）

### 4.2 环境需求
- 开发环境：JDK 11+、Maven 3.6+、IDE（IntelliJ IDEA）
- 测试环境：测试服务器、数据库服务器、Redis服务器
- 生产环境：应用服务器、数据库服务器、Redis服务器、Nginx服务器

## 五、进度跟踪与质量控制

### 5.1 进度跟踪
- 每周进行一次进度会议，汇报工作进展
- 使用项目管理工具（如Jira）跟踪任务进度
- 定期更新项目计划文档

### 5.2 质量控制
- 代码审查：所有代码提交前必须经过代码审查
- 单元测试：核心功能必须编写单元测试，覆盖率不低于80%
- 集成测试：模块间接口必须进行集成测试
- 系统测试：功能实现后必须进行系统测试
- 用户验收测试：系统上线前必须进行用户验收测试

## 六、风险评估与应对策略

| 风险 | 可能性 | 影响 | 应对策略 |
|------|--------|------|----------|
| 技术复杂度超出预期 | 中 | 项目延期 | 提前进行技术调研，准备技术方案 |
| 资源不足 | 低 | 项目延期 | 合理安排资源，必要时增加人员 |
| 需求变更 | 中 | 项目范围扩大 | 严格控制需求变更，遵循变更管理流程 |
| 系统稳定性问题 | 中 | 用户体验下降 | 加强测试，确保系统稳定性 |

## 七、预期效果

1. **功能完善**：系统功能更加丰富，满足用户多样化需求
2. **用户体验提升**：个性化首页、搜索优化等功能提升用户体验
3. **系统性能优化**：缓存策略优化提高系统响应速度
4. **系统稳定性增强**：熔断、降级、限流等机制提高系统稳定性
5. **业务价值提升**：扩展业务功能提高系统价值

## 八、结论

本实施计划基于对现有系统的分析，详细规划了系统拓展功能的实施步骤、资源分配和时间节点。通过本计划的实施，将显著提升行业服务系统的价值和用户体验。

---

**制定日期**：2026-01-13
**制定人**：Trae AI
**审核人**：[待审核]
