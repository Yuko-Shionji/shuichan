<template>
  <div class="law-enforcement-container">
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="refreshData">
          <Refresh />
          刷新数据
        </el-button>
        <el-button type="primary" @click="openCreateTaskDialog">
          <Plus />
          创建任务
        </el-button>
      </div>
    </div>
    
    <div class="content-section">
      <el-tabs v-model="activeTab" type="border-card" class="main-tabs">
        <!-- 指挥中心 -->
        <el-tab-pane label="指挥中心" name="command-center">
          <div class="command-center-container">
            <div class="left-panel">
              <el-card class="stats-card">
                <template #header>
                  <div class="card-header">
                    <span>实时统计</span>
                  </div>
                </template>
                <div class="stats-content">
                  <div class="stat-item">
                    <div class="stat-label">待处理任务</div>
                    <div class="stat-value">{{ pendingTasks }}</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">处理中任务</div>
                    <div class="stat-value">{{ processingTasks }}</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">已完成任务</div>
                    <div class="stat-value">{{ completedTasks }}</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">可用执法人员</div>
                    <div class="stat-value">{{ availablePersonnel }}</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">可用车辆</div>
                    <div class="stat-value">{{ availableVehicles }}</div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-label">可用装备</div>
                    <div class="stat-value">{{ availableEquipment }}</div>
                  </div>
                </div>
              </el-card>
              
              <el-card class="resource-list-card">
                <template #header>
                  <div class="card-header">
                    <span>资源列表</span>
                    <el-select v-model="resourceType" size="small" style="width: 120px; margin-left: 10px;">
                      <el-option label="执法人员" value="personnel" />
                      <el-option label="车辆" value="vehicles" />
                      <el-option label="装备" value="equipment" />
                    </el-select>
                  </div>
                </template>
                <div class="resource-list">
                  <el-scrollbar height="300px">
                    <div v-if="resourceType === 'personnel'" class="resource-items">
                      <div v-for="person in personnelList" :key="person.id" class="resource-item">
                        <div class="resource-avatar">{{ person.name.charAt(0) }}</div>
                        <div class="resource-info">
                          <div class="resource-name">{{ person.name }}</div>
                          <div class="resource-status">
                            <el-tag :type="person.status === 'available' ? 'success' : 'warning'">{{ person.status === 'available' ? '可用' : '忙碌' }}</el-tag>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div v-else-if="resourceType === 'vehicles'" class="resource-items">
                      <div v-for="vehicle in vehicleList" :key="vehicle.id" class="resource-item">
                        <div class="resource-avatar">车</div>
                        <div class="resource-info">
                          <div class="resource-name">{{ vehicle.licensePlate }}</div>
                          <div class="resource-status">
                            <el-tag :type="vehicle.status === 'available' ? 'success' : 'warning'">{{ vehicle.status === 'available' ? '可用' : '使用中' }}</el-tag>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div v-else-if="resourceType === 'equipment'" class="resource-items">
                      <div v-for="equipment in equipmentList" :key="equipment.id" class="resource-item">
                        <div class="resource-avatar">装</div>
                        <div class="resource-info">
                          <div class="resource-name">{{ equipment.name }}</div>
                          <div class="resource-status">
                            <el-tag :type="equipment.status === 'available' ? 'success' : 'warning'">{{ equipment.status === 'available' ? '可用' : '使用中' }}</el-tag>
                          </div>
                        </div>
                      </div>
                    </div>
                  </el-scrollbar>
                </div>
              </el-card>
            </div>
            
            <div class="right-panel">
              <el-card class="map-card">
                <template #header>
                  <div class="card-header">
                    <span>GIS地图</span>
                  </div>
                </template>
                <div class="map-container">
                  <div class="map-placeholder">
                    <MapLocation />
                    <p>GIS地图加载中...</p>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 资源管理 -->
        <el-tab-pane label="资源管理" name="resource-management">
          <div class="resource-management-container">
            <el-card class="resource-card">
              <template #header>
                <div class="card-header">
                  <span>执法人员管理</span>
                  <el-button type="primary" size="small" @click="openAddPersonnelDialog">
                    <Plus />
                    添加人员
                  </el-button>
                </div>
              </template>
              <div class="table-container">
                <el-table :data="personnelList" stripe style="width: 100%">
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="name" label="姓名" width="120" />
                  <el-table-column prop="badgeNumber" label="执法编号" width="150" />
                  <el-table-column prop="phone" label="联系电话" width="150" />
                  <el-table-column prop="department" label="所属部门" width="150" />
                  <el-table-column prop="position" label="职位" width="120" />
                  <el-table-column prop="status" label="状态" width="120">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'available' ? 'success' : 'warning'">{{ scope.row.status === 'available' ? '可用' : '忙碌' }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="lastPosition" label="最后位置" width="200" />
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" size="small" @click="viewPersonnelDetail(scope.row)">查看</el-button>
                      <el-button type="warning" size="small" @click="editPersonnel(scope.row)">编辑</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-card>
            
            <el-card class="resource-card">
              <template #header>
                <div class="card-header">
                  <span>车辆管理</span>
                  <el-button type="primary" size="small" @click="openAddVehicleDialog">
                    <Plus />
                    添加车辆
                  </el-button>
                </div>
              </template>
              <div class="table-container">
                <el-table :data="vehicleList" stripe style="width: 100%">
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="licensePlate" label="车牌号" width="150" />
                  <el-table-column prop="vehicleType" label="车辆类型" width="120" />
                  <el-table-column prop="brand" label="品牌型号" width="150" />
                  <el-table-column prop="driverName" label="驾驶员" width="120" />
                  <el-table-column prop="phone" label="联系电话" width="150" />
                  <el-table-column prop="status" label="状态" width="120">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'available' ? 'success' : 'warning'">{{ scope.row.status === 'available' ? '可用' : '使用中' }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="currentLocation" label="当前位置" width="200" />
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" size="small" @click="viewVehicleDetail(scope.row)">查看</el-button>
                      <el-button type="warning" size="small" @click="editVehicle(scope.row)">编辑</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-card>
            
            <el-card class="resource-card">
              <template #header>
                <div class="card-header">
                  <span>装备管理</span>
                  <el-button type="primary" size="small" @click="openAddEquipmentDialog">
                    <Plus />
                    添加装备
                  </el-button>
                </div>
              </template>
              <div class="table-container">
                <el-table :data="equipmentList" stripe style="width: 100%">
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="name" label="装备名称" width="150" />
                  <el-table-column prop="type" label="装备类型" width="120" />
                  <el-table-column prop="model" label="型号规格" width="150" />
                  <el-table-column prop="quantity" label="数量" width="100" />
                  <el-table-column prop="location" label="存放位置" width="200" />
                  <el-table-column prop="status" label="状态" width="120">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'available' ? 'success' : 'warning'">{{ scope.row.status === 'available' ? '可用' : '使用中' }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="lastMaintenance" label="最后维护日期" width="150" />
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" size="small" @click="viewEquipmentDetail(scope.row)">查看</el-button>
                      <el-button type="warning" size="small" @click="editEquipment(scope.row)">编辑</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
        
        <!-- 任务调度 -->
        <el-tab-pane label="任务调度" name="task-dispatch">
          <div class="task-dispatch-container">
            <div class="task-list-section">
              <el-card class="task-card">
                <template #header>
                  <div class="card-header">
                    <span>任务列表</span>
                    <el-select v-model="taskStatusFilter" size="small" style="width: 120px; margin-left: 10px;">
                      <el-option label="全部" value="all" />
                      <el-option label="待处理" value="pending" />
                      <el-option label="处理中" value="processing" />
                      <el-option label="已完成" value="completed" />
                    </el-select>
                  </div>
                </template>
                <div class="table-container">
                  <el-table :data="filteredTasks" stripe style="width: 100%">
                    <el-table-column prop="id" label="任务ID" width="120" />
                    <el-table-column prop="eventName" label="事件名称" width="200" />
                    <el-table-column prop="eventType" label="事件类型" width="120" />
                    <el-table-column prop="priority" label="优先级" width="100">
                      <template #default="scope">
                        <el-tag :type="getPriorityColor(scope.row.priority)">{{ scope.row.priority }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="location" label="事件位置" width="200" />
                    <el-table-column prop="createdTime" label="创建时间" width="180" />
                    <el-table-column prop="status" label="状态" width="120">
                      <template #default="scope">
                        <el-tag :type="getStatusColor(scope.row.status)">{{ scope.row.status === 'pending' ? '待处理' : scope.row.status === 'processing' ? '处理中' : '已完成' }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="180" fixed="right">
                      <template #default="scope">
                        <el-button type="primary" size="small" @click="viewTaskDetail(scope.row)">查看</el-button>
                        <el-button v-if="scope.row.status === 'pending'" type="success" size="small" @click="dispatchTask(scope.row)">调度</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </el-card>
            </div>
            
            <div class="task-detail-section" v-if="selectedTask">
              <el-card class="task-detail-card">
                <template #header>
                  <div class="card-header">
                    <span>任务详情</span>
                  </div>
                </template>
                <div class="task-detail-content">
                  <div class="detail-section">
                    <h4>基本信息</h4>
                    <el-descriptions border :column="2" class="detail-descriptions">
                      <el-descriptions-item label="任务ID">{{ selectedTask.id }}</el-descriptions-item>
                      <el-descriptions-item label="事件名称">{{ selectedTask.eventName }}</el-descriptions-item>
                      <el-descriptions-item label="事件类型">{{ selectedTask.eventType }}</el-descriptions-item>
                      <el-descriptions-item label="优先级">
                        <el-tag :type="getPriorityColor(selectedTask.priority)">{{ selectedTask.priority }}</el-tag>
                      </el-descriptions-item>
                      <el-descriptions-item label="事件位置">{{ selectedTask.location }}</el-descriptions-item>
                      <el-descriptions-item label="创建时间">{{ selectedTask.createdTime }}</el-descriptions-item>
                      <el-descriptions-item label="状态">
                        <el-tag :type="getStatusColor(selectedTask.status)">{{ selectedTask.status === 'pending' ? '待处理' : selectedTask.status === 'processing' ? '处理中' : '已完成' }}</el-tag>
                      </el-descriptions-item>
                    </el-descriptions>
                  </div>
                  
                  <div class="detail-section">
                    <h4>事件描述</h4>
                    <p class="event-description">{{ selectedTask.description }}</p>
                  </div>
                  
                  <div class="detail-section" v-if="selectedTask.status === 'pending'">
                    <h4>调度操作</h4>
                    <div class="dispatch-options">
                      <el-radio-group v-model="dispatchMode" class="dispatch-mode">
                        <el-radio label="auto">自动调度</el-radio>
                        <el-radio label="manual">手动调度</el-radio>
                      </el-radio-group>
                      
                      <div v-if="dispatchMode === 'auto'" class="auto-dispatch">
                        <el-button type="primary" @click="autoDispatchTask">自动分配资源</el-button>
                      </div>
                      
                      <div v-else-if="dispatchMode === 'manual'" class="manual-dispatch">
                        <div class="resource-select">
                          <el-select v-model="selectedPersonnelIds" multiple placeholder="选择执法人员" style="width: 100%; margin-bottom: 10px;">
                            <el-option v-for="person in availablePersonnelList" :key="person.id" :label="person.name" :value="person.id" />
                          </el-select>
                          <el-select v-model="selectedVehicleIds" multiple placeholder="选择车辆" style="width: 100%; margin-bottom: 10px;">
                            <el-option v-for="vehicle in availableVehicleList" :key="vehicle.id" :label="vehicle.licensePlate" :value="vehicle.id" />
                          </el-select>
                          <el-select v-model="selectedEquipmentIds" multiple placeholder="选择装备" style="width: 100%; margin-bottom: 10px;">
                            <el-option v-for="equipment in availableEquipmentList" :key="equipment.id" :label="equipment.name" :value="equipment.id" />
                          </el-select>
                        </div>
                        <el-button type="primary" @click="manualDispatchTask">确认分配</el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 任务跟踪 -->
        <el-tab-pane label="任务跟踪" name="task-tracking">
          <div class="task-tracking-container">
            <el-card class="tracking-card">
              <template #header>
                <div class="card-header">
                  <span>任务跟踪</span>
                  <el-input v-model="taskSearch" placeholder="搜索任务ID或事件名称" size="small" style="width: 300px; margin-left: 10px;">
                    <template #append>
                      <el-button @click="searchTasks"><Search /></el-button>
                    </template>
                  </el-input>
                </div>
              </template>
              <div class="tracking-content">
                <el-table :data="trackingTasks" stripe style="width: 100%">
                  <el-table-column prop="id" label="任务ID" width="120" />
                  <el-table-column prop="eventName" label="事件名称" width="200" />
                  <el-table-column prop="eventType" label="事件类型" width="120" />
                  <el-table-column prop="assignedPersonnel" label="执法人员" width="200">
                    <template #default="scope">
                      <span>{{ scope.row.assignedPersonnel.join(', ') }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="assignedVehicles" label="车辆" width="200">
                    <template #default="scope">
                      <span>{{ scope.row.assignedVehicles.join(', ') }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="120">
                    <template #default="scope">
                      <el-tag :type="getStatusColor(scope.row.status)">{{ scope.row.status === 'pending' ? '待处理' : scope.row.status === 'processing' ? '处理中' : '已完成' }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="progress" label="进度" width="150">
                    <template #default="scope">
                      <el-progress :percentage="scope.row.progress" :color="getStatusColor(scope.row.status)" />
                    </template>
                  </el-table-column>
                  <el-table-column prop="lastUpdateTime" label="最后更新时间" width="180" />
                  <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" size="small" @click="viewTaskProgress(scope.row)">查看进度</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
        
        <!-- 数据统计 -->
        <el-tab-pane label="数据统计" name="data-statistics">
          <div class="data-statistics-container">
            <el-card class="statistics-card">
              <template #header>
                <div class="card-header">
                  <span>执法任务统计</span>
                  <el-date-picker
                    v-model="dateRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    size="small"
                    style="margin-left: 10px;"
                  />
                  <el-button type="primary" size="small" @click="refreshStatistics">刷新统计</el-button>
                </div>
              </template>
              <div class="statistics-content">
                <div class="chart-section">
                  <div class="chart-item">
                    <h4>任务完成率</h4>
                    <div class="chart-container" ref="completionRateChart"></div>
                  </div>
                  <div class="chart-item">
                    <h4>资源利用率</h4>
                    <div class="chart-container" ref="resourceUtilizationChart"></div>
                  </div>
                </div>
                <div class="chart-section">
                  <div class="chart-item full-width">
                    <h4>任务类型分布</h4>
                    <div class="chart-container full-height" ref="taskTypeChart"></div>
                  </div>
                </div>
                <div class="chart-section">
                  <div class="chart-item full-width">
                    <h4>月度任务趋势</h4>
                    <div class="chart-container full-height" ref="monthlyTrendChart"></div>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 创建任务对话框 -->
    <el-dialog v-model="createTaskDialogVisible" title="创建执法任务" width="600px">
      <el-form :model="createTaskForm" :rules="createTaskRules" ref="createTaskFormRef" label-width="100px">
        <el-form-item label="事件名称" prop="eventName">
          <el-input v-model="createTaskForm.eventName" placeholder="请输入事件名称" />
        </el-form-item>
        <el-form-item label="事件类型" prop="eventType">
          <el-select v-model="createTaskForm.eventType" placeholder="请选择事件类型">
            <el-option label="违法捕捞" value="illegalFishing" />
            <el-option label="非法养殖" value="illegalBreeding" />
            <el-option label="污染排放" value="pollution" />
            <el-option label="违规建设" value="illegalConstruction" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="createTaskForm.priority" placeholder="请选择优先级">
            <el-option label="低" value="low" />
            <el-option label="中" value="medium" />
            <el-option label="高" value="high" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="事件位置" prop="location">
          <el-input v-model="createTaskForm.location" placeholder="请输入事件位置" />
        </el-form-item>
        <el-form-item label="事件描述" prop="description">
          <el-input v-model="createTaskForm.description" type="textarea" :rows="4" placeholder="请输入事件描述" />
        </el-form-item>
        <el-form-item label="发生时间" prop="occurTime">
          <el-date-picker v-model="createTaskForm.occurTime" type="datetime" placeholder="请选择发生时间" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="createTaskDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCreateTask">创建</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 添加执法人员对话框 -->
    <el-dialog v-model="addPersonnelDialogVisible" title="添加执法人员" width="600px">
      <el-form :model="personnelForm" :rules="personnelRules" ref="personnelFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="personnelForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="执法编号" prop="badgeNumber">
          <el-input v-model="personnelForm.badgeNumber" placeholder="请输入执法编号" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="personnelForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="所属部门" prop="department">
          <el-select v-model="personnelForm.department" placeholder="请选择所属部门">
            <el-option label="执法一队" value="执法一队" />
            <el-option label="执法二队" value="执法二队" />
            <el-option label="执法三队" value="执法三队" />
            <el-option label="应急指挥中心" value="应急指挥中心" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-select v-model="personnelForm.position" placeholder="请选择职位">
            <el-option label="队长" value="队长" />
            <el-option label="副队长" value="副队长" />
            <el-option label="队员" value="队员" />
            <el-option label="专员" value="专员" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="personnelForm.status" placeholder="请选择状态">
            <el-option label="可用" value="available" />
            <el-option label="忙碌" value="busy" />
            <el-option label="请假" value="leave" />
            <el-option label="离线" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="最后位置" prop="lastPosition">
          <el-input v-model="personnelForm.lastPosition" placeholder="请输入最后位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addPersonnelDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPersonnelForm">保存</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 编辑执法人员对话框 -->
    <el-dialog v-model="editPersonnelDialogVisible" title="编辑执法人员" width="600px">
      <el-form :model="personnelForm" :rules="personnelRules" ref="personnelFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="personnelForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="执法编号" prop="badgeNumber">
          <el-input v-model="personnelForm.badgeNumber" placeholder="请输入执法编号" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="personnelForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="所属部门" prop="department">
          <el-select v-model="personnelForm.department" placeholder="请选择所属部门">
            <el-option label="执法一队" value="执法一队" />
            <el-option label="执法二队" value="执法二队" />
            <el-option label="执法三队" value="执法三队" />
            <el-option label="应急指挥中心" value="应急指挥中心" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-select v-model="personnelForm.position" placeholder="请选择职位">
            <el-option label="队长" value="队长" />
            <el-option label="副队长" value="副队长" />
            <el-option label="队员" value="队员" />
            <el-option label="专员" value="专员" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="personnelForm.status" placeholder="请选择状态">
            <el-option label="可用" value="available" />
            <el-option label="忙碌" value="busy" />
            <el-option label="请假" value="leave" />
            <el-option label="离线" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="最后位置" prop="lastPosition">
          <el-input v-model="personnelForm.lastPosition" placeholder="请输入最后位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editPersonnelDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPersonnelForm">保存</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 添加车辆对话框 -->
    <el-dialog v-model="addVehicleDialogVisible" title="添加车辆" width="600px">
      <el-form :model="vehicleForm" :rules="vehicleRules" ref="vehicleFormRef" label-width="100px">
        <el-form-item label="车牌号" prop="licensePlate">
          <el-input v-model="vehicleForm.licensePlate" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="车辆类型" prop="vehicleType">
          <el-select v-model="vehicleForm.vehicleType" placeholder="请选择车辆类型">
            <el-option label="执法船" value="执法船" />
            <el-option label="执法车" value="执法车" />
            <el-option label="无人机" value="无人机" />
            <el-option label="快艇" value="快艇" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌型号" prop="brand">
          <el-input v-model="vehicleForm.brand" placeholder="请输入品牌型号" />
        </el-form-item>
        <el-form-item label="驾驶员" prop="driverName">
          <el-select v-model="vehicleForm.driverName" placeholder="请选择驾驶员">
            <el-option v-for="person in personnelList" :key="person.id" :label="person.name" :value="person.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="vehicleForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="vehicleForm.status" placeholder="请选择状态">
            <el-option label="可用" value="available" />
            <el-option label="使用中" value="inUse" />
            <el-option label="维修中" value="maintenance" />
            <el-option label="闲置" value="idle" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前位置" prop="currentLocation">
          <el-input v-model="vehicleForm.currentLocation" placeholder="请输入当前位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addVehicleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitVehicleForm">保存</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 编辑车辆对话框 -->
    <el-dialog v-model="editVehicleDialogVisible" title="编辑车辆" width="600px">
      <el-form :model="vehicleForm" :rules="vehicleRules" ref="vehicleFormRef" label-width="100px">
        <el-form-item label="车牌号" prop="licensePlate">
          <el-input v-model="vehicleForm.licensePlate" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="车辆类型" prop="vehicleType">
          <el-select v-model="vehicleForm.vehicleType" placeholder="请选择车辆类型">
            <el-option label="执法船" value="执法船" />
            <el-option label="执法车" value="执法车" />
            <el-option label="无人机" value="无人机" />
            <el-option label="快艇" value="快艇" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌型号" prop="brand">
          <el-input v-model="vehicleForm.brand" placeholder="请输入品牌型号" />
        </el-form-item>
        <el-form-item label="驾驶员" prop="driverName">
          <el-select v-model="vehicleForm.driverName" placeholder="请选择驾驶员">
            <el-option v-for="person in personnelList" :key="person.id" :label="person.name" :value="person.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="vehicleForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="vehicleForm.status" placeholder="请选择状态">
            <el-option label="可用" value="available" />
            <el-option label="使用中" value="inUse" />
            <el-option label="维修中" value="maintenance" />
            <el-option label="闲置" value="idle" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前位置" prop="currentLocation">
          <el-input v-model="vehicleForm.currentLocation" placeholder="请输入当前位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editVehicleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitVehicleForm">保存</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 添加装备对话框 -->
    <el-dialog v-model="addEquipmentDialogVisible" title="添加装备" width="600px">
      <el-form :model="equipmentForm" :rules="equipmentRules" ref="equipmentFormRef" label-width="100px">
        <el-form-item label="装备名称" prop="name">
          <el-input v-model="equipmentForm.name" placeholder="请输入装备名称" />
        </el-form-item>
        <el-form-item label="装备类型" prop="type">
          <el-select v-model="equipmentForm.type" placeholder="请选择装备类型">
            <el-option label="电子设备" value="电子设备" />
            <el-option label="通讯设备" value="通讯设备" />
            <el-option label="防护装备" value="防护装备" />
            <el-option label="测量设备" value="测量设备" />
            <el-option label="检测设备" value="检测设备" />
          </el-select>
        </el-form-item>
        <el-form-item label="型号规格" prop="model">
          <el-input v-model="equipmentForm.model" placeholder="请输入型号规格" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="equipmentForm.quantity" :min="1" :max="999" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="存放位置" prop="location">
          <el-input v-model="equipmentForm.location" placeholder="请输入存放位置" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="equipmentForm.status" placeholder="请选择状态">
            <el-option label="可用" value="available" />
            <el-option label="使用中" value="inUse" />
            <el-option label="维修中" value="maintenance" />
            <el-option label="报废" value="scrapped" />
          </el-select>
        </el-form-item>
        <el-form-item label="最后维护日期" prop="lastMaintenance">
          <el-date-picker v-model="equipmentForm.lastMaintenance" type="date" placeholder="请选择最后维护日期" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addEquipmentDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEquipmentForm">保存</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 编辑装备对话框 -->
    <el-dialog v-model="editEquipmentDialogVisible" title="编辑装备" width="600px">
      <el-form :model="equipmentForm" :rules="equipmentRules" ref="equipmentFormRef" label-width="100px">
        <el-form-item label="装备名称" prop="name">
          <el-input v-model="equipmentForm.name" placeholder="请输入装备名称" />
        </el-form-item>
        <el-form-item label="装备类型" prop="type">
          <el-select v-model="equipmentForm.type" placeholder="请选择装备类型">
            <el-option label="电子设备" value="电子设备" />
            <el-option label="通讯设备" value="通讯设备" />
            <el-option label="防护装备" value="防护装备" />
            <el-option label="测量设备" value="测量设备" />
            <el-option label="检测设备" value="检测设备" />
          </el-select>
        </el-form-item>
        <el-form-item label="型号规格" prop="model">
          <el-input v-model="equipmentForm.model" placeholder="请输入型号规格" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="equipmentForm.quantity" :min="1" :max="999" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="存放位置" prop="location">
          <el-input v-model="equipmentForm.location" placeholder="请输入存放位置" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="equipmentForm.status" placeholder="请选择状态">
            <el-option label="可用" value="available" />
            <el-option label="使用中" value="inUse" />
            <el-option label="维修中" value="maintenance" />
            <el-option label="报废" value="scrapped" />
          </el-select>
        </el-form-item>
        <el-form-item label="最后维护日期" prop="lastMaintenance">
          <el-date-picker v-model="equipmentForm.lastMaintenance" type="date" placeholder="请选择最后维护日期" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editEquipmentDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEquipmentForm">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Plus, MapLocation, Search } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 页面状态
const activeTab = ref('command-center')

// 实时统计数据
const pendingTasks = ref(12)
const processingTasks = ref(8)
const completedTasks = ref(45)
const availablePersonnel = ref(25)
const availableVehicles = ref(15)
const availableEquipment = ref(50)

// 资源类型筛选
const resourceType = ref('personnel')

// 执法人员列表
const personnelList = ref([
  { id: 1, name: '张三', badgeNumber: 'ZJ001', phone: '13800138001', department: '执法一队', position: '队长', status: 'available', lastPosition: '东经119.3°，北纬26.08°' },
  { id: 2, name: '李四', badgeNumber: 'ZJ002', phone: '13800138002', department: '执法一队', position: '队员', status: 'available', lastPosition: '东经119.32°，北纬26.09°' },
  { id: 3, name: '王五', badgeNumber: 'ZJ003', phone: '13800138003', department: '执法二队', position: '队长', status: 'busy', lastPosition: '东经119.35°，北纬26.1°' },
  { id: 4, name: '赵六', badgeNumber: 'ZJ004', phone: '13800138004', department: '执法二队', position: '队员', status: 'available', lastPosition: '东经119.31°，北纬26.07°' },
  { id: 5, name: '孙七', badgeNumber: 'ZJ005', phone: '13800138005', department: '执法三队', position: '队员', status: 'busy', lastPosition: '东经119.33°，北纬26.12°' },
])

// 车辆列表
const vehicleList = ref([
  { id: 1, licensePlate: '闽A·12345', vehicleType: '执法船', brand: '海巡01', driverName: '张三', phone: '13800138001', status: 'available', currentLocation: '码头A' },
  { id: 2, licensePlate: '闽A·12346', vehicleType: '执法船', brand: '海巡02', driverName: '李四', phone: '13800138002', status: 'available', currentLocation: '码头A' },
  { id: 3, licensePlate: '闽A·12347', vehicleType: '执法车', brand: '江铃域虎', driverName: '王五', phone: '13800138003', status: 'inUse', currentLocation: '海上执法中' },
  { id: 4, licensePlate: '闽A·12348', vehicleType: '执法车', brand: '江铃域虎', driverName: '赵六', phone: '13800138004', status: 'available', currentLocation: '执法大队' },
  { id: 5, licensePlate: '闽A·12349', vehicleType: '无人机', brand: '大疆Mavic 3', driverName: '孙七', phone: '13800138005', status: 'available', currentLocation: '执法大队' },
])

// 装备列表
const equipmentList = ref([
  { id: 1, name: '执法记录仪', type: '电子设备', model: 'DSJ-A1', quantity: 20, location: '执法大队装备室', status: 'available', lastMaintenance: '2026-01-01' },
  { id: 2, name: '对讲机', type: '通讯设备', model: 'HYT-TC500S', quantity: 30, location: '执法大队装备室', status: 'available', lastMaintenance: '2026-01-05' },
  { id: 3, name: '救生衣', type: '防护装备', model: 'JY-01', quantity: 50, location: '执法大队装备室', status: 'available', lastMaintenance: '2025-12-20' },
  { id: 4, name: '测深仪', type: '测量设备', model: 'DS-200', quantity: 5, location: '海巡01船', status: 'inUse', lastMaintenance: '2026-01-10' },
  { id: 5, name: '水质分析仪', type: '检测设备', model: 'SZ-3000', quantity: 3, location: '执法大队装备室', status: 'available', lastMaintenance: '2026-01-08' },
])

// 任务列表
const taskList = ref([
  { id: 'TASK-20260114-001', eventName: '非法捕捞', eventType: 'illegalFishing', priority: 'high', location: '东经119.4°，北纬26.15°', status: 'pending', createdTime: '2026-01-14 08:30:00', description: '群众举报在指定海域有非法捕捞行为' },
  { id: 'TASK-20260114-002', eventName: '污染排放', eventType: 'pollution', priority: 'urgent', location: '东经119.35°，北纬26.12°', status: 'pending', createdTime: '2026-01-14 09:15:00', description: '监测到某企业向海域排放污染物' },
  { id: 'TASK-20260114-003', eventName: '违规建设', eventType: 'illegalConstruction', priority: 'medium', location: '东经119.32°，北纬26.08°', status: 'processing', createdTime: '2026-01-14 07:45:00', description: '在保护区内发现违规建设行为' },
  { id: 'TASK-20260114-004', eventName: '非法养殖', eventType: 'illegalBreeding', priority: 'low', location: '东经119.38°，北纬26.1°', status: 'completed', createdTime: '2026-01-14 06:30:00', description: '在禁养区发现非法养殖网箱' },
  { id: 'TASK-20260114-005', eventName: '其他事件', eventType: 'other', priority: 'medium', location: '东经119.31°，北纬26.09°', status: 'completed', createdTime: '2026-01-14 05:00:00', description: '处理海域突发情况' },
])

// 任务状态筛选
const taskStatusFilter = ref('all')
const filteredTasks = ref([])

// 选中的任务
const selectedTask = ref(null)

// 调度模式
const dispatchMode = ref('auto')
const selectedPersonnelIds = ref([])
const selectedVehicleIds = ref([])
const selectedEquipmentIds = ref([])

// 可用资源列表
const availablePersonnelList = ref([])
const availableVehicleList = ref([])
const availableEquipmentList = ref([])

// 任务跟踪列表
const trackingTasks = ref([
  { id: 'TASK-20260114-003', eventName: '违规建设', eventType: 'illegalConstruction', assignedPersonnel: ['张三', '李四'], assignedVehicles: ['闽A·12348'], status: 'processing', progress: 60, lastUpdateTime: '2026-01-14 10:30:00' },
  { id: 'TASK-20260113-001', eventName: '非法捕捞', eventType: 'illegalFishing', assignedPersonnel: ['王五', '赵六'], assignedVehicles: ['闽A·12345'], status: 'completed', progress: 100, lastUpdateTime: '2026-01-14 05:45:00' },
  { id: 'TASK-20260113-002', eventName: '污染排放', eventType: 'pollution', assignedPersonnel: ['孙七'], assignedVehicles: ['闽A·12349'], status: 'completed', progress: 100, lastUpdateTime: '2026-01-14 07:15:00' },
  { id: 'TASK-20260112-001', eventName: '非法养殖', eventType: 'illegalBreeding', assignedPersonnel: ['张三', '李四', '王五'], assignedVehicles: ['闽A·12346', '闽A·12348'], status: 'completed', progress: 100, lastUpdateTime: '2026-01-13 18:30:00' },
])

// 任务搜索
const taskSearch = ref('')

// 统计数据
const dateRange = ref([])

// 执法人员管理对话框
const addPersonnelDialogVisible = ref(false)
const editPersonnelDialogVisible = ref(false)
const personnelFormRef = ref(null)
const personnelForm = reactive({
  id: null,
  name: '',
  badgeNumber: '',
  phone: '',
  department: '',
  position: '',
  status: 'available',
  lastPosition: '',
})

const personnelRules = reactive({
  name: [{ required: true, message: '请输入执法人员姓名', trigger: 'blur' }],
  badgeNumber: [{ required: true, message: '请输入执法编号', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
  department: [{ required: true, message: '请选择所属部门', trigger: 'change' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
})

// 车辆管理对话框
const addVehicleDialogVisible = ref(false)
const editVehicleDialogVisible = ref(false)
const vehicleFormRef = ref(null)
const vehicleForm = reactive({
  id: null,
  licensePlate: '',
  vehicleType: '',
  brand: '',
  driverName: '',
  phone: '',
  status: 'available',
  currentLocation: '',
})

const vehicleRules = reactive({
  licensePlate: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  vehicleType: [{ required: true, message: '请选择车辆类型', trigger: 'change' }],
  brand: [{ required: true, message: '请输入品牌型号', trigger: 'blur' }],
  driverName: [{ required: true, message: '请输入驾驶员姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  currentLocation: [{ required: true, message: '请输入当前位置', trigger: 'blur' }],
})

// 装备管理对话框
const addEquipmentDialogVisible = ref(false)
const editEquipmentDialogVisible = ref(false)
const equipmentFormRef = ref(null)
const equipmentForm = reactive({
  id: null,
  name: '',
  type: '',
  model: '',
  quantity: 1,
  location: '',
  status: 'available',
  lastMaintenance: '',
})

const equipmentRules = reactive({
  name: [{ required: true, message: '请输入装备名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择装备类型', trigger: 'change' }],
  model: [{ required: true, message: '请输入型号规格', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }, { type: 'number', min: 1, message: '数量不能小于1', trigger: 'blur' }],
  location: [{ required: true, message: '请输入存放位置', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  lastMaintenance: [{ required: true, message: '请选择最后维护日期', trigger: 'change' }],
})

// 创建任务对话框
const createTaskDialogVisible = ref(false)
const createTaskFormRef = ref(null)
const createTaskForm = reactive({
  eventName: '',
  eventType: '',
  priority: '',
  location: '',
  description: '',
  occurTime: '',
})

const createTaskRules = reactive({
  eventName: [{ required: true, message: '请输入事件名称', trigger: 'blur' }],
  eventType: [{ required: true, message: '请选择事件类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  location: [{ required: true, message: '请输入事件位置', trigger: 'blur' }],
  description: [{ required: true, message: '请输入事件描述', trigger: 'blur' }],
  occurTime: [{ required: true, message: '请选择发生时间', trigger: 'change' }],
})

// 图表引用
const completionRateChart = ref(null)
const resourceUtilizationChart = ref(null)
const taskTypeChart = ref(null)
const monthlyTrendChart = ref(null)
let chartInstances = []

// 方法
const refreshData = () => {
  ElMessage.info('数据已刷新')
}

const openCreateTaskDialog = () => {
  createTaskDialogVisible.value = true
}

const viewPersonnelDetail = (row) => {
  // 模拟查看执法人员详细信息
  ElMessage.info(`查看执法人员 ${row.name} 的详细信息`)
}

const editPersonnel = (row) => {
  // 重置表单
  personnelFormRef.value?.resetFields()
  // 填充表单数据
  Object.assign(personnelForm, row)
  editPersonnelDialogVisible.value = true
}

const openAddPersonnelDialog = () => {
  // 重置表单
  personnelFormRef.value?.resetFields()
  personnelForm.id = null
  addPersonnelDialogVisible.value = true
}

const viewVehicleDetail = (row) => {
  // 模拟查看车辆详细信息
  ElMessage.info(`查看车辆 ${row.licensePlate} 的详细信息`)
}

const editVehicle = (row) => {
  // 重置表单
  vehicleFormRef.value?.resetFields()
  // 填充表单数据
  Object.assign(vehicleForm, row)
  editVehicleDialogVisible.value = true
}

const openAddVehicleDialog = () => {
  // 重置表单
  vehicleFormRef.value?.resetFields()
  vehicleForm.id = null
  addVehicleDialogVisible.value = true
}

const viewEquipmentDetail = (row) => {
  // 模拟查看装备详细信息
  ElMessage.info(`查看装备 ${row.name} 的详细信息`)
}

const editEquipment = (row) => {
  // 重置表单
  equipmentFormRef.value?.resetFields()
  // 填充表单数据
  Object.assign(equipmentForm, row)
  editEquipmentDialogVisible.value = true
}

const openAddEquipmentDialog = () => {
  // 重置表单
  equipmentFormRef.value?.resetFields()
  equipmentForm.id = null
  addEquipmentDialogVisible.value = true
}

// 提交车辆表单
const submitVehicleForm = () => {
  vehicleFormRef.value.validate((valid) => {
    if (valid) {
      if (vehicleForm.id) {
        // 编辑车辆
        const index = vehicleList.value.findIndex(vehicle => vehicle.id === vehicleForm.id)
        if (index !== -1) {
          vehicleList.value[index] = { ...vehicleForm, lastUpdateTime: new Date().toISOString().slice(0, 19).replace('T', ' ') }
          ElMessage.success('车辆信息更新成功')
          editVehicleDialogVisible.value = false
        }
      } else {
        // 添加车辆
        const newVehicle = {
          ...vehicleForm,
          id: vehicleList.value.length + 1,
          lastUpdateTime: new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
        vehicleList.value.push(newVehicle)
        ElMessage.success('车辆添加成功')
        addVehicleDialogVisible.value = false
      }
      // 重置表单
      vehicleFormRef.value.resetFields()
      // 更新实时统计
      updateRealTimeStats()
    }
  })
}

// 提交装备表单
const submitEquipmentForm = () => {
  equipmentFormRef.value.validate((valid) => {
    if (valid) {
      if (equipmentForm.id) {
        // 编辑装备
        const index = equipmentList.value.findIndex(equipment => equipment.id === equipmentForm.id)
        if (index !== -1) {
          equipmentList.value[index] = { ...equipmentForm, lastUpdateTime: new Date().toISOString().slice(0, 19).replace('T', ' ') }
          ElMessage.success('装备信息更新成功')
          editEquipmentDialogVisible.value = false
        }
      } else {
        // 添加装备
        const newEquipment = {
          ...equipmentForm,
          id: equipmentList.value.length + 1,
          lastUpdateTime: new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
        equipmentList.value.push(newEquipment)
        ElMessage.success('装备添加成功')
        addEquipmentDialogVisible.value = false
      }
      // 重置表单
      equipmentFormRef.value.resetFields()
      // 更新实时统计
      updateRealTimeStats()
    }
  })
}

// 提交执法人员表单
const submitPersonnelForm = () => {
  personnelFormRef.value.validate((valid) => {
    if (valid) {
      if (personnelForm.id) {
        // 编辑执法人员
        const index = personnelList.value.findIndex(person => person.id === personnelForm.id)
        if (index !== -1) {
          personnelList.value[index] = { ...personnelForm, lastUpdateTime: new Date().toISOString().slice(0, 19).replace('T', ' ') }
          ElMessage.success('执法人员信息更新成功')
          editPersonnelDialogVisible.value = false
        }
      } else {
        // 添加执法人员
        const newPersonnel = {
          ...personnelForm,
          id: personnelList.value.length + 1,
          lastUpdateTime: new Date().toISOString().slice(0, 19).replace('T', ' ')
        }
        personnelList.value.push(newPersonnel)
        ElMessage.success('执法人员添加成功')
        addPersonnelDialogVisible.value = false
      }
      // 重置表单
      personnelFormRef.value.resetFields()
      // 更新实时统计
      updateRealTimeStats()
    }
  })
}

// 更新实时统计数据
const updateRealTimeStats = () => {
  // 更新可用执法人员数量
  availablePersonnel.value = personnelList.value.filter(person => person.status === 'available').length
  // 更新可用车辆数量
  availableVehicles.value = vehicleList.value.filter(vehicle => vehicle.status === 'available').length
  // 更新可用装备数量
  availableEquipment.value = equipmentList.value.filter(equipment => equipment.status === 'available').length
}

// 获取执法人员的近期任务
const getRecentTasksByPersonnel = (personnelId) => {
  // 模拟数据，实际项目中应从API获取
  return [
    { id: 'TASK-20260113-001', eventName: '非法捕捞', status: 'completed', createdTime: '2026-01-13 08:30:00' },
    { id: 'TASK-20260112-002', eventName: '污染排放', status: 'completed', createdTime: '2026-01-12 14:20:00' },
    { id: 'TASK-20260111-005', eventName: '违规建设', status: 'completed', createdTime: '2026-01-11 09:15:00' }
  ]
}

// 计算下次维护日期
const calculateNextMaintenance = (lastMaintenanceDate) => {
  if (!lastMaintenanceDate) return '无'
  const lastDate = new Date(lastMaintenanceDate)
  const nextDate = new Date(lastDate.setMonth(lastDate.getMonth() + 3)) // 假设每3个月维护一次
  return nextDate.toISOString().split('T')[0]
}

const getPriorityColor = (priority) => {
  switch (priority) {
    case 'low': return 'info'
    case 'medium': return 'warning'
    case 'high': return 'error'
    case 'urgent': return 'danger'
    default: return 'info'
  }
}

const getStatusColor = (status) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'processing': return 'info'
    case 'completed': return 'success'
    default: return 'info'
  }
}

const viewTaskDetail = (row) => {
  selectedTask.value = row
  activeTab.value = 'task-dispatch'
  // 更新可用资源列表
  availablePersonnelList.value = personnelList.value.filter(person => person.status === 'available')
  availableVehicleList.value = vehicleList.value.filter(vehicle => vehicle.status === 'available')
  availableEquipmentList.value = equipmentList.value.filter(equipment => equipment.status === 'available')
}

const dispatchTask = (row) => {
  viewTaskDetail(row)
}

const autoDispatchTask = () => {
  ElMessage.info('正在进行自动调度...')
  setTimeout(() => {
    // 模拟自动调度结果
    selectedPersonnelIds.value = [1, 2]
    selectedVehicleIds.value = [1]
    selectedEquipmentIds.value = [1, 2]
    ElMessage.success('自动调度完成')
  }, 1500)
}

const manualDispatchTask = () => {
  if (selectedPersonnelIds.value.length === 0) {
    ElMessage.warning('请至少选择一名执法人员')
    return
  }
  ElMessage.success('手动调度完成')
}

const searchTasks = () => {
  ElMessage.info('搜索任务')
}

const viewTaskProgress = (row) => {
  ElMessage.info(`查看任务 ${row.id} 的进度详情`)
}

const refreshStatistics = () => {
  ElMessage.info('刷新统计数据')
  initCharts()
}

const submitCreateTask = () => {
  createTaskFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('任务创建成功')
      createTaskDialogVisible.value = false
      // 重置表单
      createTaskFormRef.value.resetFields()
    } else {
      ElMessage.warning('请完整填写表单信息')
      return false
    }
  })
}

// 过滤任务列表
const filterTasksList = () => {
  if (taskStatusFilter.value === 'all') {
    filteredTasks.value = taskList.value
  } else {
    filteredTasks.value = taskList.value.filter(task => task.status === taskStatusFilter.value)
  }
}

// 初始化图表
const initCharts = () => {
  // 销毁现有图表实例
  chartInstances.forEach(instance => {
    instance.dispose()
  })
  chartInstances = []
  
  // 任务完成率图表
  if (completionRateChart.value) {
    const chart = echarts.init(completionRateChart.value)
    chart.setOption({
      tooltip: {
        formatter: '{b}: {c}%'
      },
      series: [
        {
          type: 'gauge',
          startAngle: 180,
          endAngle: 0,
          center: ['50%', '75%'],
          radius: '90%',
          min: 0,
          max: 100,
          splitNumber: 10,
          axisLine: {
            lineStyle: {
              width: 30,
              color: [
                [0.6, '#E6F7FF'],
                [0.8, '#91D5FF'],
                [1, '#1890FF']
              ]
            }
          },
          pointer: {
            icon: 'path://M12.8,0.7l12,40.1H0.7L12.8,0.7z',
            length: '12%',
            width: 20,
            offsetCenter: [0, '-60%'],
            itemStyle: {
              color: 'auto'
            }
          },
          axisTick: {
            length: 12,
            lineStyle: {
              color: 'auto',
              width: 2
            }
          },
          splitLine: {
            length: 20,
            lineStyle: {
              color: 'auto',
              width: 5
            }
          },
          axisLabel: {
            color: '#464646',
            fontSize: 20,
            distance: -60,
            formatter: function (value) {
              if (value === 0 || value === 100) {
                return value + '%'
              } else {
                return ''
              }
            }
          },
          title: {
            offsetCenter: [0, '-10%'],
            fontSize: 20
          },
          detail: {
            fontSize: 30,
            offsetCenter: [0, '-35%'],
            valueAnimation: true,
            formatter: function (value) {
              return Math.round(value) + '%'
            },
            color: 'inherit'
          },
          data: [
            {
              value: 85,
              name: '任务完成率'
            }
          ]
        }
      ]
    })
    chartInstances.push(chart)
  }
  
  // 资源利用率图表
  if (resourceUtilizationChart.value) {
    const chart = echarts.init(resourceUtilizationChart.value)
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      legend: {
        data: ['利用率']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          data: ['执法人员', '车辆', '装备'],
          axisTick: {
            alignWithLabel: true
          }
        }
      ],
      yAxis: [
        {
          type: 'value',
          max: 100,
          axisLabel: {
            formatter: '{value}%'
          }
        }
      ],
      series: [
        {
          name: '利用率',
          type: 'bar',
          barWidth: '60%',
          data: [65, 78, 82],
          itemStyle: {
            color: '#1890FF'
          }
        }
      ]
    })
    chartInstances.push(chart)
  }
  
  // 任务类型分布图表
  if (taskTypeChart.value) {
    const chart = echarts.init(taskTypeChart.value)
    chart.setOption({
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '任务类型分布',
          type: 'pie',
          radius: '50%',
          data: [
            { value: 35, name: '非法捕捞' },
            { value: 25, name: '非法养殖' },
            { value: 20, name: '污染排放' },
            { value: 15, name: '违规建设' },
            { value: 5, name: '其他' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
    chartInstances.push(chart)
  }
  
  // 月度任务趋势图表
  if (monthlyTrendChart.value) {
    const chart = echarts.init(monthlyTrendChart.value)
    chart.setOption({
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['待处理', '处理中', '已完成']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '待处理',
          type: 'line',
          stack: '总量',
          data: [12, 19, 3, 5, 2, 3, 7, 10, 15, 9, 6, 8],
          itemStyle: {
            color: '#FAAD14'
          }
        },
        {
          name: '处理中',
          type: 'line',
          stack: '总量',
          data: [2, 3, 20, 8, 17, 11, 10, 15, 12, 18, 22, 15],
          itemStyle: {
            color: '#1890FF'
          }
        },
        {
          name: '已完成',
          type: 'line',
          stack: '总量',
          data: [22, 18, 25, 23, 18, 25, 28, 35, 32, 28, 35, 40],
          itemStyle: {
            color: '#52C41A'
          }
        }
      ]
    })
    chartInstances.push(chart)
  }
}

// 监听窗口大小变化
window.addEventListener('resize', () => {
  chartInstances.forEach(instance => {
    instance.resize()
  })
})

// 页面挂载时初始化
onMounted(() => {
  filterTasksList()
  initCharts()
})
</script>

<style scoped>
.law-enforcement-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.content-section {
  height: calc(100vh - 100px);
}

.main-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.el-tabs__content {
  flex: 1;
  overflow: auto;
}

/* 指挥中心样式 */
.command-center-container {
  display: flex;
  gap: 20px;
  height: 100%;
}

.left-panel {
  width: 300px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-card {
  flex-shrink: 0;
}

.stats-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.stat-item {
  text-align: center;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.resource-list-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.resource-list {
  flex: 1;
  overflow: hidden;
}

.resource-items {
  padding: 10px;
}

.resource-item {
  display: flex;
  align-items: center;
  padding: 10px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.2s;
}

.resource-item:hover {
  background-color: #f5f7fa;
}

.resource-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409EFF;
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  margin-right: 10px;
}

.resource-info {
  flex: 1;
}

.resource-name {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 5px;
}

.resource-status {
  font-size: 12px;
}

.right-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.map-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.map-container {
  flex: 1;
  position: relative;
  background-color: #f5f7fa;
}

.map-placeholder {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #909399;
}

.map-placeholder .el-icon {
  font-size: 48px;
  margin-bottom: 10px;
  color: #409EFF;
}

/* 资源管理样式 */
.resource-management-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.resource-card {
  margin-bottom: 0;
}

.table-container {
  overflow: auto;
  max-height: 400px;
}

/* 任务调度样式 */
.task-dispatch-container {
  display: flex;
  gap: 20px;
  height: calc(100vh - 200px);
}

.task-list-section {
  width: 50%;
  display: flex;
  flex-direction: column;
}

.task-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.task-detail-section {
  width: 50%;
  display: flex;
  flex-direction: column;
}

.task-detail-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.task-detail-content {
  flex: 1;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.event-description {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
}

.dispatch-options {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.dispatch-mode {
  margin-bottom: 20px;
}

.resource-select {
  margin-bottom: 20px;
}

/* 任务跟踪样式 */
.task-tracking-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tracking-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.tracking-content {
  flex: 1;
  overflow: auto;
}

/* 数据统计样式 */
.data-statistics-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.statistics-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.statistics-content {
  flex: 1;
  overflow: auto;
  padding: 10px;
}

.chart-section {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.chart-item {
  flex: 1;
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
}

.chart-item h4 {
  margin: 0 0 20px 0;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  text-align: center;
}

.chart-container {
  height: 300px;
  width: 100%;
}

.full-width {
  flex: 2;
}

.full-height {
  height: 400px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .command-center-container {
    flex-direction: column;
  }
  
  .left-panel {
    width: 100%;
    flex-direction: row;
  }
  
  .stats-card {
    width: 300px;
  }
  
  .resource-list-card {
    flex: 1;
  }
  
  .task-dispatch-container {
    flex-direction: column;
  }
  
  .task-list-section, .task-detail-section {
    width: 100%;
  }
  
  .chart-section {
    flex-direction: column;
  }
  
  .chart-item {
    flex: none;
  }
}

@media (max-width: 768px) {
  .left-panel {
    flex-direction: column;
  }
  
  .stats-card {
    width: 100%;
  }
  
  .stats-content {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
