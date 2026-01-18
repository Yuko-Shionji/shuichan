# 智能水产养殖系统数据备份策略

## 1. 概述

本文档详细描述了智能水产养殖系统的数据备份策略，包括MySQL关系型数据库和InfluxDB时序数据库的备份方案，确保数据安全、可靠，并符合业务需求。

## 2. MySQL数据备份策略

### 2.1 主从复制架构

#### 2.1.1 主服务器配置

**配置文件 (`/etc/my.cnf`)**:

```ini
[mysqld]
# 基本配置
server-id = 1
bind-address = 0.0.0.0

# 二进制日志配置
enforce_gtid_consistency = ON
gtid_mode = ON
log_bin = mysql-bin
binlog_format = row
binlog_expire_logs_seconds = 2592000  # 30天过期

# 中继日志配置
relay_log = mysql-relay-bin
max_binlog_size = 100M

# 复制配置
sync_binlog = 1
innodb_flush_log_at_trx_commit = 1

# 允许复制用户访问
gtid_executed_compression_period = 1000
binlog_row_image = full

# 其他优化配置
innodb_buffer_pool_size = 4G
innodb_log_file_size = 1G
```

#### 2.1.2 从服务器配置

**配置文件 (`/etc/my.cnf`)**:

```ini
[mysqld]
# 基本配置
server-id = 2
bind-address = 0.0.0.0

# 中继日志配置
relay_log = mysql-relay-bin
log_slave_updates = ON
read_only = ON

# GTID复制配置
enforce_gtid_consistency = ON
gtid_mode = ON

# 其他优化配置
innodb_buffer_pool_size = 4G
innodb_log_file_size = 1G
```

#### 2.1.3 复制用户创建

```sql
-- 在主服务器上执行
CREATE USER 'repl'@'%' IDENTIFIED BY 'repl_password';
GRANT REPLICATION SLAVE, REPLICATION CLIENT ON *.* TO 'repl'@'%';
FLUSH PRIVILEGES;
```

#### 2.1.4 启动复制

```sql
-- 在从服务器上执行
CHANGE MASTER TO
    MASTER_HOST = 'master_host_ip',
    MASTER_PORT = 3306,
    MASTER_USER = 'repl',
    MASTER_PASSWORD = 'repl_password',
    MASTER_AUTO_POSITION = 1;

START SLAVE;

-- 检查复制状态
SHOW SLAVE STATUS\G;
```

### 2.2 全量备份策略

#### 2.2.1 备份工具选择
- 使用 `mysqldump` 进行逻辑备份
- 支持压缩备份以节省存储空间

#### 2.2.2 备份时间
- 每日凌晨 2:00 执行全量备份
- 避开业务高峰时段

#### 2.2.3 备份脚本

**`/scripts/mysql_full_backup.sh`**:

```bash
#!/bin/bash

# 配置参数
BACKUP_DIR="/backup/mysql/full"
DATE=$(date +"%Y%m%d_%H%M%S")
DB_USER="backup_user"
DB_PASSWORD="backup_password"
DB_NAME="fjnd_aquaculture_industry"
COMPRESS_LEVEL=6
RETENTION_DAYS=7

# 创建备份目录
mkdir -p ${BACKUP_DIR}

# 执行全量备份
echo "开始全量备份: $(date)"

time mysqldump \
  --user=${DB_USER} \
  --password=${DB_PASSWORD} \
  --single-transaction \
  --routines \
  --triggers \
  --events \
  --hex-blob \
  ${DB_NAME} | gzip -${COMPRESS_LEVEL} > ${BACKUP_DIR}/${DB_NAME}_full_${DATE}.sql.gz

# 检查备份是否成功
if [ $? -eq 0 ]; then
  echo "全量备份成功: ${BACKUP_DIR}/${DB_NAME}_full_${DATE}.sql.gz"
  
  # 清理过期备份
  find ${BACKUP_DIR} -name "${DB_NAME}_full_*.sql.gz" -mtime +${RETENTION_DAYS} -delete
  echo "已清理 ${RETENTION_DAYS} 天前的过期备份"
else
  echo "全量备份失败!"
  exit 1
fi

echo "全量备份完成: $(date)"
```

#### 2.2.4 定时任务配置

**添加到crontab (`crontab -e`)**:

```bash
# 每日凌晨2点执行全量备份
0 2 * * * /scripts/mysql_full_backup.sh >> /var/log/mysql_backup.log 2>&1
```

### 2.3 增量备份策略

#### 2.3.1 备份工具选择
- 使用 MySQL 二进制日志进行增量备份
- 配合 `mysqlbinlog` 工具进行恢复

#### 2.3.2 备份时间
- 每小时执行一次增量备份

#### 2.3.3 备份脚本

**`/scripts/mysql_incremental_backup.sh`**:

```bash
#!/bin/bash

# 配置参数
BACKUP_DIR="/backup/mysql/incremental"
DATE=$(date +"%Y%m%d_%H%M%S")
DB_USER="backup_user"
DB_PASSWORD="backup_password"
DB_NAME="fjnd_aquaculture_industry"
COMPRESS_LEVEL=6
RETENTION_DAYS=30

# 创建备份目录
mkdir -p ${BACKUP_DIR}

# 获取当前二进制日志文件
CURRENT_BINLOG=$(mysql --user=${DB_USER} --password=${DB_PASSWORD} -e "SHOW MASTER STATUS\G" | grep File: | awk '{print $2}')
CURRENT_POSITION=$(mysql --user=${DB_USER} --password=${DB_PASSWORD} -e "SHOW MASTER STATUS\G" | grep Position: | awk '{print $2}')

# 创建二进制日志索引文件
echo "${CURRENT_BINLOG}:${CURRENT_POSITION}" > ${BACKUP_DIR}/current_binlog_position.txt

# 执行增量备份
echo "开始增量备份: $(date)"

time mysqlbinlog \
  --user=${DB_USER} \
  --password=${DB_PASSWORD} \
  --start-position=$(cat ${BACKUP_DIR}/last_binlog_position.txt | cut -d: -f2) \
  $(cat ${BACKUP_DIR}/last_binlog_position.txt | cut -d: -f1) | gzip -${COMPRESS_LEVEL} > ${BACKUP_DIR}/${DB_NAME}_incremental_${DATE}.sql.gz

# 检查备份是否成功
if [ $? -eq 0 ]; then
  echo "增量备份成功: ${BACKUP_DIR}/${DB_NAME}_incremental_${DATE}.sql.gz"
  
  # 更新最后备份的二进制日志位置
  echo "${CURRENT_BINLOG}:${CURRENT_POSITION}" > ${BACKUP_DIR}/last_binlog_position.txt
  
  # 清理过期备份
  find ${BACKUP_DIR} -name "${DB_NAME}_incremental_*.sql.gz" -mtime +${RETENTION_DAYS} -delete
  echo "已清理 ${RETENTION_DAYS} 天前的过期备份"
else
  echo "增量备份失败!"
  exit 1
fi

echo "增量备份完成: $(date)"
```

#### 2.3.4 初始化增量备份

```bash
# 创建初始位置文件
mysql --user=backup_user --password=backup_password -e "SHOW MASTER STATUS\G" | grep -E "File:|Position:" | awk '{print $2}' | paste -s -d: > /backup/mysql/incremental/last_binlog_position.txt
```

#### 2.3.5 定时任务配置

**添加到crontab (`crontab -e`)**:

```bash
# 每小时执行增量备份
0 * * * * /scripts/mysql_incremental_backup.sh >> /var/log/mysql_backup.log 2>&1
```

### 2.4 备份验证与恢复测试

#### 2.4.1 备份验证

**`/scripts/verify_mysql_backup.sh`**:

```bash
#!/bin/bash

# 验证最新的全量备份
LATEST_FULL_BACKUP=$(ls -t /backup/mysql/full/*.sql.gz | head -1)

if [ -n "${LATEST_FULL_BACKUP}" ]; then
  echo "验证备份: ${LATEST_FULL_BACKUP}"
  gunzip -c ${LATEST_FULL_BACKUP} | mysql --user=test_user --password=test_password -e "source /dev/stdin" test_db
  
  if [ $? -eq 0 ]; then
    echo "备份验证成功!"
  else
    echo "备份验证失败!"
    exit 1
  fi
else
  echo "没有找到全量备份文件!"
  exit 1
fi
```

#### 2.4.2 定期恢复测试
- 每月进行一次完整的恢复测试
- 验证备份文件的完整性和可用性
- 记录恢复时间和成功率

## 3. InfluxDB数据备份策略

### 3.1 数据库结构与保留策略

#### 3.1.1 按月份分库
- 每个月创建一个独立的InfluxDB桶（bucket）
- 命名格式：`water_quality_YYYYMM`（如：water_quality_202401）

#### 3.1.2 数据保留策略
- 数据保留时长：1年
- 过期数据自动归档到长期存储
- 归档数据保留时长：3年

### 3.2 数据备份方案

#### 3.2.1 备份工具选择
- 使用InfluxDB官方提供的`influx backup`命令
- 支持完整备份和增量备份

#### 3.2.2 备份时间
- 每日凌晨3:00执行备份
- 避开业务高峰时段

#### 3.2.3 备份脚本

**`/scripts/influxdb_backup.sh`**:

```bash
#!/bin/bash

# 配置参数
INFLUXDB_URL="http://localhost:8086"
INFLUXDB_TOKEN="your_influxdb_token"
INFLUXDB_ORG="aquaculture_org"
BACKUP_DIR="/backup/influxdb"
DATE=$(date +"%Y%m%d_%H%M%S")
RETENTION_DAYS=30

# 创建备份目录
mkdir -p ${BACKUP_DIR}

# 获取当前月份的数据库
echo "获取当前月份..."
CURRENT_YEAR=$(date +"%Y")
CURRENT_MONTH=$(date +"%m")
CURRENT_BUCKET="water_quality_${CURRENT_YEAR}${CURRENT_MONTH}"

# 执行备份
echo "开始备份数据库: ${CURRENT_BUCKET}"
echo "备份时间: $(date)"

time influx backup \
  --url ${INFLUXDB_URL} \
  --token ${INFLUXDB_TOKEN} \
  --org ${INFLUXDB_ORG} \
  --bucket ${CURRENT_BUCKET} \
  ${BACKUP_DIR}/${CURRENT_BUCKET}_${DATE}

# 检查备份是否成功
if [ $? -eq 0 ]; then
  echo "备份成功: ${BACKUP_DIR}/${CURRENT_BUCKET}_${DATE}"
  
  # 压缩备份文件
  echo "压缩备份文件..."
  tar -czf ${BACKUP_DIR}/${CURRENT_BUCKET}_${DATE}.tar.gz -C ${BACKUP_DIR} ${CURRENT_BUCKET}_${DATE}
  rm -rf ${BACKUP_DIR}/${CURRENT_BUCKET}_${DATE}
  
  # 清理过期备份
  echo "清理过期备份..."
  find ${BACKUP_DIR} -name "*.tar.gz" -mtime +${RETENTION_DAYS} -delete
  echo "已清理 ${RETENTION_DAYS} 天前的过期备份"
else
  echo "备份失败!"
  exit 1
fi

echo "备份完成: $(date)"
```

#### 3.2.4 定时任务配置

**添加到crontab (`crontab -e`)**:

```bash
# 每日凌晨3点执行InfluxDB备份
0 3 * * * /scripts/influxdb_backup.sh >> /var/log/influxdb_backup.log 2>&1
```

### 3.3 数据归档策略

#### 3.3.1 归档条件
- 数据超过1年自动归档
- 归档数据存储在独立的桶中

#### 3.3.2 归档脚本

**`/scripts/influxdb_archive.sh`**:

```bash
#!/bin/bash

# 配置参数
INFLUXDB_URL="http://localhost:8086"
INFLUXDB_TOKEN="your_influxdb_token"
INFLUXDB_ORG="aquaculture_org"
ARCHIVE_BUCKET="water_quality_archive"

# 获取需要归档的月份（13个月前）
ARCHIVE_DATE=$(date -d "-13 months" +"%Y%m")
ARCHIVE_BUCKET_NAME="water_quality_${ARCHIVE_DATE}"

# 检查目标桶是否存在
echo "检查归档桶是否存在..."
ARCHIVE_BUCKET_EXISTS=$(influx bucket list --url ${INFLUXDB_URL} --token ${INFLUXDB_TOKEN} --org ${INFLUXDB_ORG} --name ${ARCHIVE_BUCKET} --json | jq -r '.id')

if [ -z "${ARCHIVE_BUCKET_EXISTS}" ]; then
  echo "创建归档桶: ${ARCHIVE_BUCKET}"
  influx bucket create \
    --url ${INFLUXDB_URL} \
    --token ${INFLUXDB_TOKEN} \
    --org ${INFLUXDB_ORG} \
    --name ${ARCHIVE_BUCKET} \
    --retention 1095d  # 3年保留
fi

# 执行归档
echo "归档数据: ${ARCHIVE_BUCKET_NAME} -> ${ARCHIVE_BUCKET}"

# 使用InfluxDB任务执行归档（推荐）
# 或使用influx write与influx query组合执行归档

# 创建归档任务
influx task create \
  --url ${INFLUXDB_URL} \
  --token ${INFLUXDB_TOKEN} \
  --org ${INFLUXDB_ORG} \
  --name "archive_old_data_${ARCHIVE_DATE}" \
  --every 1d \
  --query "SELECT * INTO ${ARCHIVE_BUCKET}.:measurement FROM ${ARCHIVE_BUCKET_NAME}.:measurement WHERE time < now() - 365d GROUP BY *"

echo "归档任务创建完成!"
```

#### 3.3.3 定时归档配置

**添加到crontab (`crontab -e`)**:

```bash
# 每月1日执行数据归档
0 0 1 * * /scripts/influxdb_archive.sh >> /var/log/influxdb_archive.log 2>&1
```

## 4. 备份存储与安全

### 4.1 存储介质
- **本地存储**: 用于短期备份（最近7天）
- **网络存储**: 用于中期备份（最近30天）
- **离线存储**: 用于长期备份（超过30天）

### 4.2 存储容量规划

| 数据类型 | 每日增量 | 保留期 | 总容量需求 |
|---------|---------|-------|-----------|
| MySQL全量备份 | ~5GB | 7天 | ~35GB |
| MySQL增量备份 | ~200MB | 30天 | ~6GB |
| InfluxDB备份 | ~10GB/月 | 12个月 | ~120GB |
| InfluxDB归档 | ~10GB/月 | 36个月 | ~360GB |
| **总计** | | | **~521GB** |

### 4.3 数据加密
- 备份文件使用AES-256加密存储
- 加密密钥定期更换（每季度）
- 密钥存储在安全的密钥管理系统中

### 4.4 访问控制
- 备份服务器仅允许特定IP访问
- 备份文件权限设置为600（仅root可访问）
- 定期审计备份访问日志

## 5. 灾难恢复计划

### 5.1 恢复流程

#### 5.1.1 MySQL恢复流程
1. 停止应用服务
2. 恢复最新的全量备份
3. 应用所有增量备份（按时间顺序）
4. 验证数据完整性
5. 启动应用服务
6. 检查系统功能

#### 5.1.2 InfluxDB恢复流程
1. 停止数据写入服务
2. 恢复最新的备份到新桶
3. 验证数据完整性
4. 重新配置数据写入
5. 启动数据写入服务

### 5.2 恢复时间目标 (RTO)

| 数据类型 | RTO |
|---------|-----|
| MySQL核心业务数据 | < 4小时 |
| InfluxDB时序数据 | < 8小时 |

### 5.3 恢复点目标 (RPO)

| 数据类型 | RPO |
|---------|-----|
| MySQL核心业务数据 | < 1小时 |
| InfluxDB时序数据 | < 1天 |

## 6. 监控与告警

### 6.1 备份监控
- 监控备份任务的执行状态
- 检查备份文件的大小和完整性
- 监控备份存储的可用空间

### 6.2 告警设置
- 备份失败时发送邮件和短信告警
- 备份存储使用率超过80%时告警
- 复制延迟超过30秒时告警

### 6.3 监控脚本

**`/scripts/monitor_backups.sh`**:

```bash
#!/bin/bash

# 检查MySQL备份
MYSQL_LATEST_FULL=$(ls -t /backup/mysql/full/*.sql.gz 2>/dev/null | head -1)
MYSQL_LATEST_INC=$(ls -t /backup/mysql/incremental/*.sql.gz 2>/dev/null | head -1)

if [ -z "${MYSQL_LATEST_FULL}" ]; then
  echo "警告: 没有找到MySQL全量备份文件!"
  # 发送告警
fi

if [ -z "${MYSQL_LATEST_INC}" ]; then
  echo "警告: 没有找到MySQL增量备份文件!"
  # 发送告警
fi

# 检查InfluxDB备份
INFLUXDB_LATEST=$(ls -t /backup/influxdb/*.tar.gz 2>/dev/null | head -1)

if [ -z "${INFLUXDB_LATEST}" ]; then
  echo "警告: 没有找到InfluxDB备份文件!"
  # 发送告警
fi

# 检查存储使用率
MYSQL_BACKUP_USAGE=$(df -h /backup | grep /dev/ | awk '{print $5}' | sed 's/%//')
INFLUXDB_BACKUP_USAGE=$(df -h /backup | grep /dev/ | awk '{print $5}' | sed 's/%//')

if [ ${MYSQL_BACKUP_USAGE} -gt 80 ]; then
  echo "警告: MySQL备份存储使用率超过80%!"
  # 发送告警
fi

if [ ${INFLUXDB_BACKUP_USAGE} -gt 80 ]; then
  echo "警告: InfluxDB备份存储使用率超过80%!"
  # 发送告警
fi

echo "备份监控完成: $(date)"
```

#### 6.3.1 定时监控

**添加到crontab (`crontab -e`)**:

```bash
# 每小时执行备份监控
0 * * * * /scripts/monitor_backups.sh >> /var/log/backup_monitor.log 2>&1
```

## 7. 维护与优化

### 7.1 定期维护任务
- 每周检查备份文件完整性
- 每月进行一次完整的恢复测试
- 每季度清理过期备份文件
- 每半年审查备份策略，根据业务需求调整

### 7.2 优化建议
- 根据数据增长趋势，定期调整备份存储容量
- 考虑使用云存储作为备份的异地存储
- 评估并优化备份压缩算法和参数
- 定期更新备份工具和脚本

## 8. 文档更新与版本控制

| 版本 | 更新日期 | 更新内容 | 更新人 |
|------|---------|---------|--------|
| 1.0 | 2026-01-15 | 初始版本 | AI算法服务团队 |
| | | | |

---

**批准人**: _____________________
**批准日期**: _____________________
