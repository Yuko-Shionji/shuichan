<template>
  <div class="device-management">
    <!-- 页面头部 -->
    <div class="page-header glass-card">
      <div class="header-stats">
        <div class="stat-item clickable" @click="drillDownStat('total')">
          <span class="stat-value">{{ deviceStats.total }}</span>
          <span class="stat-label">设备总数</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-item online clickable" @click="drillDownStat('online')">
          <span class="stat-value">{{ deviceStats.online }}</span>
          <span class="stat-label">在线设备</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-item warning clickable" @click="drillDownStat('offline')">
          <span class="stat-value">{{ deviceStats.offline }}</span>
          <span class="stat-label">离线设备</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-item danger clickable" @click="drillDownStat('fault')">
          <span class="stat-value">{{ deviceStats.fault }}</span>
          <span class="stat-label">故障设备</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
      </div>
      <div class="header-actions">
        <el-button :icon="Download" @click="exportData">批量导出</el-button>
        <el-button type="primary" :icon="Plus" @click="addDevice">添加设备</el-button>
        <el-button :icon="Refresh" @click="refreshDevices">刷新状态</el-button>
      </div>
    </div>
    
    <div class="device-body">
      <!-- 左侧面板 -->
      <div class="left-panel">
        <!-- 设备GIS分布图 -->
        <div class="panel-card glass-card map-panel">
          <div class="card-header">
            <span class="title">
              <el-icon><MapLocation /></el-icon>
              设备GIS分布图
            </span>
            <div class="layer-controls">
              <el-checkbox v-model="showAirLayer" @change="toggleLayer('air')">
                <span class="layer-tag air">空域</span>
              </el-checkbox>
              <el-checkbox v-model="showWaterLayer" @change="toggleLayer('water')">
                <span class="layer-tag water">水域</span>
              </el-checkbox>
              <el-checkbox v-model="showShoreLayer" @change="toggleLayer('shore')">
                <span class="layer-tag shore">岸线</span>
              </el-checkbox>
            </div>
          </div>
          <div class="card-body">
            <div ref="mapRef" class="map-container">
              <div id="device-tianditu-map" class="tianditu-map"></div>
            </div>
            <div class="map-legend">
              <div class="legend-item">
                <span class="legend-marker online"></span>
                <span class="legend-label">在线</span>
              </div>
              <div class="legend-item">
                <span class="legend-marker offline"></span>
                <span class="legend-label">离线</span>
              </div>
              <div class="legend-item">
                <span class="legend-marker fault"></span>
                <span class="legend-label">故障</span>
              </div>
            </div>
            <div class="base-selector">
              <span class="selector-label">快速定位：</span>
              <el-tag 
                v-for="base in baseList" 
                :key="base.name"
                :type="selectedBase === base.name ? 'primary' : 'info'"
                class="base-tag"
                @click="selectBase(base)"
              >
                {{ base.name }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <!-- 设备类型占比环形图 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">
              <el-icon><PieChart /></el-icon>
              设备类型占比
            </span>
            <div class="chart-filters">
              <el-select v-model="pieBaseFilter" size="small" style="width: 100px" @change="updatePieChart">
                <el-option label="全部基地" value="all" />
                <el-option v-for="base in baseList" :key="base.name" :label="base.name" :value="base.name" />
              </el-select>
              <el-select v-model="pieDimensionFilter" size="small" style="width: 90px" @change="updatePieChart">
                <el-option label="全部维度" value="all" />
                <el-option label="空域" value="air" />
                <el-option label="水域" value="water" />
                <el-option label="岸线" value="shore" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="pieChartRef" class="pie-chart"></div>
            <div class="pie-stats">
              <div class="pie-stat-item" v-for="stat in pieStats" :key="stat.type">
                <span class="stat-dot" :style="{ background: stat.color }"></span>
                <span class="stat-name">{{ stat.type }}</span>
                <span class="stat-value">{{ stat.count }}台</span>
                <span class="stat-percent">{{ stat.percent }}%</span>
                <span class="stat-rate" :class="stat.onlineRate >= 90 ? 'good' : stat.onlineRate >= 70 ? 'warning' : 'danger'">
                  在线率 {{ stat.onlineRate }}%
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 中间面板 - 设备列表 -->
      <div class="center-panel">
        <div class="panel-card glass-card full-height">
          <div class="card-header">
            <span class="title">
              <el-icon><List /></el-icon>
              设备列表
            </span>
            <div class="header-controls">
              <el-select v-model="baseFilter" size="small" placeholder="选择基地" style="width: 110px; margin-right: 6px" @change="handleBaseFilterChange">
                <el-option label="全部基地" value="all" />
                <el-option v-for="base in baseList" :key="base.name" :label="base.name" :value="base.name" />
              </el-select>
              <el-select v-model="typeFilter" size="small" placeholder="设备类型" style="width: 90px; margin-right: 6px" @change="handleTypeChange">
                <el-option label="全部类型" value="all" />
                <el-option label="无人机" value="无人机" />
                <el-option label="无人船" value="无人船" />
                <el-option label="摄像头" value="摄像头" />
                <el-option label="传感器" value="传感器" />
              </el-select>
              <el-select v-model="dimensionFilter" size="small" placeholder="协同层级" style="width: 90px; margin-right: 6px" @change="handleDimensionChange">
                <el-option label="全部维度" value="all" />
                <el-option label="空域" value="air" />
                <el-option label="水域" value="water" />
                <el-option label="岸线" value="shore" />
              </el-select>
              <el-select v-model="statusFilter" size="small" placeholder="状态筛选" style="width: 90px; margin-right: 6px" @change="handleStatusChange">
                <el-option label="全部状态" value="all" />
                <el-option label="在线" value="online" />
                <el-option label="离线" value="offline" />
                <el-option label="故障" value="fault" />
              </el-select>
              <el-input v-model="searchKeyword" placeholder="搜索设备" style="width: 140px" size="small" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </div>
          </div>
          
          <!-- 快速筛选预设 -->
          <div class="quick-filters">
            <span class="quick-filter-label">快速筛选：</span>
            <el-tag 
              v-for="filter in quickFilters" 
              :key="filter.key"
              :type="currentQuickFilter === filter.key ? 'primary' : 'info'"
              class="quick-filter-tag"
              @click="applyQuickFilter(filter)"
            >
              {{ filter.label }}
            </el-tag>
          </div>
          
          <div class="card-body">
            <!-- 批量操作栏 -->
            <div class="batch-actions-bar" v-if="selectedDevices.length > 0">
              <div class="batch-info">
                <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
                <span class="selected-count">已选择 <strong>{{ selectedDevices.length }}</strong> 台设备</span>
              </div>
              <div class="batch-buttons">
                <el-button type="primary" size="small" :icon="Position" @click="batchDispatch">批量派单</el-button>
                <el-button type="warning" size="small" :icon="Tools" @click="batchMaintain">批量维护</el-button>
                <el-button type="success" size="small" :icon="Download" @click="batchExport">批量导出</el-button>
                <el-button type="danger" size="small" :icon="Delete" @click="batchRemove">批量移除</el-button>
              </div>
            </div>
            
            <div class="table-container">
              <table class="device-table">
                <thead>
                  <tr>
                    <th class="checkbox-col">
                      <el-checkbox v-model="selectAll" @change="handleSelectAll" />
                    </th>
                    <th class="device-id-col">设备编号</th>
                    <th class="device-name-col">设备名称</th>
                    <th class="device-type-col">设备类型</th>
                    <th class="dimension-col">协同层级</th>
                    <th class="location-col">安装位置</th>
                    <th class="status-col">状态</th>
                    <th class="update-col">最后更新</th>
                    <th class="action-col">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr 
                    v-for="(device, index) in filteredDevices" 
                    :key="device.id"
                    :class="{ 
                      'even-row': index % 2 === 0, 
                      'odd-row': index % 2 === 1,
                      'selected-row': selectedDevices.includes(device.id),
                      'hover-row': hoveredDevice?.id === device.id
                    }"
                    @click="handleRowClick(device)"
                    @mouseenter="handleRowHover(device)"
                    @mouseleave="handleRowLeave"
                  >
                    <td class="checkbox-col">
                      <el-checkbox 
                        v-model="device.selected" 
                        @change="handleDeviceSelect(device)"
                        @click.stop
                      />
                    </td>
                    <td class="device-id-col">
                      <span class="device-id-text">{{ device.id }}</span>
                    </td>
                    <td class="device-name-col">
                      <div class="device-name-wrapper" @mouseenter="showDeviceCard(device, $event)" @mouseleave="hideDeviceCard">
                        <el-icon class="device-icon" :class="device.dimension">
                          <component :is="getDeviceIcon(device.type)" />
                        </el-icon>
                        <span class="device-name-text">{{ device.name }}</span>
                      </div>
                    </td>
                    <td class="device-type-col">
                      <span class="device-type-tag" :class="device.type">{{ device.type }}</span>
                    </td>
                    <td class="dimension-col">
                      <div class="dimension-wrapper">
                        <el-icon :class="device.dimension">
                          <component :is="getDimensionIcon(device.dimension)" />
                        </el-icon>
                        <span>{{ getDimensionText(device.dimension) }}</span>
                      </div>
                    </td>
                    <td class="location-col">
                      <span class="location-text">{{ device.location }}</span>
                    </td>
                    <td class="status-col">
                      <span class="status-tag" :class="device.status">{{ device.statusText }}</span>
                    </td>
                    <td class="update-col">
                      <span class="update-text">{{ device.lastUpdate }}</span>
                    </td>
                    <td class="action-col">
                      <div class="action-dropdown" @mouseenter="showActionMenu(device)" @mouseleave="hideActionMenu">
                        <el-button 
                          type="primary" 
                          size="small" 
                          class="detail-btn"
                          @click.stop="viewDevice(device)"
                        >
                          详情
                        </el-button>
                        <div class="action-menu" v-show="activeActionDevice?.id === device.id">
                          <el-button type="warning" size="small" @click.stop="dispatchOrder(device)">派单</el-button>
                          <el-button type="success" size="small" @click.stop="maintainDevice(device)">维护</el-button>
                          <el-button type="danger" size="small" @click.stop="removeDevice(device)">移除</el-button>
                        </div>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧面板 -->
      <div class="right-panel">
        <!-- 状态趋势图 -->
        <div class="panel-card glass-card trend-panel">
          <div class="card-header">
            <span class="title">
              <el-icon><TrendCharts /></el-icon>
              状态趋势分析
            </span>
            <div class="trend-filters">
              <el-select v-model="trendBaseFilter" size="small" style="width: 90px" @change="updateTrendChart">
                <el-option label="全部基地" value="all" />
                <el-option v-for="base in baseList" :key="base.name" :label="base.name" :value="base.name" />
              </el-select>
              <el-select v-model="trendTypeFilter" size="small" style="width: 90px" @change="updateTrendChart">
                <el-option label="全部类型" value="all" />
                <el-option label="无人机" value="无人机" />
                <el-option label="无人船" value="无人船" />
                <el-option label="摄像头" value="摄像头" />
                <el-option label="传感器" value="传感器" />
              </el-select>
              <el-select v-model="trendPeriod" size="small" style="width: 80px" @change="updateTrendChart">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
            <div class="trend-stats">
              <div class="trend-stat">
                <span class="stat-label">平均在线率</span>
                <span class="stat-value good">{{ trendStats.avgOnlineRate }}%</span>
              </div>
              <div class="trend-stat">
                <span class="stat-label">异常事件</span>
                <span class="stat-value warning">{{ trendStats.anomalyCount }}次</span>
              </div>
              <div class="trend-stat">
                <span class="stat-label">故障率</span>
                <span class="stat-value" :class="trendStats.faultRate < 5 ? 'good' : 'danger'">{{ trendStats.faultRate }}%</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 实时预警 -->
        <div class="panel-card glass-card alert-panel">
          <div class="card-header">
            <span class="title">
              <el-icon><Bell /></el-icon>
              实时预警
              <el-badge :value="alertCount" type="danger" class="alert-badge" />
            </span>
            <div class="alert-actions">
              <el-checkbox v-model="showOnlyUrgent" size="small">仅紧急</el-checkbox>
              <el-button type="primary" size="small" :icon="Check" @click="batchProcessAlerts">批量处理</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div 
                class="alert-item glass-alert" 
                v-for="alert in filteredAlerts" 
                :key="alert.id" 
                :class="[alert.level, { 'selected': selectedAlerts.includes(alert.id) }]"
              >
                <el-checkbox v-model="alert.selected" @change="handleAlertSelect(alert)" class="alert-checkbox" />
                <div class="alert-icon-wrapper" :class="alert.level">
                  <el-icon v-if="alert.level === 'danger'"><WarningFilled /></el-icon>
                  <el-icon v-else-if="alert.level === 'warning'"><Warning /></el-icon>
                  <el-icon v-else><InfoFilled /></el-icon>
                </div>
                <div class="alert-content">
                  <div class="alert-header">
                    <span class="alert-title">{{ alert.title }}</span>
                    <el-tag size="small" :type="getAlertStatusType(alert.status)" class="alert-status">
                      {{ alert.statusText }}
                    </el-tag>
                  </div>
                  <div class="alert-desc">{{ alert.description }}</div>
                  <div class="alert-impact" v-if="alert.impact">
                    <el-icon><Warning /></el-icon>
                    <span>{{ alert.impact }}</span>
                  </div>
                  <div class="alert-progress-section">
                    <div class="progress-steps">
                      <div class="step" :class="{ active: alert.progress >= 0, completed: alert.progress >= 25 }">
                        <span class="step-dot"></span>
                        <span class="step-label">预警</span>
                      </div>
                      <div class="step-line" :class="{ completed: alert.progress >= 25 }"></div>
                      <div class="step" :class="{ active: alert.progress >= 25, completed: alert.progress >= 50 }">
                        <span class="step-dot"></span>
                        <span class="step-label">派单</span>
                      </div>
                      <div class="step-line" :class="{ completed: alert.progress >= 50 }"></div>
                      <div class="step" :class="{ active: alert.progress >= 50, completed: alert.progress >= 75 }">
                        <span class="step-dot"></span>
                        <span class="step-label">处理</span>
                      </div>
                      <div class="step-line" :class="{ completed: alert.progress >= 75 }"></div>
                      <div class="step" :class="{ active: alert.progress >= 75, completed: alert.progress >= 100 }">
                        <span class="step-dot"></span>
                        <span class="step-label">完成</span>
                      </div>
                    </div>
                  </div>
                  <div class="alert-footer">
                    <span class="alert-time">
                      <el-icon><Clock /></el-icon>
                      {{ alert.time }}
                    </span>
                    <span class="alert-device" @click="locateDevice(alert.deviceId)">
                      <el-icon><Location /></el-icon>
                      {{ alert.deviceName }}
                    </span>
                  </div>
                </div>
                <div class="alert-actions-menu">
                  <el-button 
                    v-if="alert.status === 'pending'" 
                    type="primary" 
                    size="small" 
                    @click="handleAlert(alert)"
                  >
                    派单
                  </el-button>
                  <el-button 
                    v-else-if="alert.status === 'dispatched'" 
                    type="warning" 
                    size="small" 
                    @click="handleAlert(alert)"
                  >
                    跟进
                  </el-button>
                  <el-button 
                    v-else 
                    type="success" 
                    size="small" 
                    disabled
                  >
                    完成
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 设备详情对话框 -->
    <el-dialog 
      v-model="detailDialogVisible" 
      :title="currentDevice?.name + ' - 设备详情'" 
      width="900px"
      class="detail-dialog"
    >
      <div class="device-detail" v-if="currentDevice">
        <div class="detail-header-info">
          <div class="header-row">
            <span class="label">设备编号:</span>
            <span class="value">{{ currentDevice.id }}</span>
            <span class="label">设备名称:</span>
            <span class="value">{{ currentDevice.name }}</span>
          </div>
          <div class="header-row time-info">
            <span class="label">最后更新:</span>
            <span class="value highlight">{{ currentDevice.lastUpdate }}</span>
            <span class="label">查看时间:</span>
            <span class="value highlight">{{ currentDevice.viewTime }}</span>
          </div>
        </div>
        <div class="detail-tabs">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="basic">
              <div class="tab-content">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="设备编号">{{ currentDevice.id }}</el-descriptions-item>
                  <el-descriptions-item label="设备名称">{{ currentDevice.name }}</el-descriptions-item>
                  <el-descriptions-item label="设备类型">{{ currentDevice.type }}</el-descriptions-item>
                  <el-descriptions-item label="协同层级">{{ getDimensionText(currentDevice.dimension) }}</el-descriptions-item>
                  <el-descriptions-item label="安装位置">{{ currentDevice.location }}</el-descriptions-item>
                  <el-descriptions-item label="当前状态">
                    <el-tag :type="getStatusType(currentDevice.status)">{{ currentDevice.statusText }}</el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="最后更新">{{ currentDevice.lastUpdate }}</el-descriptions-item>
                  <el-descriptions-item label="安装时间">{{ currentDevice.installTime }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-tab-pane>
            <el-tab-pane label="全生命周期" name="lifecycle">
              <div class="tab-content">
                <div class="lifecycle-timeline">
                  <el-timeline>
                    <el-timeline-item 
                      v-for="(record, index) in lifecycleRecords" 
                      :key="index"
                      :timestamp="record.time"
                      :type="record.type"
                    >
                      <div class="lifecycle-item">
                        <div class="lifecycle-title">{{ record.title }}</div>
                        <div class="lifecycle-desc">{{ record.description }}</div>
                        <div class="lifecycle-operator">操作人：{{ record.operator }}</div>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </div>
                <div class="lifecycle-actions">
                  <el-button type="primary" @click="exportLifecycle">导出设备履历</el-button>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="维护记录" name="maintenance">
              <div class="tab-content">
                <el-timeline>
                  <el-timeline-item 
                    v-for="(record, index) in maintenanceRecords" 
                    :key="index"
                    :timestamp="record.time"
                    :type="record.type"
                  >
                    <div class="maintenance-item">
                      <div class="maintenance-title">{{ record.title }}</div>
                      <div class="maintenance-desc">{{ record.description }}</div>
                      <div class="maintenance-operator">操作人：{{ record.operator }}</div>
                    </div>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </el-tab-pane>
            <el-tab-pane label="故障历史" name="fault">
              <div class="tab-content">
                <el-table :data="faultHistory" style="width: 100%">
                  <el-table-column prop="time" label="故障时间" width="160" />
                  <el-table-column prop="type" label="故障类型" width="120" />
                  <el-table-column prop="description" label="故障描述" />
                  <el-table-column prop="duration" label="持续时间" width="100" />
                  <el-table-column prop="status" label="处理状态" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.status === 'resolved' ? 'success' : 'warning'" size="small">
                        {{ row.status === 'resolved' ? '已解决' : '处理中' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>
            <el-tab-pane label="关联养殖数据" name="farming">
              <div class="tab-content">
                <div class="farming-data">
                  <h4>水质趋势（近7天）</h4>
                  <div ref="waterQualityChartRef" class="water-quality-chart"></div>
                  <div class="farming-stats">
                    <div class="stat-item">
                      <span class="stat-label">当前pH值</span>
                      <span class="stat-value">7.2</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">溶解氧</span>
                      <span class="stat-value">6.8 mg/L</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">水温</span>
                      <span class="stat-value">28.5℃</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="状态趋势" name="trend">
              <div class="tab-content">
                <div ref="deviceTrendChartRef" class="device-trend-chart"></div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="createMaintenanceOrder">创建维护工单</el-button>
      </template>
    </el-dialog>

    <!-- 智能派单对话框 -->
    <el-dialog 
      v-model="dispatchDialogVisible" 
      title="智能派单" 
      width="600px"
      class="dispatch-dialog"
    >
      <div class="dispatch-form">
        <el-alert
          v-if="dispatchForm.recommendedPerson"
          :title="`系统推荐: ${getRecommendedPersonName(dispatchForm.recommendedPerson)}`"
          type="success"
          :closable="false"
          class="recommend-alert"
        >
          <template #default>
            <div class="recommend-info">
              <span>专长: {{ getRecommendedPersonSpecialty(dispatchForm.recommendedPerson) }}</span>
              <span>距离: {{ getRecommendedPersonDistance(dispatchForm.recommendedPerson) }}</span>
            </div>
          </template>
        </el-alert>
        <el-form :model="dispatchForm" label-width="100px">
          <el-form-item label="设备信息">
            <el-input v-model="dispatchForm.deviceName" disabled />
          </el-form-item>
          <el-form-item label="故障类型">
            <el-select v-model="dispatchForm.faultType" placeholder="请选择故障类型" style="width: 100%">
              <el-option label="设备离线" value="offline" />
              <el-option label="设备故障" value="fault" />
              <el-option label="维护保养" value="maintenance" />
            </el-select>
          </el-form-item>
          <el-form-item label="运维人员">
            <el-select v-model="dispatchForm.recommendedPerson" placeholder="请选择运维人员" style="width: 100%">
              <el-option 
                v-for="person in recommendedPersons" 
                :key="person.id" 
                :label="`${person.name} - ${person.specialty} (${person.distance})`" 
                :value="person.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="优先级">
            <el-radio-group v-model="dispatchForm.priority">
              <el-radio-button label="high">
                <el-icon><WarningFilled /></el-icon>
                高
              </el-radio-button>
              <el-radio-button label="medium">
                <el-icon><Warning /></el-icon>
                中
              </el-radio-button>
              <el-radio-button label="low">
                <el-icon><InfoFilled /></el-icon>
                低
              </el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注">
            <el-input type="textarea" v-model="dispatchForm.remark" :rows="3" placeholder="请输入派单备注信息" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dispatchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDispatch" :icon="Position">确认派单</el-button>
      </template>
    </el-dialog>

    <!-- 维护计划对话框 -->
    <el-dialog 
      v-model="maintenancePlanDialogVisible" 
      title="维护计划设置" 
      width="600px"
    >
      <div class="maintenance-plan-form">
        <el-form :model="maintenancePlanForm" label-width="100px">
          <el-form-item label="设备选择">
            <el-select v-model="maintenancePlanForm.deviceId" placeholder="请选择设备" style="width: 100%">
              <el-option 
                v-for="device in deviceList" 
                :key="device.id" 
                :label="device.name" 
                :value="device.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="维护类型">
            <el-select v-model="maintenancePlanForm.type" placeholder="请选择维护类型" style="width: 100%">
              <el-option label="定期检查" value="check" />
              <el-option label="清洁保养" value="clean" />
              <el-option label="设备校准" value="calibrate" />
              <el-option label="部件更换" value="replace" />
            </el-select>
          </el-form-item>
          <el-form-item label="维护周期">
            <el-select v-model="maintenancePlanForm.period" placeholder="请选择维护周期" style="width: 100%">
              <el-option label="每日" value="daily" />
              <el-option label="每周" value="weekly" />
              <el-option label="每月" value="monthly" />
              <el-option label="每季度" value="quarterly" />
            </el-select>
          </el-form-item>
          <el-form-item label="下次维护">
            <el-date-picker v-model="maintenancePlanForm.nextTime" type="datetime" placeholder="选择时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input type="textarea" v-model="maintenancePlanForm.remark" :rows="3" placeholder="请输入维护计划备注" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="maintenancePlanDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmMaintenancePlan">确认设置</el-button>
      </template>
    </el-dialog>

    <!-- 添加设备对话框 -->
    <el-dialog 
      v-model="addDeviceDialogVisible" 
      title="添加设备" 
      width="700px"
      class="add-device-dialog"
    >
      <div class="add-device-form">
        <el-form 
          ref="addDeviceFormRef"
          :model="addDeviceForm" 
          :rules="addDeviceRules"
          label-width="100px"
        >
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="设备编号" prop="id">
                <el-input v-model="addDeviceForm.id" placeholder="如: DRN-004" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="设备名称" prop="name">
                <el-input v-model="addDeviceForm.name" placeholder="如: 无人机4号" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="设备类型" prop="type">
                <el-select v-model="addDeviceForm.type" placeholder="请选择设备类型" style="width: 100%">
                  <el-option 
                    v-for="option in deviceTypeOptions" 
                    :key="option.value" 
                    :label="option.label" 
                    :value="option.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="协同层级" prop="dimension">
                <el-select v-model="addDeviceForm.dimension" placeholder="请选择协同层级" style="width: 100%">
                  <el-option 
                    v-for="option in dimensionOptions" 
                    :key="option.value" 
                    :label="option.label" 
                    :value="option.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="安装位置" prop="location">
            <el-select v-model="addDeviceForm.location" placeholder="请选择安装位置" style="width: 100%">
              <el-option 
                v-for="option in baseOptions" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value"
              />
            </el-select>
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="纬度" prop="lat">
                <el-input v-model="addDeviceForm.lat" placeholder="如: 22.71" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="经度" prop="lng">
                <el-input v-model="addDeviceForm.lng" placeholder="如: 113.51" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="安装时间">
            <el-date-picker 
              v-model="addDeviceForm.installTime" 
              type="datetime" 
              placeholder="选择安装时间" 
              style="width: 100%" 
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input 
              type="textarea" 
              v-model="addDeviceForm.remark" 
              :rows="3" 
              placeholder="请输入设备备注信息" 
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="addDeviceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddDevice" :icon="Plus">确认添加</el-button>
      </template>
    </el-dialog>

    <!-- 设备信息悬浮卡片 -->
    <div 
      v-if="showDeviceInfoCard" 
      class="device-info-card glass-card"
      :style="{ left: cardPosition.x + 'px', top: cardPosition.y + 'px' }"
    >
      <div class="card-header">
        <div class="device-title">
          <el-icon class="device-icon" :class="hoveredDevice?.dimension">
            <component :is="getDeviceIcon(hoveredDevice?.type)" />
          </el-icon>
          <span>{{ hoveredDevice?.name }}</span>
        </div>
        <el-tag :type="getStatusType(hoveredDevice?.status)" size="small">{{ hoveredDevice?.statusText }}</el-tag>
      </div>
      <div class="card-body">
        <div class="info-section">
          <div class="info-item">
            <span class="info-label">设备编号</span>
            <span class="info-value">{{ hoveredDevice?.id }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">安装位置</span>
            <span class="info-value">{{ hoveredDevice?.location }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">协同层级</span>
            <span class="info-value">{{ getDimensionText(hoveredDevice?.dimension) }}</span>
          </div>
        </div>
        
        <div class="farming-section">
          <h4>关联养殖数据</h4>
          <div class="farming-stats">
            <div class="farming-stat">
              <span class="stat-label">pH值</span>
              <span class="stat-value">7.2</span>
            </div>
            <div class="farming-stat">
              <span class="stat-label">溶解氧</span>
              <span class="stat-value">6.8</span>
            </div>
            <div class="farming-stat">
              <span class="stat-label">水温</span>
              <span class="stat-value">28.5℃</span>
            </div>
          </div>
        </div>
        
        <div class="alert-section" v-if="deviceAlerts.length > 0">
          <h4>预警历史</h4>
          <div class="alert-list-mini">
            <div class="alert-item-mini" v-for="alert in deviceAlerts" :key="alert.id" :class="alert.level">
              <span class="alert-time">{{ alert.time }}</span>
              <span class="alert-title">{{ alert.title }}</span>
            </div>
          </div>
        </div>
        
        <div class="maintenance-section">
          <h4>维护记录</h4>
          <div class="maintenance-list-mini">
            <div class="maintenance-item-mini" v-for="(record, index) in deviceMaintenanceRecords" :key="index">
              <span class="maintenance-time">{{ record.time }}</span>
              <span class="maintenance-title">{{ record.title }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 环形图详情卡片 -->
    <div 
      v-if="showPieDetailCard" 
      class="pie-detail-card glass-card"
      :style="{ left: pieCardPosition.x + 'px', top: pieCardPosition.y + 'px' }"
    >
      <div class="card-header">
        <span class="title">{{ pieDetailData.name }} 详情</span>
        <el-icon class="close-icon" @click="hidePieDetailCard"><Close /></el-icon>
      </div>
      <div class="card-body">
        <div class="detail-stats">
          <div class="detail-stat">
            <span class="stat-label">设备总数</span>
            <span class="stat-value">{{ pieDetailData.count }}台</span>
          </div>
          <div class="detail-stat">
            <span class="stat-label">在线率</span>
            <span class="stat-value" :class="pieDetailData.onlineRate >= 90 ? 'good' : 'warning'">
              {{ pieDetailData.onlineRate }}%
            </span>
          </div>
          <div class="detail-stat">
            <span class="stat-label">故障率</span>
            <span class="stat-value" :class="pieDetailData.faultRate < 5 ? 'good' : 'danger'">
              {{ pieDetailData.faultRate }}%
            </span>
          </div>
        </div>
        <div class="detail-actions">
          <el-button type="primary" size="small" @click="filterByPieType(pieDetailData.name)">
            筛选该类型设备
          </el-button>
        </div>
      </div>
    </div>

    <!-- 批量派单对话框 -->
    <el-dialog
      v-model="batchDispatchDialogVisible"
      title="批量派单"
      width="600px"
      class="batch-dispatch-dialog"
    >
      <div class="batch-dispatch-form">
        <el-alert
          :title="`已选择 ${selectedDevices.length} 台设备进行批量派单`"
          type="info"
          :closable="false"
          class="selected-info-alert"
        />
        <el-form
          ref="batchDispatchFormRef"
          :model="batchDispatchForm"
          :rules="batchDispatchRules"
          label-width="100px"
        >
          <el-form-item label="运维人员" prop="person">
            <el-select v-model="batchDispatchForm.person" placeholder="请选择运维人员" style="width: 100%">
              <el-option
                v-for="person in recommendedPersons"
                :key="person.id"
                :label="`${person.name} - ${person.specialty} (${person.distance})`"
                :value="person.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="任务类型" prop="faultType">
            <el-select v-model="batchDispatchForm.faultType" placeholder="请选择任务类型" style="width: 100%">
              <el-option label="设备巡检" value="inspection" />
              <el-option label="故障维修" value="fault" />
              <el-option label="定期维护" value="maintenance" />
              <el-option label="紧急处理" value="emergency" />
            </el-select>
          </el-form-item>
          <el-form-item label="优先级" prop="priority">
            <el-radio-group v-model="batchDispatchForm.priority">
              <el-radio-button label="high">
                <el-icon><WarningFilled /></el-icon>
                高
              </el-radio-button>
              <el-radio-button label="medium">
                <el-icon><Warning /></el-icon>
                中
              </el-radio-button>
              <el-radio-button label="low">
                <el-icon><InfoFilled /></el-icon>
                低
              </el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              type="textarea"
              v-model="batchDispatchForm.remark"
              :rows="3"
              placeholder="请输入派单备注信息"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="batchDispatchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchDispatch" :icon="Position">确认派单</el-button>
      </template>
    </el-dialog>

    <!-- 批量维护对话框 -->
    <el-dialog
      v-model="batchMaintainDialogVisible"
      title="批量维护计划"
      width="600px"
      class="batch-maintain-dialog"
    >
      <div class="batch-maintain-form">
        <el-alert
          :title="`已选择 ${selectedDevices.length} 台设备进行批量维护设置`"
          type="info"
          :closable="false"
          class="selected-info-alert"
        />
        <el-form
          ref="batchMaintainFormRef"
          :model="batchMaintainForm"
          :rules="batchMaintainRules"
          label-width="100px"
        >
          <el-form-item label="维护类型" prop="type">
            <el-select v-model="batchMaintainForm.type" placeholder="请选择维护类型" style="width: 100%">
              <el-option label="定期检查" value="check" />
              <el-option label="清洁保养" value="clean" />
              <el-option label="设备校准" value="calibrate" />
              <el-option label="部件更换" value="replace" />
              <el-option label="固件升级" value="firmware" />
            </el-select>
          </el-form-item>
          <el-form-item label="维护周期" prop="period">
            <el-select v-model="batchMaintainForm.period" placeholder="请选择维护周期" style="width: 100%">
              <el-option label="每日" value="daily" />
              <el-option label="每周" value="weekly" />
              <el-option label="每月" value="monthly" />
              <el-option label="每季度" value="quarterly" />
              <el-option label="每年" value="yearly" />
            </el-select>
          </el-form-item>
          <el-form-item label="下次维护" prop="nextTime">
            <el-date-picker
              v-model="batchMaintainForm.nextTime"
              type="datetime"
              placeholder="选择下次维护时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              type="textarea"
              v-model="batchMaintainForm.remark"
              :rows="3"
              placeholder="请输入维护计划备注"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="batchMaintainDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchMaintain" :icon="Tools">确认设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Refresh, Search, Position, VideoCamera, Odometer, Cpu, Ship, 
  ArrowRight, ArrowDown, Download, Warning, Tools, Delete, MapLocation,
  PieChart, List, TrendCharts, Bell, WarningFilled, InfoFilled, Clock,
  Location, Check, Close
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import TiandituMap from '@/router/tianditu.js'

// ==================== 时间工具函数 ====================
const formatDateTime = (date) => {
  const d = date || new Date()
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const formatTime = (date) => {
  const d = date || new Date()
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const getTimeAgo = (minutes) => {
  const now = new Date()
  const past = new Date(now.getTime() - minutes * 60 * 1000)
  return formatDateTime(past)
}

const getRelativeTime = (dateStr) => {
  const now = new Date()
  const past = new Date(dateStr)
  const diffMs = now - past
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMins / 60)
  const diffDays = Math.floor(diffHours / 24)
  
  if (diffMins < 1) return '刚刚'
  if (diffMins < 60) return `${diffMins}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`
  return dateStr.split(' ')[0]
}

const currentTime = ref(formatDateTime())

const updateCurrentTime = () => {
  currentTime.value = formatDateTime()
}

// ==================== 响应式变量 ====================
const selectedCategory = ref('all')
const searchKeyword = ref('')
const dimensionFilter = ref('all')
const statusFilter = ref('all')
const baseFilter = ref('all')
const typeFilter = ref('all')
const trendBaseFilter = ref('all')
const trendTypeFilter = ref('all')
const trendPeriod = ref('30')
const pieBaseFilter = ref('all')
const pieDimensionFilter = ref('all')
const selectedDevices = ref([])
const selectedAlerts = ref([])
const detailDialogVisible = ref(false)
const currentDevice = ref(null)
const activeTab = ref('basic')
const dispatchDialogVisible = ref(false)
const maintenancePlanDialogVisible = ref(false)
const selectAll = ref(false)
const hoveredDevice = ref(null)
const showDeviceInfoCard = ref(false)
const cardPosition = ref({ x: 0, y: 0 })
const activeActionDevice = ref(null)
const currentQuickFilter = ref('')
const selectedBase = ref('')
const showOnlyUrgent = ref(false)
const showPieDetailCard = ref(false)
const pieCardPosition = ref({ x: 0, y: 0 })
const pieDetailData = ref({ name: '', count: 0, onlineRate: 0, faultRate: 0 })

const showAirLayer = ref(true)
const showWaterLayer = ref(true)
const showShoreLayer = ref(true)

const mapRef = ref(null)
const pieChartRef = ref(null)
const trendChartRef = ref(null)
const deviceTrendChartRef = ref(null)
const waterQualityChartRef = ref(null)

// 天地图相关
const tiandituMapInstance = ref(null)
const deviceMarkers = ref([])

let pieChart = null
let trendChart = null
let deviceTrendChart = null
let waterQualityChart = null

// ==================== 数据定义 ====================
const baseList = ref([
  { name: '恒兴南沙', lat: 22.7, lng: 113.5, devices: 45 },
  { name: '太二顺德', lat: 22.8, lng: 113.2, devices: 38 },
  { name: '佛山南海', lat: 23.0, lng: 113.1, devices: 25 },
  { name: '肇庆高要', lat: 23.1, lng: 112.4, devices: 20 },
  { name: '广州番禺', lat: 22.9, lng: 113.3, devices: 15 }
])

// 加载设备GeoJSON数据
const loadDeviceGeoJSON = async () => {
  try {
    const response = await fetch('/data/supervision/devices.geojson')
    if (!response.ok) {
      throw new Error('设备数据加载失败')
    }
    
    const geoJSONData = await response.json()
    
    // 转换GeoJSON数据为设备列表格式
    deviceList.value = geoJSONData.features.map(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      return {
        id: properties.id || `device_${Math.random().toString(36).substr(2, 9)}`,
        name: properties.name || '未知设备',
        type: properties.type || '传感器',
        dimension: properties.dimension || 'shore',
        location: properties.location || '未知位置',
        status: properties.status || 'online',
        statusText: properties.status === 'online' ? '在线' : 
                   properties.status === 'offline' ? '离线' : '故障',
        lastUpdate: properties.lastUpdate || new Date().toISOString(),
        battery: properties.battery || 100,
        lat: coordinates[1], // GeoJSON格式：[经度, 纬度]
        lng: coordinates[0],
        selected: false
      }
    })
    
    
    // 初始化设备统计信息
    updateDeviceStats()
    
  } catch (error) {
    console.error('加载设备GeoJSON数据失败:', error)
    ElMessage.warning('设备数据加载失败')
  }
}

const dispatchForm = ref({
  deviceName: '',
  faultType: '',
  recommendedPerson: '',
  priority: 'medium',
  remark: ''
})

const addDeviceDialogVisible = ref(false)
const addDeviceFormRef = ref(null)
const addDeviceForm = ref({
  id: '',
  name: '',
  type: '',
  dimension: '',
  location: '',
  lat: '',
  lng: '',
  installTime: '',
  remark: ''
})

const deviceTypeOptions = [
  { label: '无人机', value: '无人机' },
  { label: '无人船', value: '无人船' },
  { label: '摄像头', value: '摄像头' },
  { label: '传感器', value: '传感器' }
]

const dimensionOptions = [
  { label: '空域', value: 'air' },
  { label: '水域', value: 'water' },
  { label: '岸线', value: 'shore' }
]

const baseOptions = [
  { label: '恒兴南沙基地', value: '恒兴南沙基地' },
  { label: '太二顺德基地', value: '太二顺德基地' },
  { label: '佛山南海基地', value: '佛山南海基地' },
  { label: '肇庆高要基地', value: '肇庆高要基地' },
  { label: '广州番禺基地', value: '广州番禺基地' }
]

const addDeviceRules = {
  id: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择设备类型', trigger: 'change' }],
  dimension: [{ required: true, message: '请选择协同层级', trigger: 'change' }],
  location: [{ required: true, message: '请选择安装位置', trigger: 'change' }],
  lat: [{ required: true, message: '请输入纬度', trigger: 'blur' }],
  lng: [{ required: true, message: '请输入经度', trigger: 'blur' }]
}

const batchDispatchDialogVisible = ref(false)
const batchDispatchFormRef = ref(null)
const batchDispatchForm = ref({
  person: '',
  priority: 'medium',
  faultType: 'maintenance',
  remark: ''
})

const batchDispatchRules = {
  person: [{ required: true, message: '请选择运维人员', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  faultType: [{ required: true, message: '请选择任务类型', trigger: 'change' }]
}

const batchMaintainDialogVisible = ref(false)
const batchMaintainFormRef = ref(null)
const batchMaintainForm = ref({
  type: '',
  period: '',
  nextTime: '',
  remark: ''
})

const batchMaintainRules = {
  type: [{ required: true, message: '请选择维护类型', trigger: 'change' }],
  period: [{ required: true, message: '请选择维护周期', trigger: 'change' }],
  nextTime: [{ required: true, message: '请选择下次维护时间', trigger: 'change' }]
}

// 快速筛选预设
const quickFilters = ref([
  { key: '', label: '全部' },
  { key: 'zhaoqing_fault', label: '肇庆高要故障设备' },
  { key: 'hengxing_offline', label: '恒兴南沙离线设备' },
  { key: 'air_online', label: '空域在线设备' },
  { key: 'sensor_warning', label: '传感器预警' },
  { key: 'need_maintenance', label: '待维护设备' }
])

const initDeviceAlerts = () => {
  return [
    { id: 1, level: 'warning', title: '通信异常', time: getRelativeTime(getTimeAgo(120)) },
    { id: 2, level: 'info', title: '定期维护提醒', time: getRelativeTime(getTimeAgo(60 * 24)) }
  ]
}

const deviceAlerts = ref(initDeviceAlerts())

const initDeviceMaintenanceRecords = () => {
  return [
    { time: getTimeAgo(60 * 24 * 5).split(' ')[0], title: '固件升级' },
    { time: getTimeAgo(60 * 24 * 10).split(' ')[0], title: '定期维护' },
    { time: getTimeAgo(60 * 24 * 25).split(' ')[0], title: '故障修复' }
  ]
}

const deviceMaintenanceRecords = ref(initDeviceMaintenanceRecords())

const maintenancePlanForm = ref({
  deviceId: '',
  type: '',
  period: '',
  nextTime: '',
  remark: ''
})

const recommendedPersons = ref([
  { id: 1, name: '张工程师', specialty: '无人机维护', distance: '2.5km' },
  { id: 2, name: '李工程师', specialty: '水质传感器', distance: '3.2km' },
  { id: 3, name: '王工程师', specialty: '摄像头维护', distance: '1.8km' },
  { id: 4, name: '赵工程师', specialty: '无人船维护', distance: '4.1km' }
])

const deviceStats = ref({
  total: 143,
  online: 136,
  offline: 5,
  fault: 2,
  air: 5,
  water: 88,
  shore: 50
})

const initDeviceList = () => {
  const now = new Date()
  const nowStr = formatDateTime(now)
  
  return [
    { id: 'DRN-001', name: '无人机1号', type: '无人机', dimension: 'air', location: '恒兴南沙基地', status: 'online', statusText: '在线', lastUpdate: nowStr, installTime: '2025-05-10 09:00:00', lat: 22.71, lng: 113.51 },
    { id: 'DRN-002', name: '无人机2号', type: '无人机', dimension: 'air', location: '太二顺德基地', status: 'online', statusText: '在线', lastUpdate: getTimeAgo(2), installTime: '2025-05-12 14:00:00', lat: 22.81, lng: 113.21 },
    { id: 'DRN-003', name: '无人机3号', type: '无人机', dimension: 'air', location: '肇庆高要基地', status: 'online', statusText: '在线', lastUpdate: getTimeAgo(5), installTime: '2025-05-15 10:00:00', lat: 23.11, lng: 112.41 },
    { id: 'BT-001', name: '无人船1号', type: '无人船', dimension: 'water', location: '恒兴南沙基地', status: 'online', statusText: '在线', lastUpdate: nowStr, installTime: '2025-05-08 08:00:00', lat: 22.69, lng: 113.49 },
    { id: 'BT-002', name: '无人船2号', type: '无人船', dimension: 'water', location: '太二顺德基地', status: 'online', statusText: '在线', lastUpdate: getTimeAgo(3), installTime: '2025-05-10 10:00:00', lat: 22.79, lng: 113.19 },
    { id: 'CAM-001', name: '岸基摄像头1', type: '摄像头', dimension: 'shore', location: '恒兴南沙基地-1号塘', status: 'online', statusText: '在线', lastUpdate: nowStr, installTime: '2025-05-05 15:00:00', lat: 22.70, lng: 113.50 },
    { id: 'CAM-023', name: '岸基摄像头23', type: '摄像头', dimension: 'shore', location: '肇庆高要基地1', status: 'offline', statusText: '离线', lastUpdate: getTimeAgo(240), installTime: '2025-05-20 09:00:00', lat: 23.10, lng: 112.40 },
    { id: 'SEN-001', name: '水质传感器1', type: '传感器', dimension: 'shore', location: '恒兴南沙基地-1号塘', status: 'online', statusText: '在线', lastUpdate: nowStr, installTime: '2025-05-01 10:00:00', lat: 22.70, lng: 113.50 },
    { id: 'SEN-045', name: '水质传感器45', type: '传感器', dimension: 'shore', location: '太二顺德基地1-3号塘', status: 'fault', statusText: '故障', lastUpdate: getTimeAgo(135), installTime: '2025-05-15 14:00:00', lat: 22.80, lng: 113.20 },
    { id: 'SEN-086', name: '水质传感器86', type: '传感器', dimension: 'shore', location: '肇庆高要基地-2号塘', status: 'online', statusText: '在线', lastUpdate: getTimeAgo(1), installTime: '2025-05-18 11:00:00', lat: 23.12, lng: 112.42 }
  ]
}

const deviceList = ref(initDeviceList())

// 更新设备统计信息
const updateDeviceStats = () => {
  // 根据当前显示的设备更新统计信息
  const filteredDevices = deviceList.value.filter(device => {
    if (device.dimension === 'air' && !showAirLayer.value) return false
    if (device.dimension === 'water' && !showWaterLayer.value) return false
    if (device.dimension === 'shore' && !showShoreLayer.value) return false
    return true
  })
  
  deviceStats.value = {
    total: filteredDevices.length,
    online: filteredDevices.filter(d => d.status === 'online').length,
    offline: filteredDevices.filter(d => d.status === 'offline').length,
    fault: filteredDevices.filter(d => d.status === 'fault').length,
    air: filteredDevices.filter(d => d.dimension === 'air').length,
    water: filteredDevices.filter(d => d.dimension === 'water').length,
    shore: filteredDevices.filter(d => d.dimension === 'shore').length
  }
}

const initLifecycleRecords = () => {
  const now = new Date()
  return [
    { time: formatDateTime(now), type: 'success', title: '设备上线', description: '设备成功连接到系统', operator: '系统' },
    { time: getTimeAgo(60 * 24 * 5), type: 'warning', title: '离线事件', description: '设备与服务器连接中断', operator: '系统' },
    { time: getTimeAgo(60 * 24 * 10), type: 'primary', title: '安装完成', description: '设备安装并配置完成', operator: '张工程师' },
    { time: getTimeAgo(60 * 24 * 25), type: 'success', title: '维护完成', description: '定期维护检查完成', operator: '李工程师' }
  ]
}

const lifecycleRecords = ref(initLifecycleRecords())

const initMaintenanceRecords = () => {
  return [
    { time: getTimeAgo(60), type: 'primary', title: '定期维护', description: '对设备进行常规检查和清洁', operator: '张工程师' },
    { time: getTimeAgo(60 * 24 * 5), type: 'warning', title: '故障修复', description: '修复传感器数据传输异常问题', operator: '李工程师' },
    { time: getTimeAgo(60 * 24 * 10), type: 'success', title: '固件升级', description: '升级设备固件至最新版本', operator: '王工程师' }
  ]
}

const maintenanceRecords = ref(initMaintenanceRecords())

const initFaultHistory = () => {
  return [
    { time: getTimeAgo(135), type: '通信故障', description: '设备与服务器连接中断', duration: '2小时', status: 'processing' },
    { time: getTimeAgo(60 * 24 * 5), type: '数据异常', description: '传感器读数超出正常范围', duration: '30分钟', status: 'resolved' },
    { time: getTimeAgo(60 * 24 * 10), type: '电源故障', description: '设备供电不稳定', duration: '1小时', status: 'resolved' }
  ]
}

const faultHistory = ref(initFaultHistory())

const initAlerts = () => {
  const now = new Date()
  return [
    { 
      id: 1, 
      level: 'danger', 
      title: '设备离线预警', 
      description: 'CAM-023 岸基摄像头23 已离线超过4小时', 
      time: formatDateTime(now), 
      progress: 20, 
      status: 'pending',
      statusText: '预警中',
      deviceId: 'CAM-023',
      deviceName: '岸基摄像头23',
      impact: '肇庆高要基地监控盲区，可能影响养殖安全监控',
      selected: false
    },
    { 
      id: 2, 
      level: 'warning', 
      title: '设备故障预警', 
      description: 'SEN-045 水质传感器45 出现通信异常', 
      time: getTimeAgo(135), 
      progress: 60, 
      status: 'dispatched',
      statusText: '派单中',
      deviceId: 'SEN-045',
      deviceName: '水质传感器45',
      impact: '太二顺德基地1-3号塘水质监测中断，建议尽快处理',
      selected: false
    },
    { 
      id: 3, 
      level: 'info', 
      title: '维护提醒', 
      description: 'DRN-001 无人机1号 需要进行定期维护', 
      time: getTimeAgo(60 * 24 * 3), 
      progress: 100, 
      status: 'completed',
      statusText: '已完成',
      deviceId: 'DRN-001',
      deviceName: '无人机1号',
      impact: null,
      selected: false
    },
    { 
      id: 4, 
      level: 'warning', 
      title: '水质异常预警', 
      description: '肇庆高要基地2号塘溶解氧偏低', 
      time: getTimeAgo(60 * 24 * 3 + 30), 
      progress: 40, 
      status: 'processing',
      statusText: '处理中',
      deviceId: 'SEN-086',
      deviceName: '水质传感器86',
      impact: '溶解氧5.2mg/L，低于罗非鱼生长最佳范围，建议增氧',
      selected: false
    }
  ]
}

const alerts = ref(initAlerts())

// ==================== 计算属性 ====================
const alertCount = computed(() => alerts.value.filter(a => a.level === 'danger' || a.level === 'warning').length)

const filteredDevices = computed(() => {
  let result = deviceList.value
  if (baseFilter.value !== 'all') {
    result = result.filter(d => d.location.includes(baseFilter.value))
  }
  if (typeFilter.value !== 'all') {
    result = result.filter(d => d.type === typeFilter.value)
  }
  if (dimensionFilter.value !== 'all') {
    result = result.filter(d => d.dimension === dimensionFilter.value)
  }
  if (statusFilter.value !== 'all') {
    result = result.filter(d => d.status === statusFilter.value)
  }
  if (searchKeyword.value) {
    result = result.filter(d => d.name.includes(searchKeyword.value) || d.id.includes(searchKeyword.value))
  }
  return result
})

const filteredAlerts = computed(() => {
  let result = alerts.value
  if (showOnlyUrgent.value) {
    result = result.filter(a => a.level === 'danger' || a.level === 'warning')
  }
  return result.sort((a, b) => {
    const levelOrder = { danger: 0, warning: 1, info: 2 }
    return levelOrder[a.level] - levelOrder[b.level]
  })
})

const pieStats = computed(() => {
  const filteredData = pieBaseFilter.value !== 'all' 
    ? deviceList.value.filter(d => d.location.includes(pieBaseFilter.value))
    : deviceList.value
  
  const dimensionFiltered = pieDimensionFilter.value !== 'all'
    ? filteredData.filter(d => d.dimension === pieDimensionFilter.value)
    : filteredData
  
  const typeCount = {}
  const typeOnline = {}
  const typeFault = {}
  
  dimensionFiltered.forEach(d => {
    typeCount[d.type] = (typeCount[d.type] || 0) + 1
    if (d.status === 'online') {
      typeOnline[d.type] = (typeOnline[d.type] || 0) + 1
    }
    if (d.status === 'fault') {
      typeFault[d.type] = (typeFault[d.type] || 0) + 1
    }
  })
  
  const total = dimensionFiltered.length || 1
  const colors = { '无人机': '#165DFF', '无人船': '#00B42A', '摄像头': '#FF7D00', '传感器': '#F53F3F' }
  
  return Object.keys(typeCount).map(type => ({
    type,
    count: typeCount[type],
    percent: Math.round((typeCount[type] / total) * 100),
    onlineRate: Math.round(((typeOnline[type] || 0) / typeCount[type]) * 100),
    faultRate: Math.round(((typeFault[type] || 0) / typeCount[type]) * 100),
    color: colors[type] || '#909399'
  }))
})

const trendStats = computed(() => {
  const days = parseInt(trendPeriod.value)
  return {
    avgOnlineRate: Math.round(92 + Math.random() * 5),
    anomalyCount: Math.round(days * 0.3),
    faultRate: (Math.random() * 3).toFixed(1)
  }
})

// ==================== 方法函数 ====================
const getDeviceIcon = (type) => {
  const icons = { '无人机': 'Position', '无人船': 'Ship', '摄像头': 'VideoCamera', '传感器': 'Odometer' }
  return icons[type] || 'Cpu'
}

const getDimensionIcon = (dimension) => {
  const icons = { air: 'Position', water: 'Ship', shore: 'VideoCamera' }
  return icons[dimension] || 'Cpu'
}

const getDeviceDimension = (type) => {
  const dimensions = { '无人机': 'air', '无人船': 'water', '摄像头': 'shore', '传感器': 'shore' }
  return dimensions[type] || 'shore'
}

const getDeviceTypeTag = (type) => {
  const tags = { '无人机': 'primary', '无人船': 'success', '摄像头': 'warning', '传感器': 'info' }
  return tags[type] || 'info'
}

const getDimensionTag = (dimension) => {
  const tags = { air: 'primary', water: 'success', shore: 'warning' }
  return tags[dimension] || 'info'
}

const getDimensionText = (dimension) => {
  const texts = { air: '空域', water: '水域', shore: '岸线' }
  return texts[dimension] || '未知'
}

const getStatusType = (status) => {
  const types = { online: 'success', offline: 'warning', fault: 'danger' }
  return types[status] || 'info'
}

const getAlertStatusType = (status) => {
  const types = { pending: 'danger', dispatched: 'warning', processing: 'primary', completed: 'success' }
  return types[status] || 'info'
}

const getRecommendedPersonName = (id) => {
  const person = recommendedPersons.value.find(p => p.id === id)
  return person ? person.name : ''
}

const getRecommendedPersonSpecialty = (id) => {
  const person = recommendedPersons.value.find(p => p.id === id)
  return person ? person.specialty : ''
}

const getRecommendedPersonDistance = (id) => {
  const person = recommendedPersons.value.find(p => p.id === id)
  return person ? person.distance : ''
}

// 快速筛选
const applyQuickFilter = (filter) => {
  currentQuickFilter.value = filter.key
  baseFilter.value = 'all'
  typeFilter.value = 'all'
  dimensionFilter.value = 'all'
  statusFilter.value = 'all'
  
  switch(filter.key) {
    case 'zhaoqing_fault':
      baseFilter.value = '肇庆高要'
      statusFilter.value = 'fault'
      break
    case 'hengxing_offline':
      baseFilter.value = '恒兴南沙'
      statusFilter.value = 'offline'
      break
    case 'air_online':
      dimensionFilter.value = 'air'
      statusFilter.value = 'online'
      break
    case 'sensor_warning':
      typeFilter.value = '传感器'
      statusFilter.value = 'fault'
      break
    case 'need_maintenance':
      statusFilter.value = 'offline'
      break
  }
  
  ElMessage.success(`已应用筛选: ${filter.label}`)
}

// 全选处理
const handleSelectAll = () => {
  filteredDevices.value.forEach(device => {
    device.selected = selectAll.value
  })
  selectedDevices.value = selectAll.value ? filteredDevices.value.map(d => d.id) : []
}

// 单个设备选择
const handleDeviceSelect = (device) => {
  if (device.selected) {
    selectedDevices.value.push(device.id)
  } else {
    const index = selectedDevices.value.indexOf(device.id)
    if (index > -1) {
      selectedDevices.value.splice(index, 1)
    }
  }
  selectAll.value = selectedDevices.value.length === filteredDevices.value.length
}

// 预警选择
const handleAlertSelect = (alert) => {
  if (alert.selected) {
    selectedAlerts.value.push(alert.id)
  } else {
    const index = selectedAlerts.value.indexOf(alert.id)
    if (index > -1) {
      selectedAlerts.value.splice(index, 1)
    }
  }
}

// 行悬停处理
const handleRowHover = (device) => {
  hoveredDevice.value = device
}

const handleRowLeave = () => {
  hoveredDevice.value = null
}

// 显示设备信息卡片
const showDeviceCard = (device, event) => {
  hoveredDevice.value = device
  showDeviceInfoCard.value = true
  
  const rect = event.target.getBoundingClientRect()
  cardPosition.value = {
    x: rect.right + 10,
    y: rect.top
  }
}

const hideDeviceCard = () => {
  showDeviceInfoCard.value = false
}

// 操作菜单显示/隐藏
const showActionMenu = (device) => {
  activeActionDevice.value = device
}

const hideActionMenu = () => {
  activeActionDevice.value = null
}

// 行点击处理 - 图-表-图联动
const handleRowClick = (row) => {
  // 高亮天地图上的设备
  // if (tiandituMapInstance.value && tiandituMapInstance.value.map) {
  //   // 将地图中心定位到设备位置
  //   tiandituMapInstance.value.map.panTo(new T.LngLat(row.lng, row.lat))
  //   tiandituMapInstance.value.map.setZoom(14)
  // }
  
  // 更新状态趋势图为该设备的历史状态
  updateTrendChartForDevice(row)
  
  ElMessage.success(`已定位设备: ${row.name}`)
}

const updateTrendChartForDevice = (device) => {
  if (!trendChart) return
  
  const dates = []
  const deviceData = []
  const days = parseInt(trendPeriod.value)
  const now = new Date()
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    deviceData.push(Math.round(70 + Math.random() * 30))
  }
  
  const colorMap = { '无人机': '#165DFF', '无人船': '#00B42A', '摄像头': '#FF7D00', '传感器': '#F53F3F' }
  
  trendChart.setOption({
    title: { 
      text: `${device.name} - 状态趋势`, 
      textStyle: { color: '#fff', fontSize: 14 },
      left: 'center'
    },
    series: [
      { 
        name: '设备状态', 
        type: 'line', 
        smooth: true, 
        data: deviceData, 
        itemStyle: { color: colorMap[device.type] || '#165DFF' }, 
        areaStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: colorMap[device.type] ? colorMap[device.type] + '4D' : 'rgba(22, 93, 255, 0.3)' }, 
            { offset: 1, color: colorMap[device.type] ? colorMap[device.type] + '0D' : 'rgba(22, 93, 255, 0.05)' }
          ]) 
        } 
      }
    ]
  })
}

// 基地选择
const selectBase = (base) => {
  selectedBase.value = base.name
  baseFilter.value = base.name
  
  // 更新天地图视角到选中基地
  if (tiandituMapInstance.value && tiandituMapInstance.value.map) {
    tiandituMapInstance.value.map.panTo(new T.LngLat(base.lng, base.lat))
    tiandituMapInstance.value.map.setZoom(12)
  }
  
  ElMessage.success(`已定位到基地: ${base.name}`)
}

// 定位设备
const locateDevice = (deviceId) => {
  const device = deviceList.value.find(d => d.id === deviceId)
  if (device) {
    searchKeyword.value = device.name
    handleRowClick(device)
  }
}

const handleTypeChange = () => {
  // 设备类型筛选变化处理
}

const drillDownStat = (type) => {
  statusFilter.value = type === 'total' ? 'all' : type
  ElMessage.info(`已筛选${type === 'total' ? '全部' : type === 'online' ? '在线' : type === 'offline' ? '离线' : '故障'}设备`)
}

const handleDimensionChange = () => {}
const handleStatusChange = () => {}
const handleBaseFilterChange = () => {
  updatePieChart()
}

// 初始化天地图
const initTiandituMap = async () => {
  if (!mapRef.value) return
  
  try {
    // 加载配置数据
    let tiandituConfig = { tk: '' } // 
    try {
      const response = await fetch('/data/config.json')
      if (response.ok) {
        const configData = await response.json()
        tiandituConfig = configData.tianditu || tiandituConfig
      } else {
        console.warn('配置加载失败')
      }
    } catch (error) {
      console.error('加载配置出错:', error)
    }
    
    // 确保API密钥不为空
    if (!tiandituConfig.tk) {
      console.error('天地图API密钥为空')
    }
    
    // 创建天地图实例
    tiandituMapInstance.value = new TiandituMap({
      containerId: 'device-tianditu-map',
      tk: tiandituConfig.tk,
      center: { lon: 113.23, lat: 22.66 }, // 广东省中心坐标
      zoom: 9
    })
    
    // 初始化地图
    await tiandituMapInstance.value.init()
    
    // 添加设备标记
    addDeviceMarkers()
    
  } catch (error) {
    console.error('初始化天地图失败:', error)
    ElMessage.error('地图初始化失败，请检查网络连接')
  }
}
// 创建设备标记
const createDeviceMarker = (device) => {
  try {
    // 根据设备状态设置颜色
    const colors = {
      online: '#00B42A',    // 绿色 - 在线
      offline: '#909399',   // 灰色 - 离线
      fault: '#F53F3F'      // 红色 - 故障
    }
    
    const color = colors[device.status] || colors.offline
    
    // 根据设备类型设置图标
    const icons = {
      '无人机': '🚁',
      '无人船': '🚢',
      '摄像头': '📹',
      '传感器': '📡'
    }
    
    const icon = icons[device.type] || '📱'
    
    // 根据设备维度设置边框颜色
    const borderColors = {
      air: '#165DFF',    // 蓝色 - 空域
      water: '#00B42A',  // 绿色 - 水域
      shore: '#FF7D00'   // 橙色 - 岸线
    }
    
    const borderColor = borderColors[device.dimension] || '#909399'
    
    // 创建SVG图标
    const svg = `
      <svg width="48" height="48" xmlns="http://www.w3.org/2000/svg">
        <!-- 外圈边框 -->
        <circle cx="24" cy="24" r="16" fill="${borderColor}" stroke="none" opacity="0.3"/>
        <!-- 背景圆形 -->
        <circle cx="24" cy="24" r="12" fill="${color}" stroke="white" stroke-width="2"/>
        <!-- 设备图标 -->
        <text x="24" y="28" text-anchor="middle" fill="white" font-size="12" font-family="Arial, sans-serif" font-weight="bold">${icon}</text>
      </svg>
    `
    
    const iconSvg = 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svg)))
    
    // 创建标记
    const marker = new T.Marker(new T.LngLat(device.lng, device.lat), {
      icon: new T.Icon({
        iconUrl: iconSvg,
        iconSize: new T.Point(48, 48),
        iconAnchor: new T.Point(24, 48)
      })
    })
    
    // 添加点击事件
    marker.addEventListener('click', () => {
      handleDeviceMarkerClick(device)
    })
    
    return marker
  } catch (error) {
    console.error('创建设备标记失败:', error)
    return null
  }
}

// 添加设备标记到地图
const addDeviceMarkers = () => {
  if (!tiandituMapInstance.value || !tiandituMapInstance.value.map) return
  
  // 先清除现有标记
  clearDeviceMarkers()
  
  // 根据图层勾选状态筛选设备
  const filteredDevices = deviceList.value.filter(device => {
    if (device.dimension === 'air' && !showAirLayer.value) return false
    if (device.dimension === 'water' && !showWaterLayer.value) return false
    if (device.dimension === 'shore' && !showShoreLayer.value) return false
    return true
  })
  
  // 添加筛选后的设备标记
  filteredDevices.forEach(device => {
    const marker = createDeviceMarker(device)
    if (marker) {
      tiandituMapInstance.value.map.addOverLay(marker)
      deviceMarkers.value.push(marker)
    }
  })
}

// 清除设备标记
const clearDeviceMarkers = () => {
  if (tiandituMapInstance.value && tiandituMapInstance.value.map) {
    deviceMarkers.value.forEach(marker => {
      tiandituMapInstance.value.map.removeOverLay(marker)
    })
  }
  deviceMarkers.value = []
}

// 设备标记点击事件
const handleDeviceMarkerClick = (device) => {
  // 高亮显示设备信息
  handleRowClick(device)
  
  // 显示提示信息
  ElMessage.info(`设备: ${device.name} (${device.status === 'online' ? '在线' : device.status === 'offline' ? '离线' : '故障'})`)
}

const toggleLayer = (layer) => {
  const layerNames = { air: '空域', water: '水域', shore: '岸线' }
  // 使用对象映射替代 eval，避免安全风险
  const layerStateMap = {
    air: showAirLayer,
    water: showWaterLayer,
    shore: showShoreLayer
  }
  const isVisible = layerStateMap[layer]?.value ?? false
  ElMessage.success(`${layerNames[layer]}图层已${isVisible ? '显示' : '隐藏'}`)

  // 更新设备标记
  addDeviceMarkers()
}

const viewDevice = (device) => {
  currentDevice.value = { 
    ...device,
    viewTime: formatDateTime()
  }
  
  lifecycleRecords.value = [
    { time: device.lastUpdate, type: 'success', title: '设备上线', description: '设备成功连接到系统', operator: '系统' },
    { time: getTimeAgo(60 * 24 * 5), type: 'warning', title: '离线事件', description: '设备与服务器连接中断', operator: '系统' },
    { time: getTimeAgo(60 * 24 * 10), type: 'primary', title: '安装完成', description: '设备安装并配置完成', operator: '张工程师' },
    { time: getTimeAgo(60 * 24 * 25), type: 'success', title: '维护完成', description: '定期维护检查完成', operator: '李工程师' }
  ]
  
  maintenanceRecords.value = [
    { time: getTimeAgo(60), type: 'primary', title: '定期维护', description: '对设备进行常规检查和清洁', operator: '张工程师' },
    { time: getTimeAgo(60 * 24 * 5), type: 'warning', title: '故障修复', description: '修复传感器数据传输异常问题', operator: '李工程师' },
    { time: getTimeAgo(60 * 24 * 10), type: 'success', title: '固件升级', description: '升级设备固件至最新版本', operator: '王工程师' }
  ]
  
  faultHistory.value = [
    { time: device.status === 'fault' ? device.lastUpdate : getTimeAgo(60 * 24 * 5), type: '通信故障', description: '设备与服务器连接中断', duration: '2小时', status: device.status === 'fault' ? 'processing' : 'resolved' },
    { time: getTimeAgo(60 * 24 * 10), type: '数据异常', description: '传感器读数超出正常范围', duration: '30分钟', status: 'resolved' },
    { time: getTimeAgo(60 * 24 * 15), type: '电源故障', description: '设备供电不稳定', duration: '1小时', status: 'resolved' }
  ]
  
  deviceAlerts.value = [
    { id: 1, level: device.status === 'fault' ? 'danger' : 'warning', title: device.status === 'fault' ? '设备故障' : '通信异常', time: getRelativeTime(device.lastUpdate) },
    { id: 2, level: 'info', title: '定期维护提醒', time: getRelativeTime(getTimeAgo(60 * 24)) }
  ]
  
  deviceMaintenanceRecords.value = [
    { time: getTimeAgo(60 * 24 * 5).split(' ')[0], title: '固件升级' },
    { time: getTimeAgo(60 * 24 * 10).split(' ')[0], title: '定期维护' },
    { time: getTimeAgo(60 * 24 * 25).split(' ')[0], title: '故障修复' }
  ]
  
  detailDialogVisible.value = true
  nextTick(() => {
    initDeviceTrendChart()
    initWaterQualityChart()
  })
}

const dispatchOrder = (device) => {
  dispatchForm.value.deviceName = device.name
  dispatchForm.value.recommendedPerson = recommendedPersons.value[0].id
  dispatchDialogVisible.value = true
}

const maintainDevice = (device) => {
  ElMessage.info(`维护设备: ${device.name}`)
}

const removeDevice = (device) => {
  ElMessageBox.confirm(`确定要移除设备 ${device.name} 吗？`, '确认', {
    type: 'warning'
  }).then(() => {
    ElMessage.success('设备已移除')
  })
}

const batchMaintain = () => {
  if (selectedDevices.value.length === 0) {
    ElMessage.warning('请先选择要维护的设备')
    return
  }
  batchMaintainForm.value = {
    type: '',
    period: '',
    nextTime: '',
    remark: ''
  }
  batchMaintainDialogVisible.value = true
}

const confirmBatchMaintain = async () => {
  if (!batchMaintainFormRef.value) return
  
  await batchMaintainFormRef.value.validate((valid) => {
    if (valid) {
      const deviceNames = deviceList.value
        .filter(d => selectedDevices.value.includes(d.id))
        .map(d => d.name)
        .join('、')
      
      ElMessage.success(`已为 ${selectedDevices.value.length} 台设备设置维护计划`)
      batchMaintainDialogVisible.value = false
      selectedDevices.value = []
      selectAll.value = false
      
      const newAlert = {
        id: Date.now(),
        level: 'info',
        title: '批量维护计划设置',
        description: `已为 ${deviceNames} 等设备设置${batchMaintainForm.value.type === 'check' ? '定期检查' : batchMaintainForm.value.type === 'clean' ? '清洁保养' : batchMaintainForm.value.type === 'calibrate' ? '设备校准' : batchMaintainForm.value.type === 'replace' ? '部件更换' : '固件升级'}计划`,
        time: formatDateTime(),
        progress: 0,
        status: 'pending',
        statusText: '待执行',
        deviceId: 'BATCH',
        deviceName: '批量设备',
        impact: null,
        selected: false
      }
      alerts.value.unshift(newAlert)
    }
  })
}

const batchExport = () => {
  if (selectedDevices.value.length === 0) {
    ElMessage.warning('请先选择要导出的设备')
    return
  }
  
  const dataToExport = deviceList.value.filter(d => selectedDevices.value.includes(d.id))
  const csvContent = convertToCSV(dataToExport)
  downloadCSV(csvContent, `批量设备数据_${formatDateTime().replace(/[:\s]/g, '_')}.csv`)
  
  ElMessage.success(`成功导出 ${dataToExport.length} 台设备数据`)
  selectedDevices.value = []
  selectAll.value = false
}

const batchRemove = () => {
  if (selectedDevices.value.length === 0) {
    ElMessage.warning('请先选择要移除的设备')
    return
  }
  
  const devicesToRemove = deviceList.value.filter(d => selectedDevices.value.includes(d.id))
  const onlineCount = devicesToRemove.filter(d => d.status === 'online').length
  const offlineCount = devicesToRemove.filter(d => d.status === 'offline').length
  const faultCount = devicesToRemove.filter(d => d.status === 'fault').length
  
  ElMessageBox.confirm(
    `确定要移除选中的 ${selectedDevices.value.length} 台设备吗？\n\n` +
    `其中：在线 ${onlineCount} 台、离线 ${offlineCount} 台、故障 ${faultCount} 台\n\n` +
    `此操作不可恢复，请谨慎操作！`,
    '确认批量移除',
    {
      type: 'warning',
      confirmButtonText: '确认移除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(() => {
    deviceList.value = deviceList.value.filter(d => !selectedDevices.value.includes(d.id))
    
    deviceStats.value.total -= selectedDevices.value.length
    deviceStats.value.online -= onlineCount
    deviceStats.value.offline -= offlineCount
    deviceStats.value.fault -= faultCount
    
    devicesToRemove.forEach(d => {
      if (d.dimension === 'air') deviceStats.value.air--
      else if (d.dimension === 'water') deviceStats.value.water--
      else if (d.dimension === 'shore') deviceStats.value.shore--
    })
    
    ElMessage.success(`已成功移除 ${selectedDevices.value.length} 台设备`)
    selectedDevices.value = []
    selectAll.value = false
    
    nextTick(() => {
      initMapChart()
      initPieChart()
    })
  })
}

const batchDispatch = () => {
  if (selectedDevices.value.length === 0) {
    ElMessage.warning('请先选择要派单的设备')
    return
  }
  
  batchDispatchForm.value = {
    person: '',
    priority: 'medium',
    faultType: 'maintenance',
    remark: ''
  }
  batchDispatchDialogVisible.value = true
}

const confirmBatchDispatch = async () => {
  if (!batchDispatchFormRef.value) return
  
  await batchDispatchFormRef.value.validate((valid) => {
    if (valid) {
      const person = recommendedPersons.value.find(p => p.id === batchDispatchForm.value.person)
      const deviceNames = deviceList.value
        .filter(d => selectedDevices.value.includes(d.id))
        .map(d => d.name)
        .join('、')
      
      ElMessage.success(`批量派单成功！已分配给${person?.name || '运维人员'}`)
      batchDispatchDialogVisible.value = false
      selectedDevices.value = []
      selectAll.value = false
      
      const newAlert = {
        id: Date.now(),
        level: batchDispatchForm.value.priority === 'high' ? 'danger' : batchDispatchForm.value.priority === 'medium' ? 'warning' : 'info',
        title: '批量派单',
        description: `${deviceNames} 等 ${selectedDevices.value.length} 台设备已派单给${person?.name || '运维人员'}`,
        time: formatDateTime(),
        progress: 20,
        status: 'dispatched',
        statusText: '派单中',
        deviceId: 'BATCH',
        deviceName: '批量设备',
        impact: null,
        selected: false
      }
      alerts.value.unshift(newAlert)
    }
  })
}

const batchProcessAlerts = () => {
  if (selectedAlerts.value.length === 0) {
    ElMessage.warning('请先选择要处理的预警')
    return
  }
  ElMessage.success(`批量处理 ${selectedAlerts.value.length} 条预警`)
  selectedAlerts.value = []
  alerts.value.forEach(a => a.selected = false)
}

const exportData = () => {
  const dataToExport = selectedDevices.value.length > 0 
    ? deviceList.value.filter(d => selectedDevices.value.includes(d.id))
    : deviceList.value
  
  const csvContent = convertToCSV(dataToExport)
  downloadCSV(csvContent, `设备数据_${formatDateTime().replace(/[:\s]/g, '_')}.csv`)
  
  ElMessage.success(`成功导出 ${dataToExport.length} 台设备数据`)
}

const convertToCSV = (data) => {
  const headers = ['设备编号', '设备名称', '设备类型', '协同层级', '安装位置', '状态', '最后更新', '安装时间', '纬度', '经度']
  const rows = data.map(device => [
    device.id,
    device.name,
    device.type,
    getDimensionText(device.dimension),
    device.location,
    device.statusText,
    device.lastUpdate,
    device.installTime,
    device.lat,
    device.lng
  ])
  return [headers.join(','), ...rows.map(row => row.join(','))].join('\n')
}

const downloadCSV = (content, filename) => {
  const blob = new Blob(['\ufeff' + content], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  link.click()
  URL.revokeObjectURL(link.href)
}

const addDevice = () => {
  addDeviceForm.value = {
    id: '',
    name: '',
    type: '',
    dimension: '',
    location: '',
    lat: '',
    lng: '',
    installTime: new Date(),
    remark: ''
  }
  addDeviceDialogVisible.value = true
}

const confirmAddDevice = async () => {
  if (!addDeviceFormRef.value) return
  
  await addDeviceFormRef.value.validate((valid) => {
    if (valid) {
      const newDevice = {
        id: addDeviceForm.value.id,
        name: addDeviceForm.value.name,
        type: addDeviceForm.value.type,
        dimension: addDeviceForm.value.dimension,
        location: addDeviceForm.value.location,
        status: 'online',
        statusText: '在线',
        lastUpdate: formatDateTime(),
        installTime: addDeviceForm.value.installTime ? formatDateTime(addDeviceForm.value.installTime) : formatDateTime(),
        lat: parseFloat(addDeviceForm.value.lat),
        lng: parseFloat(addDeviceForm.value.lng)
      }
      
      deviceList.value.unshift(newDevice)
      deviceStats.value.total++
      deviceStats.value.online++
      
      if (newDevice.dimension === 'air') deviceStats.value.air++
      else if (newDevice.dimension === 'water') deviceStats.value.water++
      else if (newDevice.dimension === 'shore') deviceStats.value.shore++
      
      addDeviceDialogVisible.value = false
      ElMessage.success(`设备 ${newDevice.name} 添加成功`)
      
      nextTick(() => {
        initMapChart()
        initPieChart()
      })
    }
  })
}

const refreshDevices = () => {
  const now = formatDateTime()
  
  deviceList.value.forEach(device => {
    if (device.status === 'online') {
      device.lastUpdate = now
    }
  })
  
  alerts.value.forEach(alert => {
    if (alert.status === 'pending') {
      alert.time = now
    }
  })
  
  updateCurrentTime()
  
  ElMessage.success('设备状态已刷新，所有在线设备时间已更新')
}

const handleAlert = (alert) => {
  if (alert.status === 'pending') {
    // 打开智能派单对话框
    dispatchForm.value.deviceName = alert.deviceName
    dispatchForm.value.faultType = alert.level === 'danger' ? 'fault' : 'offline'
    dispatchForm.value.recommendedPerson = recommendedPersons.value[0].id
    dispatchForm.value.priority = alert.level === 'danger' ? 'high' : 'medium'
    dispatchDialogVisible.value = true
  } else if (alert.status === 'dispatched') {
    ElMessage.info(`跟进预警: ${alert.title}`)
  }
}

const confirmDispatch = () => {
  ElMessage.success('派单成功，已同步至应急管理模块')
  dispatchDialogVisible.value = false
  
  // 更新预警状态
  const alert = alerts.value.find(a => a.deviceName === dispatchForm.value.deviceName && a.status === 'pending')
  if (alert) {
    alert.status = 'dispatched'
    alert.statusText = '派单中'
    alert.progress = 50
  }
}

const confirmMaintenancePlan = () => {
  ElMessage.success('维护计划设置成功，到期将自动推送提醒')
  maintenancePlanDialogVisible.value = false
}

const createMaintenanceOrder = () => {
  ElMessage.success('维护工单已创建，已同步至预警中心和应急管理模块')
  detailDialogVisible.value = false
}

const exportLifecycle = () => {
  ElMessage.success('设备履历导出中...')
}

const filterByPieType = (type) => {
  typeFilter.value = type
  hidePieDetailCard()
  ElMessage.success(`已筛选设备类型: ${type}`)
}

const hidePieDetailCard = () => {
  showPieDetailCard.value = false
}

// ==================== 图表初始化 ====================
// 初始化地图图表（兼容旧代码）
const initMapChart = () => {
  // 现在使用天地图，此函数保持兼容性
  initTiandituMap()
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  if (pieChart) pieChart.dispose()
  pieChart = echarts.init(pieChartRef.value)
  
  const filteredData = pieBaseFilter.value !== 'all' 
    ? deviceList.value.filter(d => d.location.includes(pieBaseFilter.value))
    : deviceList.value
  
  const dimensionFiltered = pieDimensionFilter.value !== 'all'
    ? filteredData.filter(d => d.dimension === pieDimensionFilter.value)
    : filteredData
  
  const typeCount = {}
  dimensionFiltered.forEach(d => {
    typeCount[d.type] = (typeCount[d.type] || 0) + 1
  })
  
  const pieData = Object.keys(typeCount).map(type => ({
    value: typeCount[type],
    name: type,
    itemStyle: { 
      color: type === '无人机' ? '#165DFF' : type === '无人船' ? '#00B42A' : type === '摄像头' ? '#FF7D00' : '#F53F3F'
    }
  }))
  
  pieChart.setOption({
    tooltip: { 
      trigger: 'item', 
      backgroundColor: 'rgba(13, 35, 57, 0.95)', 
      borderColor: 'rgba(22, 93, 255, 0.3)', 
      textStyle: { color: '#fff' },
      formatter: (params) => {
        const stat = pieStats.value.find(s => s.type === params.name)
        return `
          <div style="padding: 8px;">
            <div style="font-weight: bold; margin-bottom: 8px; color: ${params.color};">${params.name}</div>
            <div style="font-size: 12px; color: #c0c4cc;">数量: ${params.value}台</div>
            <div style="font-size: 12px; color: #c0c4cc;">占比: ${params.percent}%</div>
            <div style="font-size: 12px; color: #c0c4cc;">在线率: ${stat?.onlineRate || 0}%</div>
          </div>
        `
      }
    },
    legend: { 
      orient: 'vertical', 
      right: '5%', 
      top: 'center', 
      textStyle: { color: '#c0c4cc', fontSize: 11 }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['40%', '50%'],
      data: pieData,
      label: { 
        show: true,
        position: 'outside',
        formatter: '{b}\n{d}%',
        color: '#fff',
        fontSize: 11
      },
      labelLine: { 
        lineStyle: { color: 'rgba(255, 255, 255, 0.3)' }
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 20,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        },
        scale: true,
        scaleSize: 10
      }
    }]
  })
  
  pieChart.off('click')
  pieChart.on('click', (params) => {
    // 显示详情卡片
    const stat = pieStats.value.find(s => s.type === params.name)
    pieDetailData.value = {
      name: params.name,
      count: params.value,
      onlineRate: stat?.onlineRate || 0,
      faultRate: stat?.faultRate || 0
    }
    
    // 计算卡片位置
    const rect = pieChartRef.value.getBoundingClientRect()
    pieCardPosition.value = {
      x: rect.left + rect.width / 2 + 20,
      y: rect.top + rect.height / 2 - 50
    }
    showPieDetailCard.value = true
    
    // 同时筛选设备列表
    typeFilter.value = params.name
    ElMessage.success(`已筛选设备类型: ${params.name}`)
  })
}

const updatePieChart = () => {
  initPieChart()
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)
  
  const dates = []
  const onlineData = []
  const offlineData = []
  const faultData = []
  const anomalyPoints = []
  
  const days = parseInt(trendPeriod.value)
  const now = new Date()
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    
    const online = Math.round(130 + Math.random() * 10)
    const offline = Math.round(3 + Math.random() * 3)
    const fault = Math.round(1 + Math.random() * 2)
    
    onlineData.push(online)
    offlineData.push(offline)
    faultData.push(fault)
    
    // 标记异常点
    if (offline > 5 || fault > 2) {
      anomalyPoints.push({
        xAxis: dates[dates.length - 1],
        yAxis: online,
        value: offline > 5 ? '离线异常' : '故障异常'
      })
    }
  }
  
  trendChart.setOption({
    tooltip: { 
      trigger: 'axis', 
      backgroundColor: 'rgba(13, 35, 57, 0.95)', 
      borderColor: 'rgba(22, 93, 255, 0.3)', 
      textStyle: { color: '#fff' }
    },
    legend: { 
      data: ['在线', '离线', '故障'], 
      textStyle: { color: '#c0c4cc', fontSize: 10 },
      top: 0,
      itemWidth: 12,
      itemHeight: 8
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '18%', containLabel: true },
    xAxis: { 
      type: 'category', 
      data: dates, 
      axisLine: { lineStyle: { color: 'rgba(255, 255, 255, 0.1)' } }, 
      axisLabel: { color: '#909399', fontSize: 10 },
      axisTick: { show: false }
    },
    yAxis: { 
      type: 'value', 
      axisLine: { show: false }, 
      axisLabel: { color: '#909399', fontSize: 10 }, 
      splitLine: { lineStyle: { color: 'rgba(255, 255, 255, 0.05)' } }
    },
    series: [
      { 
        name: '在线', 
        type: 'line', 
        smooth: true, 
        data: onlineData, 
        itemStyle: { color: '#00B42A' }, 
        lineStyle: { width: 2 },
        areaStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 180, 42, 0.3)' }, 
            { offset: 1, color: 'rgba(0, 180, 42, 0.02)' }
          ]) 
        },
        markPoint: {
          data: anomalyPoints.map(p => ({
            coord: [p.xAxis, p.yAxis],
            value: p.value,
            itemStyle: { color: '#F53F3F' }
          })),
          symbol: 'pin',
          symbolSize: 30,
          label: { show: false }
        }
      },
      { 
        name: '离线', 
        type: 'line', 
        smooth: true, 
        data: offlineData, 
        itemStyle: { color: '#FF7D00' },
        lineStyle: { width: 2 }
      },
      { 
        name: '故障', 
        type: 'line', 
        smooth: true, 
        data: faultData, 
        itemStyle: { color: '#F53F3F' },
        lineStyle: { width: 2 }
      }
    ]
  })
  
  trendChart.off('click')
  trendChart.on('click', (params) => {
    // 点击时间点筛选该时段的设备
    ElMessage.info(`查看 ${params.name} 的设备状态`)
  })
}

const updateTrendChart = () => {
  initTrendChart()
}

const initDeviceTrendChart = () => {
  if (!deviceTrendChartRef.value) return
  if (deviceTrendChart) deviceTrendChart.dispose()
  deviceTrendChart = echarts.init(deviceTrendChartRef.value)
  
  const hours = []
  const data = []
  
  for (let i = 23; i >= 0; i--) {
    hours.push(`${i}:00`)
    data.push(Math.round(80 + Math.random() * 20))
  }
  
  deviceTrendChart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: hours, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
    yAxis: { type: 'value', min: 0, max: 100, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    series: [{
      name: '设备状态',
      type: 'line',
      smooth: true,
      data: data,
      itemStyle: { color: '#165DFF' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(22, 93, 255, 0.3)' }, { offset: 1, color: 'rgba(22, 93, 255, 0.05)' }]) }
    }]
  })
}

const initWaterQualityChart = () => {
  if (!waterQualityChartRef.value) return
  if (waterQualityChart) waterQualityChart.dispose()
  waterQualityChart = echarts.init(waterQualityChartRef.value)
  
  const dates = []
  const phData = []
  const oxygenData = []
  const tempData = []
  
  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    phData.push((7.0 + Math.random() * 0.5).toFixed(1))
    oxygenData.push((6.5 + Math.random() * 0.5).toFixed(1))
    tempData.push((28.0 + Math.random() * 1.0).toFixed(1))
  }
  
  waterQualityChart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    legend: { data: ['pH值', '溶解氧', '水温'], textStyle: { color: '#c0c4cc' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: { type: 'category', data: dates, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
    yAxis: { type: 'value', axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    series: [
      { name: 'pH值', type: 'line', smooth: true, data: phData, itemStyle: { color: '#165DFF' } },
      { name: '溶解氧', type: 'line', smooth: true, data: oxygenData, itemStyle: { color: '#00B42A' } },
      { name: '水温', type: 'line', smooth: true, data: tempData, itemStyle: { color: '#FF7D00' } }
    ]
  })
}

// ==================== 生命周期钩子 ====================
let timeUpdateTimer = null
let deviceUpdateTimer = null

const updateDeviceListTime = () => {
  const now = formatDateTime()
  deviceList.value.forEach(device => {
    if (device.status === 'online') {
      device.lastUpdate = now
    }
  })
}

// 图表初始化标志
const chartsInitialized = ref(false)

// 初始化所有图表
const initAllCharts = () => {
  if (chartsInitialized.value) return
  
  nextTick(() => {
    setTimeout(() => {
      try {
        initMapChart()
        initPieChart()
        initTrendChart()
        chartsInitialized.value = true
      } catch (error) {
        console.error('图表初始化失败:', error)
      }
    }, 100)
  })
}

// 销毁所有图表
const disposeAllCharts = () => {
  // 清除天地图标记
  clearDeviceMarkers()
  
  // 清理天地图实例（天地图API没有destroy方法）
  if (tiandituMapInstance.value && tiandituMapInstance.value.map) {
    // 移除地图容器中的所有覆盖物
    tiandituMapInstance.value.map.clearOverLays()
    // 重置地图实例
    tiandituMapInstance.value = null
  }
  
  if (pieChart) {
    pieChart.dispose()
    pieChart = null
  }
  if (trendChart) {
    trendChart.dispose()
    trendChart = null
  }
  if (deviceTrendChart) {
    deviceTrendChart.dispose()
    deviceTrendChart = null
  }
  if (waterQualityChart) {
    waterQualityChart.dispose()
    waterQualityChart = null
  }
  chartsInitialized.value = false
}

onMounted(async () => {
  // 先加载设备数据
  await loadDeviceGeoJSON()
  
  // 确保先销毁旧图表，再初始化新图表
  disposeAllCharts()
  initAllCharts()
  
  timeUpdateTimer = setInterval(() => {
    updateCurrentTime()
  }, 1000)
  
  deviceUpdateTimer = setInterval(() => {
    updateDeviceListTime()
  }, 60000)
  
  window.addEventListener('resize', () => {
    // 天地图自动处理resize，无需手动调用
    pieChart?.resize()
    trendChart?.resize()
    deviceTrendChart?.resize()
    waterQualityChart?.resize()
  })
})

onUnmounted(() => {
  if (timeUpdateTimer) clearInterval(timeUpdateTimer)
  if (deviceUpdateTimer) clearInterval(deviceUpdateTimer)
  disposeAllCharts()
})
</script>

<style lang="scss" scoped>
// ==================== 基础样式 ====================
.device-management {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
  padding: 12px 16px;
  background: linear-gradient(135deg, #0a1929 0%, #0d2339 100%);
}

// ==================== 玻璃拟态卡片 ====================
.glass-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

// ==================== 页面头部 ====================
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  flex-shrink: 0;
  
  .header-stats {
    display: flex;
    gap: 32px;
    
    .stat-item {
      display: flex;
      flex-direction: column;
      position: relative;
      cursor: pointer;
      transition: all 0.3s ease;
      padding: 4px 12px;
      border-radius: 8px;
      
      &:hover {
        background: rgba(255, 255, 255, 0.05);
        transform: translateY(-1px);
      }
      
      .stat-value { 
        font-size: 28px; 
        font-weight: 700; 
        color: #fff;
        background: linear-gradient(135deg, #fff 0%, #a0c4ff 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
      }
      
      .stat-label { 
        font-size: 12px; 
        color: #909399;
        margin-top: 2px;
      }
      
      &.online .stat-value { 
        background: linear-gradient(135deg, #00B42A 0%, #4ade80 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
      }
      
      &.warning .stat-value { 
        background: linear-gradient(135deg, #FF7D00 0%, #fbbf24 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
      }
      
      &.danger .stat-value { 
        background: linear-gradient(135deg, #F53F3F 0%, #f87171 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
      }
      
      .drill-icon {
        position: absolute;
        right: -4px;
        top: 50%;
        transform: translateY(-50%);
        font-size: 12px;
        color: #909399;
        opacity: 0;
        transition: opacity 0.3s ease;
      }
      
      &:hover .drill-icon {
        opacity: 1;
      }
    }
  }
  
  .header-actions {
    display: flex;
    gap: 8px;
    
    .el-button {
      padding: 8px 16px;
      font-size: 13px;
    }
  }
}

// ==================== 主体布局 ====================
.device-body {
  flex: 1;
  display: grid;
  grid-template-columns: 380px 1fr 360px;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
}

.left-panel, .right-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
}

.center-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

// ==================== 面板卡片 ====================
.panel-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height { 
    height: 100%; 
  }
  
  &.map-panel {
    flex: 1;
    min-height: 320px;
    height: 320px;
  }

  &.trend-panel {
    min-height: 260px;
    height: 260px;
  }

  &.alert-panel {
    flex: 1;
    min-height: 280px;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
    flex-shrink: 0;

    .title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      display: flex;
      align-items: center;
      gap: 6px;

      .el-icon {
        font-size: 16px;
        color: #165DFF;
      }
    }
  }

  .card-body {
    flex: 1;
    padding: 12px 16px; 
    overflow: hidden;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
}

// ==================== GIS地图样式 ====================
.layer-controls {
  display: flex;
  gap: 16px;
  
  :deep(.el-checkbox__label) {
    padding-left: 6px;
  }
  
  .layer-tag {
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 4px;
    font-weight: 500;
    
    &.air {
      background: rgba(22, 93, 255, 0.2);
      color: #165DFF;
    }
    
    &.water {
      background: rgba(0, 180, 42, 0.2);
      color: #00B42A;
    }
    
    &.shore {
      background: rgba(255, 125, 0, 0.2);
      color: #FF7D00;
    }
  }
}

.map-container {
  width: 100%;
  height: 220px;
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.2);
}

.map-legend {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  justify-content: center;
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #c0c4cc;
    
    .legend-marker {
      width: 10px;
      height: 10px;
      border-radius: 50%;
    }
    
    .online { background: #00B42A; }
    .offline { background: #FF7D00; }
    .fault { background: #F53F3F; }
  }
}

.base-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  flex-wrap: wrap;
  
  .selector-label {
    font-size: 12px;
    color: #909399;
    white-space: nowrap;
  }
  
  .base-tag {
    cursor: pointer;
    transition: all 0.3s ease;
    min-width: 72px;
    text-align: center;
    justify-content: center;
    
    &:hover {
      transform: translateY(-1px);
    }
  }
}

// ==================== 环形图样式 ====================
.chart-filters {
  display: flex;
  gap: 8px;
}

.pie-chart {
  width: 100%;
  height: 160px;
}

.pie-stats {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);

  .pie-stat-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 4px 0;
    font-size: 12px;
    
    .stat-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
    }
    
    .stat-name {
      color: #c0c4cc;
      width: 50px;
    }
    
    .stat-value {
      color: #fff;
      font-weight: 500;
      width: 45px;
    }
    
    .stat-percent {
      color: #165DFF;
      font-weight: 600;
      width: 40px;
    }
    
    .stat-rate {
      font-size: 11px;
      padding: 2px 6px;
      border-radius: 4px;
      
      &.good {
        background: rgba(0, 180, 42, 0.15);
        color: #00B42A;
      }
      
      &.warning {
        background: rgba(255, 125, 0, 0.15);
        color: #FF7D00;
      }
      
      &.danger {
        background: rgba(245, 63, 63, 0.15);
        color: #F53F3F;
      }
    }
  }
}

// ==================== 设备列表样式 ====================
.header-controls {
  display: flex;
  align-items: center;
}

.quick-filters {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(0, 0, 0, 0.15);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  
  .quick-filter-label {
    font-size: 12px;
    color: #909399;
  }
  
  .quick-filter-tag {
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-1px);
    }
  }
}

.batch-actions-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: rgba(22, 93, 255, 0.08);
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 10px;
  margin-bottom: 12px;
  
  .batch-info {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .selected-count {
      font-size: 13px;
      color: #c0c4cc;
      
      strong {
        color: #165DFF;
        font-weight: 600;
      }
    }
  }
  
  .batch-buttons {
    display: flex;
    gap: 8px;
  }
}

.table-container {
  flex: 1;
  overflow: auto;
}

.device-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
  font-size: 13px;
  
  thead {
    tr {
      background: rgba(0, 0, 0, 0.3);
      
      th {
        padding: 12px 8px;
        text-align: left;
        font-weight: 600;
        color: #fff;
        font-size: 12px;
        border-bottom: 2px solid rgba(22, 93, 255, 0.3);
        white-space: nowrap;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        
        &.checkbox-col { width: 40px; text-align: center; }
        &.device-id-col { width: 100px; }
        &.device-name-col { width: 130px; }
        &.device-type-col { width: 85px; }
        &.dimension-col { width: 85px; }
        &.location-col { width: 140px; }
        &.status-col { width: 75px; }
        &.update-col { width: 130px; }
        &.action-col { width: 90px; text-align: center; }
      }
    }
  }
  
  tbody {
    tr {
      transition: all 0.2s ease;
      cursor: pointer;
      
      &.even-row {
        background: rgba(22, 93, 255, 0.03);
      }
      
      &.odd-row {
        background: transparent;
      }
      
      &.selected-row {
        background: rgba(22, 93, 255, 0.15) !important;
        border-left: 3px solid #165DFF;
      }
      
      &.hover-row,
      &:hover {
        background: rgba(22, 93, 255, 0.1) !important;
      }
      
      td {
        padding: 10px 8px;
        border-bottom: 1px solid rgba(255, 255, 255, 0.04);
        vertical-align: middle;
        
        &.checkbox-col { text-align: center; }
        &.action-col { text-align: center; }
      }
    }
  }
}

.device-id-text {
  font-weight: 600;
  color: #fff;
  font-family: 'Courier New', monospace;
  font-size: 11px;
}

.device-name-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .device-icon {
    font-size: 16px;
    
    &.air { color: #165DFF; }
    &.water { color: #00B42A; }
    &.shore { color: #FF7D00; }
  }
  
  .device-name-text {
    font-weight: 500;
    color: #fff;
    font-size: 13px;
  }
}

.device-type-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
  
  &.无人机 {
    background: rgba(22, 93, 255, 0.15);
    color: #165DFF;
    border: 1px solid rgba(22, 93, 255, 0.25);
  }
  
  &.无人船 {
    background: rgba(0, 180, 42, 0.15);
    color: #00B42A;
    border: 1px solid rgba(0, 180, 42, 0.25);
  }
  
  &.摄像头 {
    background: rgba(255, 125, 0, 0.15);
    color: #FF7D00;
    border: 1px solid rgba(255, 125, 0, 0.25);
  }
  
  &.传感器 {
    background: rgba(245, 63, 63, 0.15);
    color: #F53F3F;
    border: 1px solid rgba(245, 63, 63, 0.25);
  }
}

.dimension-wrapper {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #c0c4cc;
  font-size: 12px;
  
  .el-icon {
    font-size: 14px;
    
    &.air { color: #165DFF; }
    &.water { color: #00B42A; }
    &.shore { color: #FF7D00; }
  }
}

.location-text {
  color: #fff;
  font-weight: 400;
  font-size: 12px;
}

.status-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  
  &.online {
    background: rgba(0, 180, 42, 0.15);
    color: #00B42A;
    border: 1px solid rgba(0, 180, 42, 0.3);
  }
  
  &.offline {
    background: rgba(255, 125, 0, 0.15);
    color: #FF7D00;
    border: 1px solid rgba(255, 125, 0, 0.3);
  }
  
  &.fault {
    background: rgba(245, 63, 63, 0.15);
    color: #F53F3F;
    border: 1px solid rgba(245, 63, 63, 0.3);
  }
}

.update-text {
  color: #909399;
  font-size: 11px;
}

.action-dropdown {
  position: relative;
  display: inline-block;
  
  .detail-btn {
    background: #165DFF;
    border-color: #165DFF;
    color: #fff;
    font-size: 11px;
    padding: 5px 12px;
    
    &:hover {
      background: #4080FF;
      border-color: #4080FF;
    }
  }
  
  .action-menu {
    position: absolute;
    top: 0;
    left: 100%;
    margin-left: 4px;
    display: flex;
    gap: 4px;
    background: rgba(13, 35, 57, 0.98);
    padding: 4px;
    border-radius: 6px;
    border: 1px solid rgba(22, 93, 255, 0.3);
    backdrop-filter: blur(10px);
    z-index: 100;
    white-space: nowrap;
    
    .el-button {
      font-size: 10px;
      padding: 4px 8px;
    }
  }
}

// ==================== 状态趋势图样式 ====================
.trend-filters {
  display: flex;
  gap: 6px;
}

.trend-chart {
  width: 100%;
  height: 140px;
}

.trend-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  
  .trend-stat {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    
    .stat-label {
      font-size: 11px;
      color: #909399;
    }
    
    .stat-value {
      font-size: 18px;
      font-weight: 700;
      
      &.good { color: #00B42A; }
      &.warning { color: #FF7D00; }
      &.danger { color: #F53F3F; }
    }
  }
}

// ==================== 实时预警样式 ====================
.alert-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;  // 防止被压缩
}

.alert-badge {
  margin-left: 8px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex: 1;  // 占据剩余空间
  overflow-y: auto;  // 启用垂直滚动
  padding-right: 4px;  // 为滚动条留出空间
  min-height: 0;  // 允许缩小
  
  /* 自定义滚动条样式 */
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-track {
    background: rgba(255, 255, 255, 0.05);
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: rgba(22, 93, 255, 0.3);
    border-radius: 3px;
    
    &:hover {
      background: rgba(22, 93, 255, 0.5);
    }
  }
}

.glass-alert {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  padding: 12px;
  display: flex;
  gap: 10px;
  transition: all 0.3s ease;
  flex-shrink: 0;  // 防止被压缩
  
  &:hover {
    background: rgba(255, 255, 255, 0.05);
    transform: translateX(4px);
  }
  
  &.danger {
    border-left: 3px solid #F53F3F;
  }
  
  &.warning {
    border-left: 3px solid #FF7D00;
  }
  
  &.info {
    border-left: 3px solid #165DFF;
  }
  
  &.selected {
    background: rgba(22, 93, 255, 0.1);
  }
  
  .alert-checkbox {
    margin-top: 2px;
  }
  
  .alert-icon-wrapper {
    width: 36px;
    height: 36px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    
    &.danger {
      background: rgba(245, 63, 63, 0.15);
      color: #F53F3F;
    }
    
    &.warning {
      background: rgba(255, 125, 0, 0.15);
      color: #FF7D00;
    }
    
    &.info {
      background: rgba(22, 93, 255, 0.15);
      color: #165DFF;
    }
    
    .el-icon {
      font-size: 18px;
    }
  }
  
  .alert-content {
    flex: 1;
    min-width: 0;
    
    .alert-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 4px;
      
      .alert-title {
        font-size: 13px;
        font-weight: 600;
        color: #fff;
      }
      
      .alert-status {
        font-size: 10px;
      }
    }
    
    .alert-desc {
      font-size: 12px;
      color: #c0c4cc;
      margin-bottom: 6px;
      line-height: 1.4;
    }
    
    .alert-impact {
      display: flex;
      align-items: flex-start;
      gap: 6px;
      padding: 6px 10px;
      background: rgba(255, 125, 0, 0.08);
      border-radius: 6px;
      margin-bottom: 8px;
      
      .el-icon {
        color: #FF7D00;
        font-size: 14px;
        margin-top: 1px;
        flex-shrink: 0;
      }
      
      span {
        font-size: 11px;
        color: #FF7D00;
        line-height: 1.4;
      }
    }
    
    .alert-progress-section {
      margin-bottom: 8px;
      
      .progress-steps {
        display: flex;
        align-items: center;
        
        .step {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
          
          .step-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background: rgba(255, 255, 255, 0.1);
            transition: all 0.3s ease;
          }
          
          .step-label {
            font-size: 9px;
            color: #909399;
          }
          
          &.active .step-dot {
            background: #165DFF;
            box-shadow: 0 0 8px rgba(22, 93, 255, 0.5);
          }
          
          &.completed .step-dot {
            background: #00B42A;
          }
        }
        
        .step-line {
          flex: 1;
          height: 2px;
          background: rgba(255, 255, 255, 0.1);
          margin: 0 4px;
          margin-bottom: 14px;
          
          &.completed {
            background: #00B42A;
          }
        }
      }
    }
    
    .alert-footer {
      display: flex;
      gap: 16px;
      
      .alert-time, .alert-device {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 11px;
        color: #909399;
        
        .el-icon {
          font-size: 12px;
        }
      }
      
      .alert-device {
        cursor: pointer;
        color: #165DFF;
        
        &:hover {
          text-decoration: underline;
        }
      }
    }
  }
  
  .alert-actions-menu {
    display: flex;
    align-items: center;
  }
}

// ==================== 悬浮卡片样式 ====================
.device-info-card {
  position: fixed;
  width: 320px;
  z-index: 1000;
  background: rgba(13, 35, 57, 0.98);
  border: 1px solid rgba(22, 93, 255, 0.3);
  border-radius: 12px;
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4), 0 0 20px rgba(22, 93, 255, 0.1);
  animation: cardFadeIn 0.2s ease;

  @keyframes cardFadeIn {
    from {
      opacity: 0;
      transform: translateY(-10px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 14px 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
    background: linear-gradient(135deg, rgba(22, 93, 255, 0.1) 0%, rgba(22, 93, 255, 0.05) 100%);
    
    .device-title {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .device-icon {
        font-size: 18px;
        
        &.air { color: #165DFF; }
        &.water { color: #00B42A; }
        &.shore { color: #FF7D00; }
      }
      
      span {
        font-weight: 600;
        color: #fff;
        font-size: 14px;
      }
    }
  }
  
  .card-body {
    padding: 14px 16px;
    
    .info-section {
      margin-bottom: 14px;
      
      .info-item {
        display: flex;
        justify-content: space-between;
        padding: 5px 0;
        border-bottom: 1px solid rgba(255, 255, 255, 0.04);
        
        &:last-child {
          border-bottom: none;
        }
        
        .info-label {
          font-size: 12px;
          color: #909399;
        }
        
        .info-value {
          font-size: 12px;
          color: #fff;
          font-weight: 500;
        }
      }
    }
    
    .farming-section,
    .alert-section,
    .maintenance-section {
      margin-bottom: 14px;
      
      h4 {
        font-size: 12px;
        color: #165DFF;
        margin-bottom: 8px;
        font-weight: 600;
      }
      
      .farming-stats {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 6px;
        
        .farming-stat {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 8px;
          background: rgba(22, 93, 255, 0.08);
          border-radius: 6px;
          border: 1px solid rgba(22, 93, 255, 0.15);
          
          .stat-label {
            font-size: 10px;
            color: #909399;
            margin-bottom: 2px;
          }
          
          .stat-value {
            font-size: 13px;
            font-weight: 600;
            color: #165DFF;
          }
        }
      }
      
      .alert-list-mini,
      .maintenance-list-mini {
        display: flex;
        flex-direction: column;
        gap: 4px;
        
        .alert-item-mini,
        .maintenance-item-mini {
          display: flex;
          gap: 8px;
          padding: 5px 8px;
          background: rgba(0, 0, 0, 0.15);
          border-radius: 4px;
          font-size: 11px;
          
          .alert-time,
          .maintenance-time {
            color: #909399;
            white-space: nowrap;
          }
          
          .alert-title,
          .maintenance-title {
            color: #c0c4cc;
          }
          
          &.warning {
            border-left: 2px solid #FF7D00;
          }
          
          &.danger {
            border-left: 2px solid #F53F3F;
          }
          
          &.info {
            border-left: 2px solid #165DFF;
          }
        }
      }
    }
  }
}

.pie-detail-card {
  position: fixed;
  width: 260px;
  z-index: 1000;
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 14px 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
    
    .title {
      font-weight: 600;
      color: #fff;
      font-size: 14px;
    }
    
    .close-icon {
      cursor: pointer;
      color: #909399;
      
      &:hover {
        color: #fff;
      }
    }
  }
  
  .card-body {
    padding: 14px 16px;
    
    .detail-stats {
      margin-bottom: 14px;
      
      .detail-stat {
        display: flex;
        justify-content: space-between;
        padding: 6px 0;
        border-bottom: 1px solid rgba(255, 255, 255, 0.04);
        
        &:last-child {
          border-bottom: none;
        }
        
        .stat-label {
          font-size: 12px;
          color: #909399;
        }
        
        .stat-value {
          font-size: 12px;
          color: #fff;
          font-weight: 600;
          
          &.good { color: #00B42A; }
          &.warning { color: #FF7D00; }
          &.danger { color: #F53F3F; }
        }
      }
    }
    
    .detail-actions {
      display: flex;
      justify-content: center;
    }
  }
}

// ==================== 对话框样式 ====================
:deep(.detail-dialog), :deep(.dispatch-dialog) {
  .el-dialog {
    background: rgba(13, 35, 57, 0.98);
    border: 1px solid rgba(22, 93, 255, 0.2);
    border-radius: 16px;
    
    .el-dialog__header {
      border-bottom: 1px solid rgba(255, 255, 255, 0.06);
      padding: 20px 24px;
      
      .el-dialog__title {
        color: #fff;
        font-weight: 600;
      }
    }
    
    .el-dialog__body {
      padding: 24px;
      color: #c0c4cc;
    }
    
    .el-dialog__footer {
      border-top: 1px solid rgba(255, 255, 255, 0.06);
      padding: 16px 24px;
    }
  }
}

.dispatch-form {
  .recommend-alert {
    margin-bottom: 20px;
    
    .recommend-info {
      display: flex;
      gap: 16px;
      margin-top: 8px;
      font-size: 12px;
    }
  }
}

.add-device-form {
  padding: 10px 0;
  
  :deep(.el-form-item__label) {
    color: #c0c4cc;
  }
  
  :deep(.el-input__inner) {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(64, 158, 255, 0.2);
    color: #e0e0e0;
    
    &::placeholder {
      color: #606266;
    }
    
    &:focus {
      border-color: #165DFF;
    }
  }
  
  :deep(.el-select .el-input__inner) {
    background: rgba(255, 255, 255, 0.05);
  }
  
  :deep(.el-textarea__inner) {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(64, 158, 255, 0.2);
    color: #e0e0e0;
    
    &::placeholder {
      color: #606266;
    }
  }
}

.batch-dispatch-form,
.batch-maintain-form {
  padding: 10px 0;
  
  .selected-info-alert {
    margin-bottom: 20px;
    background: rgba(22, 93, 255, 0.1);
    border-color: rgba(22, 93, 255, 0.3);
    
    :deep(.el-alert__title) {
      color: #165DFF;
    }
  }
  
  :deep(.el-form-item__label) {
    color: #c0c4cc;
  }
  
  :deep(.el-input__inner) {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(64, 158, 255, 0.2);
    color: #e0e0e0;
    
    &::placeholder {
      color: #606266;
    }
    
    &:focus {
      border-color: #165DFF;
    }
  }
  
  :deep(.el-select .el-input__inner) {
    background: rgba(255, 255, 255, 0.05);
  }
  
  :deep(.el-textarea__inner) {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(64, 158, 255, 0.2);
    color: #e0e0e0;
    
    &::placeholder {
      color: #606266;
    }
  }
  
  :deep(.el-radio-button__inner) {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(64, 158, 255, 0.2);
    color: #c0c4cc;
    
    &:hover {
      color: #165DFF;
    }
  }
  
  :deep(.el-radio-button__orig-radio:checked + .el-radio-button__inner) {
    background: #165DFF;
    border-color: #165DFF;
    color: #fff;
  }
}

// ==================== 详情页样式 ====================
.device-detail {
  .detail-header-info {
    background: rgba(22, 93, 255, 0.08);
    border: 1px solid rgba(22, 93, 255, 0.2);
    border-radius: 8px;
    padding: 16px 20px;
    margin-bottom: 20px;
    
    .header-row {
      display: flex;
      align-items: center;
      gap: 24px;
      margin-bottom: 12px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .label {
        color: #909399;
        font-size: 13px;
        min-width: 70px;
      }
      
      .value {
        color: #e0e0e0;
        font-size: 14px;
        font-weight: 500;
        
        &.highlight {
          color: #165DFF;
          font-weight: 600;
        }
      }
    }
    
    .time-info {
      padding-top: 12px;
      border-top: 1px solid rgba(255, 255, 255, 0.06);
    }
  }
  
  .detail-tabs {
    :deep(.el-tabs__nav-wrap::after) {
      background: rgba(255, 255, 255, 0.06);
    }
    
    :deep(.el-tabs__item) {
      color: #909399;
      
      &.is-active {
        color: #165DFF;
      }
    }
    
    :deep(.el-tabs__active-bar) {
      background: #165DFF;
    }
  }
}

.lifecycle-timeline, .maintenance-timeline {
  margin-bottom: 20px;
}

.lifecycle-item, .maintenance-item {
  .lifecycle-title, .maintenance-title {
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 4px;
  }
  
  .lifecycle-desc, .maintenance-desc {
    font-size: 13px;
    color: #c0c4cc;
    margin-bottom: 4px;
  }
  
  .lifecycle-operator, .maintenance-operator {
    font-size: 12px;
    color: #909399;
  }
}

.lifecycle-actions {
  display: flex;
  justify-content: center;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.farming-data {
  h4 {
    color: #fff;
    margin-bottom: 16px;
    font-size: 16px;
  }
  
  .water-quality-chart {
    height: 250px;
    width: 100%;
    margin-bottom: 20px;
  }
  
  .farming-stats {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    
    .stat-item {
      display: flex;
      flex-direction: column;
      padding: 16px;
      background: rgba(22, 93, 255, 0.08);
      border-radius: 10px;
      border: 1px solid rgba(22, 93, 255, 0.15);
      
      .stat-label {
        font-size: 12px;
        color: #909399;
        margin-bottom: 6px;
      }
      
      .stat-value {
        font-size: 20px;
        font-weight: 600;
        color: #165DFF;
      }
    }
  }
}

.device-trend-chart {
  height: 300px;
  width: 100%;
}

.maintenance-plan-form {
  padding: 0;
}

// ==================== 响应式设计 ====================
@media (max-width: 1600px) {
  .device-body {
    grid-template-columns: 340px 1fr 320px;
  }
}

@media (max-width: 1400px) {
  .device-body {
    grid-template-columns: 300px 1fr 300px;
  }
  
  .header-stats {
    gap: 32px;
  }
}

@media (max-width: 1200px) {
  .device-body {
    grid-template-columns: 1fr;
    grid-template-rows: auto auto auto;
  }
  
  .left-panel, .right-panel {
    flex-direction: row;
    
    .panel-card {
      flex: 1;
    }
  }
  
  .center-panel {
    grid-row: 1;
  }
}

@media (max-width: 768px) {
  .device-management {
    padding: 12px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 16px;
    
    .header-stats {
      gap: 24px;
    }
  }
  
  .device-body {
    grid-template-columns: 1fr;
  }
  
  .left-panel, .right-panel {
    flex-direction: column;
  }
}
.tianditu-map {
  width: 100%;
  height: 100%;
  min-height: 400px;
}

.map-container {
  width: 100%;
  height: 400px; /* 确保有固定高度 */
  position: relative;
}
</style>