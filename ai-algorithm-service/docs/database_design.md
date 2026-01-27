# 智能水产养殖系统数据库设计

## 1. 数据库系统架构

### 1.1 系统架构图

```
┌─────────────────────────────────────────────────────────────────────────┐
│                            应用层                                      │
│  ┌───────────────────┐ ┌───────────────────┐ ┌───────────────────┐    │
│  │    养殖管理系统   │ │    监测预警系统   │ │    数据分析系统   │    │
│  └───────────────────┘ └───────────────────┘ └───────────────────┘    │
└───────────────────────┬─────────────────────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────────────────────┐
│                            数据访问层                                  │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │                        ORM/数据访问层                            │  │
│  └───────────────────────────────────────────────────────────────────┘  │
└───────────────────────┬─────────────────────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────────────────────┐
│                            数据库层                                    │
│  ┌─────────────────────────┐ ┌─────────────────────────┐              │
│  │                         │ │                         │              │
│  │     PostgreSQL +        │ │       InfluxDB          │              │
│  │       PostGIS           │ │    (时序数据库)         │              │
│  │     (关系型数据库)       │ │                         │              │
│  └─────────────────────────┘ └─────────────────────────┘              │
└───────────────────────┬─────────────────────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────────────────────┐
│                            存储层                                      │
│  ┌─────────────────────────┐ ┌─────────────────────────┐              │
│  │      数据备份系统       │ │      归档存储系统       │              │
│  └─────────────────────────┘ └─────────────────────────┘              │
└─────────────────────────────────────────────────────────────────────────┘
```

### 1.2 数据库选择

| 数据库类型 | 数据库系统 | 用途 | 版本 |
|---------|---------|------|------|
| 关系型数据库 | PostgreSQL | 存储核心业务数据、空间数据 | 14.0+ |
| 空间数据库扩展 | PostGIS | 存储和查询地理空间数据 | 3.2+ |
| 时序数据库 | InfluxDB | 存储时序数据（水质监测、环境数据） | 2.5+ |

## 2. PostgreSQL + PostGIS 空间数据表设计

### 2.1 空间参考系统
- **坐标系**: WGS84 (EPSG:4326)
- **单位**: 度 (°)

### 2.2 核心表结构

#### 2.2.1 用户与权限表

**`users` 用户表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `user_id` | `SERIAL` | `PRIMARY KEY` | 用户ID |
| `username` | `VARCHAR(50)` | `UNIQUE NOT NULL` | 用户名 |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | 密码哈希 |
| `user_type` | `VARCHAR(20)` | `NOT NULL` | 用户类型（admin/farmer/monitor） |
| `email` | `VARCHAR(100)` | `UNIQUE` | 邮箱 |
| `phone` | `VARCHAR(20)` | `UNIQUE` | 手机号 |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 更新时间 |

**`roles` 角色表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `role_id` | `SERIAL` | `PRIMARY KEY` | 角色ID |
| `role_name` | `VARCHAR(50)` | `UNIQUE NOT NULL` | 角色名称 |
| `description` | `TEXT` | | 角色描述 |

**`user_roles` 用户角色关联表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `user_id` | `INTEGER` | `REFERENCES users(user_id) ON DELETE CASCADE` | 用户ID |
| `role_id` | `INTEGER` | `REFERENCES roles(role_id) ON DELETE CASCADE` | 角色ID |
| `PRIMARY KEY` | | `(user_id, role_id)` | 联合主键 |

#### 2.2.2 养殖户信息表

**`farmers` 养殖户信息表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `farmer_id` | `SERIAL` | `PRIMARY KEY` | 养殖户ID |
| `user_id` | `INTEGER` | `REFERENCES users(user_id) ON DELETE SET NULL` | 关联用户ID |
| `farm_name` | `VARCHAR(100)` | `NOT NULL` | 养殖场名称 |
| `contact_person` | `VARCHAR(50)` | `NOT NULL` | 联系人 |
| `contact_phone` | `VARCHAR(20)` | `NOT NULL` | 联系电话 |
| `address` | `VARCHAR(200)` | `NOT NULL` | 养殖场地址 |
| `register_date` | `DATE` | `DEFAULT CURRENT_DATE` | 注册日期 |
| `status` | `VARCHAR(20)` | `DEFAULT 'active'` | 状态（active/inactive） |

#### 2.2.3 空间数据表（PostGIS）

**`aquaculture_areas` 养殖区域表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `area_id` | `SERIAL` | `PRIMARY KEY` | 养殖区ID |
| `area_name` | `VARCHAR(100)` | `NOT NULL` | 养殖区名称 |
| `farmer_id` | `INTEGER` | `REFERENCES farmers(farmer_id) ON DELETE CASCADE` | 所属养殖户ID |
| `area_type` | `VARCHAR(50)` | `NOT NULL` | 养殖区类型（sea/pond/cage） |
| `area_geometry` | `GEOMETRY(MultiPolygon, 4326)` | `NOT NULL` | 养殖区边界（WGS84坐标） |
| `area_area` | `DOUBLE PRECISION` | | 养殖区面积（平方米） |
| `max_cage_count` | `INTEGER` | | 最大网箱数量 |
| `create_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 更新时间 |

**`cages` 网箱信息表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `cage_id` | `VARCHAR(50)` | `PRIMARY KEY` | 网箱ID（唯一标识） |
| `area_id` | `INTEGER` | `REFERENCES aquaculture_areas(area_id) ON DELETE CASCADE` | 所属养殖区ID |
| `cage_name` | `VARCHAR(100)` | `NOT NULL` | 网箱名称 |
| `cage_position` | `GEOMETRY(Point, 4326)` | `NOT NULL` | 网箱中心坐标（WGS84坐标） |
| `cage_radius` | `DOUBLE PRECISION` | `NOT NULL` | 网箱半径（米） |
| `cage_depth` | `DOUBLE PRECISION` | `NOT NULL` | 网箱深度（米） |
| `max_stock_capacity` | `INTEGER` | `NOT NULL` | 最大养殖容量（尾） |
| `current_stock_count` | `INTEGER` | `DEFAULT 0` | 当前养殖数量（尾） |
| `fish_species` | `VARCHAR(50)` | `NOT NULL` | 养殖品种 |
| `create_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 更新时间 |

**`prohibited_areas` 禁养区表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `prohibited_id` | `SERIAL` | `PRIMARY KEY` | 禁养区ID |
| `prohibited_name` | `VARCHAR(100)` | `NOT NULL` | 禁养区名称 |
| `prohibited_type` | `VARCHAR(50)` | `NOT NULL` | 禁养区类型（protected/navigation/environmental） |
| `prohibited_geometry` | `GEOMETRY(MultiPolygon, 4326)` | `NOT NULL` | 禁养区边界（WGS84坐标） |
| `prohibited_area` | `DOUBLE PRECISION` | | 禁养区面积（平方米） |
| `effective_date` | `DATE` | `NOT NULL` | 生效日期 |
| `expire_date` | `DATE` | | 失效日期（NULL表示永久有效） |
| `description` | `TEXT` | | 禁养区描述 |

#### 2.2.4 设备与传感器表

**`devices` 设备表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `device_id` | `VARCHAR(50)` | `PRIMARY KEY` | 设备ID |
| `device_name` | `VARCHAR(100)` | `NOT NULL` | 设备名称 |
| `device_type` | `VARCHAR(50)` | `NOT NULL` | 设备类型（sensor/gateway/camera） |
| `manufacturer` | `VARCHAR(50)` | | 制造商 |
| `model` | `VARCHAR(50)` | | 型号 |
| `install_time` | `TIMESTAMP` | | 安装时间 |
| `status` | `VARCHAR(20)` | `DEFAULT 'active'` | 状态（active/inactive/maintenance） |

**`sensors` 传感器表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `sensor_id` | `VARCHAR(50)` | `PRIMARY KEY` | 传感器ID |
| `device_id` | `VARCHAR(50)` | `REFERENCES devices(device_id) ON DELETE CASCADE` | 关联设备ID |
| `sensor_type` | `VARCHAR(50)` | `NOT NULL` | 传感器类型（temperature/dissolved_oxygen/ph/salinity） |
| `cage_id` | `VARCHAR(50)` | `REFERENCES cages(cage_id) ON DELETE SET NULL` | 安装网箱ID |
| `unit` | `VARCHAR(20)` | `NOT NULL` | 测量单位 |
| `min_value` | `DOUBLE PRECISION` | | 最小测量值 |
| `max_value` | `DOUBLE PRECISION` | | 最大测量值 |
| `calibration_date` | `DATE` | | 校准日期 |
| `next_calibration_date` | `DATE` | | 下次校准日期 |

#### 2.2.5 其他业务表

**`fish_stocks` 鱼类存量表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `stock_id` | `SERIAL` | `PRIMARY KEY` | 存量记录ID |
| `cage_id` | `VARCHAR(50)` | `REFERENCES cages(cage_id) ON DELETE CASCADE` | 网箱ID |
| `fish_species` | `VARCHAR(50)` | `NOT NULL` | 鱼类品种 |
| `stock_date` | `DATE` | `DEFAULT CURRENT_DATE` | 投放日期 |
| `stock_count` | `INTEGER` | `NOT NULL` | 投放数量（尾） |
| `average_weight` | `DOUBLE PRECISION` | `NOT NULL` | 平均体重（克） |
| `expected_harvest_date` | `DATE` | | 预计收获日期 |
| `notes` | `TEXT` | | 备注 |

**`feeding_records` 投喂记录表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `record_id` | `SERIAL` | `PRIMARY KEY` | 记录ID |
| `cage_id` | `VARCHAR(50)` | `REFERENCES cages(cage_id) ON DELETE CASCADE` | 网箱ID |
| `feeding_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 投喂时间 |
| `feed_amount` | `DOUBLE PRECISION` | `NOT NULL` | 投喂量（kg） |
| `feed_type` | `VARCHAR(50)` | | 饲料类型 |
| `feeding_method` | `VARCHAR(50)` | | 投喂方式（manual/automatic） |
| `operator` | `VARCHAR(50)` | | 操作员 |
| `notes` | `TEXT` | | 备注 |

**`disease_records` 病害记录表**
| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| `record_id` | `SERIAL` | `PRIMARY KEY` | 记录ID |
| `cage_id` | `VARCHAR(50)` | `REFERENCES cages(cage_id) ON DELETE CASCADE` | 网箱ID |
| `disease_name` | `VARCHAR(100)` | `NOT NULL` | 病害名称 |
| `onset_date` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 发病日期 |
| `symptoms` | `TEXT` | | 症状描述 |
| `affected_count` | `INTEGER` | | 发病数量（尾） |
| `death_count` | `INTEGER` | | 死亡数量（尾） |
| `treatment` | `TEXT` | | 治疗措施 |
| `recovery_date` | `TIMESTAMP` | | 康复日期 |
| `notes` | `TEXT` | | 备注 |

## 3. InfluxDB 时序数据表设计

### 3.1 数据库结构

#### 3.1.1 数据库命名规则
```
water_quality_YYYYMM
```
- 按月份创建数据库
- 例如：water_quality_202401 表示2024年1月的水质数据

#### 3.1.2 保留策略
| 保留策略名称 | 数据保留时长 | 副本数 | 默认 |
|------------|------------|-------|------|
| 1y_default | 365d | 1 | 是 |

#### 3.1.3 连续查询
```sql
-- 创建连续查询，将数据按小时聚合
CREATE CONTINUOUS QUERY "cq_hourly" ON "water_quality_202401" 
RESAMPLE EVERY 1h FOR 2h 
BEGIN
  SELECT mean("temperature") AS "temperature_mean",
         max("temperature") AS "temperature_max",
         min("temperature") AS "temperature_min",
         mean("dissolved_oxygen") AS "dissolved_oxygen_mean",
         max("dissolved_oxygen") AS "dissolved_oxygen_max",
         min("dissolved_oxygen") AS "dissolved_oxygen_min",
         mean("ph") AS "ph_mean",
         mean("salinity") AS "salinity_mean"
  INTO "water_quality_202401"."1y_default"."hourly_measurements"
  FROM "water_quality_202401"."1y_default"."raw_measurements"
  GROUP BY time(1h), "cage_id", "device_id"
END;
```

### 3.2 时序数据表设计

#### 3.2.1 标签（Tags）
| 标签名称 | 数据类型 | 描述 |
|---------|---------|------|
| `cage_id` | `string` | 网箱ID |
| `device_id` | `string` | 设备ID |
| `sensor_id` | `string` | 传感器ID |
| `sensor_type` | `string` | 传感器类型 |
| `area_id` | `string` | 养殖区ID |
| `farmer_id` | `string` | 养殖户ID |

#### 3.2.2 字段（Fields）
| 字段名称 | 数据类型 | 描述 | 单位 |
|---------|---------|------|------|
| `temperature` | `float` | 水温 | °C |
| `dissolved_oxygen` | `float` | 溶解氧 | mg/L |
| `ph` | `float` | pH值 | - |
| `salinity` | `float` | 盐度 | ‰ |
| `turbidity` | `float` | 浊度 | NTU |
| `ammonia_nitrogen` | `float` | 氨氮 | mg/L |
| `nitrite` | `float` | 亚硝酸盐 | mg/L |
| `nitrate` | `float` | 硝酸盐 | mg/L |
| `phosphate` | `float` | 磷酸盐 | mg/L |
| `chlorophyll_a` | `float` | 叶绿素a | μg/L |
| `voltage` | `float` | 设备电压 | V |
| `battery_level` | `float` | 电池电量 | % |

#### 3.2.3 示例数据
```
raw_measurements,cage_id=CAGE001,device_id=DEV001,sensor_id=SENSOR001,sensor_type=temperature temperature=23.5,voltage=12.5,battery_level=85 1640995200000000000
raw_measurements,cage_id=CAGE001,device_id=DEV001,sensor_id=SENSOR002,sensor_type=dissolved_oxygen dissolved_oxygen=7.2,voltage=12.4,battery_level=84 1640995200000000000
raw_measurements,cage_id=CAGE001,device_id=DEV001,sensor_id=SENSOR003,sensor_type=ph ph=8.2,voltage=12.3,battery_level=83 1640995200000000000
```

## 4. 数据备份策略

### 4.1 MySQL/PostgreSQL 备份策略

#### 4.1.1 主从复制配置
- **主服务器配置**：
  ```ini
  # postgresql.conf
  listen_addresses = '*'
  wal_level = replica
  max_wal_senders = 10
  wal_keep_size = 1GB
  ```

- **从服务器配置**：
  ```ini
  # recovery.conf
  standby_mode = 'on'
  primary_conninfo = 'host=primary_ip port=5432 user=replication password=password'
  trigger_file = '/tmp/postgresql.trigger.5432'
  ```

#### 4.1.2 全量备份
- **备份工具**：`pg_dump`
- **备份时间**：每日凌晨2:00
- **备份命令**：
  ```bash
  pg_dump -h localhost -U postgres -d aquaculture_db -F c -b -v -f /backup/aquaculture_db_$(date +%Y%m%d).bak
  ```
- **备份保留**：保留最近7天的全量备份

#### 4.1.3 增量备份
- **备份工具**：`pg_waldump` + WAL归档
- **备份时间**：每小时执行一次
- **配置**：
  ```ini
  # postgresql.conf
  archive_mode = on
  archive_command = 'cp %p /backup/wal_archive/%f'
  ```
- **备份保留**：保留最近30天的增量备份

#### 4.1.4 备份验证
- 每日验证备份文件的完整性
- 每周进行一次备份恢复测试

### 4.2 InfluxDB 备份策略

#### 4.2.1 按月份分库
- 每月1日自动创建新的数据库（如：water_quality_202401）
- 使用InfluxDB的连续查询将数据写入对应月份的数据库

#### 4.2.2 数据保留策略
- 数据保留时长：1年
- 自动归档：过期数据自动归档到冷存储
- 归档策略：
  ```sql
  -- 创建归档保留策略
  CREATE RETENTION POLICY "archived" ON "water_quality_202301" DURATION INF REPLICATION 1
  
  -- 创建连续查询将过期数据归档
  CREATE CONTINUOUS QUERY "cq_archive" ON "water_quality_202301" 
  BEGIN
    SELECT * INTO "water_quality_202301"."archived"."archived_measurements"
    FROM "water_quality_202301"."1y_default"."raw_measurements"
    WHERE time < now() - 365d
  END;
  ```

#### 4.2.3 备份命令
- **全量备份**：
  ```bash
  influxd backup -database water_quality_202401 /backup/influxdb/water_quality_202401
  ```
- **增量备份**：
  ```bash
  influxd backup -database water_quality_202401 -since 2024-01-01T00:00:00Z /backup/influxdb/water_quality_202401_incremental
  ```

## 5. 数据安全与访问控制

### 5.1 数据库用户与权限

#### 5.1.1 PostgreSQL 用户角色
| 角色名称 | 权限 | 用途 |
|---------|------|------|
| `admin` | 所有权限 | 系统管理员 |
| `farmer` | 仅访问自己的数据 | 养殖户 |
| `monitor` | 只读访问监测数据 | 监测人员 |
| `api_user` | 应用程序访问 | API服务 |

#### 5.1.2 InfluxDB 用户角色
| 角色名称 | 权限 | 用途 |
|---------|------|------|
| `admin` | 所有权限 | 系统管理员 |
| `writer` | 写入权限 | 数据采集服务 |
| `reader` | 只读权限 | API服务和分析系统 |

### 5.2 数据加密
- **传输加密**：启用SSL/TLS加密数据库连接
- **存储加密**：对敏感数据（如用户密码）进行加密存储
- **备份加密**：对备份文件进行加密存储

### 5.3 数据访问审计
- 开启数据库访问日志
- 记录所有数据修改操作
- 定期审计数据访问记录

## 6. 数据库优化建议

### 6.1 PostgreSQL 优化
- 合理创建索引（空间索引、时间索引、外键索引）
- 使用分区表管理历史数据
- 优化PostGIS查询，使用空间索引
- 配置合适的内存参数

### 6.2 InfluxDB 优化
- 合理设计标签和字段（标签用于过滤，字段用于聚合）
- 使用连续查询预聚合数据
- 优化数据保留策略
- 配置合适的缓存参数

## 7. 数据库迁移策略

### 7.1 架构迁移
- 使用数据库迁移工具（如Flyway、Liquibase）管理数据库架构变更
- 每次变更创建对应的迁移脚本
- 记录迁移历史，支持回滚

### 7.2 数据迁移
- 编写数据迁移脚本，确保数据一致性
- 迁移过程中进行数据验证
- 制定回滚计划

## 8. 监控与维护

### 8.1 数据库监控
- **PostgreSQL**：使用pgAdmin、Prometheus+Grafana监控
- **InfluxDB**：使用InfluxDB Dashboard、Prometheus+Grafana监控
- **监控指标**：
  - 数据库连接数
  - 查询响应时间
  - 磁盘使用率
  - 内存使用率
  - CPU使用率
  - 备份状态

### 8.2 定期维护
- 定期更新数据库统计信息
- 定期重建索引
- 清理过期数据
- 检查数据库健康状态

---

**设计日期**：2026-01-15
**设计版本**：V1.0
**设计人**：AI算法服务团队