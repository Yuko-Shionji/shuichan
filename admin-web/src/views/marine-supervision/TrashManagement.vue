<template>
  <div class="trash-management-container">
    <!-- 宣传横幅 -->
    <div class="hero-banner">
      <div class="banner-content">
        <h1 class="banner-title">海漂垃圾治理专题</h1>
        <p class="banner-subtitle">守护蓝色家园，共建清洁海洋</p>
        <div class="banner-stats">
          <div class="banner-stat">
            <span class="stat-number">{{ metrics.totalWeight }}</span>
            <span class="stat-label">吨垃圾总量</span>
          </div>
          <div class="banner-stat">
            <span class="stat-number">{{ metrics.cleanupRate }}%</span>
            <span class="stat-label">清理率</span>
          </div>
          <div class="banner-stat">
            <span class="stat-number">{{ volunteerStats.totalVolunteers }}</span>
            <span class="stat-label">名志愿者</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button 
          type="primary" 
          @click="refreshData"
          class="custom-button"
        >
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-dropdown>
          <span class="el-dropdown-link">
            {{ userInfo.username }}
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>
                <el-icon><InfoFilled /></el-icon>
                个人信息
              </el-dropdown-item>
              <el-dropdown-item>
                <el-icon><Setting /></el-icon>
                系统设置
              </el-dropdown-item>
              <el-dropdown-item divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    
    <!-- 导航标签页 -->
    <div class="nav-tabs">
      <el-tabs v-model:active-name="activeTab" type="card" tab-position="top">
        <el-tab-pane name="status">
          <template #label>
            <div class="tab-label">
              <el-icon><DataAnalysis /></el-icon>
              <span>垃圾现状</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="measures">
          <template #label>
            <div class="tab-label">
              <el-icon><SoldOut /></el-icon>
              <span>治理措施</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="cases">
          <template #label>
            <div class="tab-label">
              <el-icon><StarFilled /></el-icon>
              <span>成功案例</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="research">
          <template #label>
            <div class="tab-label">
              <el-icon><School /></el-icon>
              <span>科研进展</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="participation">
          <template #label>
            <div class="tab-label">
              <el-icon><UserFilled /></el-icon>
              <span>公众参与</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="policies">
          <template #label>
            <div class="tab-label">
              <el-icon><Document /></el-icon>
              <span>政策法规</span>
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="news">
          <template #label>
            <div class="tab-label">
              <el-icon><Message /></el-icon>
              <span>新闻资讯</span>
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 海漂垃圾现状 -->
      <div v-if="activeTab === 'status'" class="status-section">
        <!-- 筛选条件 -->
        <el-card class="filter-card">
          <el-form :inline="true" class="filter-form">
            <el-form-item label="区域">
              <el-select v-model="filterForm.area" placeholder="请选择区域">
                <el-option label="宁德海域" value="ningde" />
                <el-option label="福州海域" value="fuzhou" />
                <el-option label="厦门海域" value="xiamen" />
                <el-option label="泉州海域" value="quanzhou" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="filterForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            
            <el-form-item label="垃圾类型">
              <el-select v-model="filterForm.trashType" placeholder="请选择垃圾类型">
                <el-option label="塑料垃圾" value="plastic" />
                <el-option label="渔业垃圾" value="fishing" />
                <el-option label="生活垃圾" value="domestic" />
                <el-option label="工业垃圾" value="industrial" />
                <el-option label="其他垃圾" value="other" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="垃圾密度">
              <el-select v-model="filterForm.density" placeholder="请选择密度等级">
                <el-option label="低" value="low" />
                <el-option label="中" value="medium" />
                <el-option label="高" value="high" />
                <el-option label="极高" value="extreme" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="处理状态">
              <el-select v-model="filterForm.status" placeholder="请选择处理状态">
                <el-option label="待处理" value="pending" />
                <el-option label="处理中" value="processing" />
                <el-option label="已处理" value="completed" />
                <el-option label="已清理" value="cleaned" />
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleQuery">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 关键指标 -->
        <div class="metrics-section">
          <el-card class="metrics-card" v-loading="loading.status">
            <template #header>
              <div class="card-header">
                <span>核心指标</span>
                <el-tooltip content="以下指标反映了海漂垃圾治理的整体情况" placement="top">
                  <el-button type="text" size="small">
                    <el-icon><InfoFilled /></el-icon>
                    指标说明
                  </el-button>
                </el-tooltip>
              </div>
            </template>
            <div class="metrics-content">
              <div class="metric-item">
                <div class="metric-value">{{ metrics.totalWeight }}</div>
                <div class="metric-label">
                  <el-tooltip content="监控范围内海漂垃圾的总重量" placement="top">
                    <span>垃圾总量(吨)</span>
                  </el-tooltip>
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-value">{{ metrics.totalArea }}</div>
                <div class="metric-label">
                  <el-tooltip content="受海漂垃圾影响的海域总面积" placement="top">
                    <span>影响面积(平方公里)</span>
                  </el-tooltip>
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-value">{{ metrics.cleanedWeight }}</div>
                <div class="metric-label">
                  <el-tooltip content="已成功清理的海漂垃圾重量" placement="top">
                    <span>已清理量(吨)</span>
                  </el-tooltip>
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-value">{{ metrics.cleanupRate }}%</div>
                <div class="metric-label">
                  <el-tooltip content="已清理垃圾量占垃圾总量的百分比" placement="top">
                    <span>清理率</span>
                  </el-tooltip>
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-value">{{ metrics.dailyCleanup }}</div>
                <div class="metric-label">
                  <el-tooltip content="平均每日清理的垃圾重量" placement="top">
                    <span>日清理量(吨)</span>
                  </el-tooltip>
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-value">{{ metrics.trashDensity }}</div>
                <div class="metric-label">
                  <el-tooltip content="单位面积内的垃圾重量" placement="top">
                    <span>垃圾密度(kg/㎡)</span>
                  </el-tooltip>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 数据可视化 -->
        <div class="visualization-section" v-loading="loading.status">
          <div class="row">
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>区域分布</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="areaDistributionChart" ref="areaDistributionChartRef"></div>
                </div>
              </el-card>
            </div>
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>种类占比</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="typePieChart" ref="typePieChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
          <div class="row">
            <div class="col-12">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>数量趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="trendChart" ref="trendChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
          <div class="row">
            <div class="col-12">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>垃圾密度分布</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="densityChart" ref="densityChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 治理措施与技术 -->
      <div v-if="activeTab === 'measures'" class="measures-section">
        <!-- 治理措施概述 -->
        <el-card class="overview-card">
          <div class="overview-content">
            <h3>海漂垃圾治理整体策略</h3>
            <p>海漂垃圾治理采用"源头防控、中端拦截、末端清理"的三位一体综合治理模式，结合科技创新与公众参与，构建长效治理机制。</p>
            <p>通过建立完善的监测预警体系、强化跨区域协同治理、推广先进治理技术，实现海漂垃圾的有效防控和清理。</p>
          </div>
        </el-card>
        
        <!-- 主要治理措施 -->
        <el-card class="measures-card" v-loading="loading.measures">
          <template #header>
            <div class="card-header">
              <span>主要治理措施</span>
              <el-tooltip content="点击卡片查看详情" placement="top">
                <el-button type="text" size="small">
                  <el-icon><InfoFilled /></el-icon>
                  查看说明
                </el-button>
              </el-tooltip>
            </div>
          </template>
          <div class="measures-content">
            <div class="measure-item" v-for="measure in measures" :key="measure.id">
              <el-card 
                shadow="hover" 
                class="measure-card"
                @click="showMeasureDetail(measure)"
              >
                <div class="measure-header">
                  <div class="measure-icon">{{ measure.icon }}</div>
                  <div class="measure-title">{{ measure.title }}</div>
                </div>
                <div class="measure-description">{{ measure.description }}</div>
                <div class="measure-tags">
                  <el-tag v-for="tag in measure.tags" :key="tag" size="small" type="primary" effect="plain">
                    {{ tag }}
                  </el-tag>
                </div>
              </el-card>
            </div>
          </div>
        </el-card>
        
        <!-- 治理技术介绍 -->
        <el-card class="techniques-card" v-loading="loading.techniques">
          <template #header>
            <div class="card-header">
              <span>先进治理技术</span>
            </div>
          </template>
          <div class="techniques-content">
            <el-tabs v-model="activeTechniqueTab" type="border-card">
              <el-tab-pane 
                v-for="technique in techniques" 
                :key="technique.id"
                :label="technique.name"
                :name="technique.id"
              >
                <div class="technique-detail">
                  <div class="technique-description">{{ technique.description }}</div>
                  
                  <div class="technique-advantages" v-if="technique.advantages">
                    <h4>技术优势</h4>
                    <ul>
                      <li v-for="(advantage, index) in technique.advantages" :key="index">
                        <el-icon><Check /></el-icon> {{ advantage }}
                      </li>
                    </ul>
                  </div>
                  
                  <div class="technique-applications" v-if="technique.applications">
                    <h4>适用场景</h4>
                    <div class="application-tags">
                      <el-tag v-for="(app, index) in technique.applications" :key="index" size="small">
                        {{ app }}
                      </el-tag>
                    </div>
                  </div>
                  
                  <div class="technique-progress" v-if="technique.progress">
                    <h4>实施进度</h4>
                    <el-progress :percentage="technique.progress" :color="['#e0f3ff', '#165DFF']" />
                  </div>
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-card>
        
        <!-- 治理成效 -->
        <el-card class="effect-card">
          <template #header>
            <div class="card-header">
              <span>治理成效评估</span>
            </div>
          </template>
          <div class="effect-content">
            <div class="effect-item">
              <div class="effect-metric">
                <div class="metric-value">{{ effectMetrics.cleanupRate }}%</div>
                <div class="metric-label">清理率提升</div>
              </div>
              <div class="effect-desc">通过实施综合治理措施，海漂垃圾清理率较上年提升了{{ effectMetrics.cleanupRate }}个百分点</div>
            </div>
            <div class="effect-item">
              <div class="effect-metric">
                <div class="metric-value">{{ effectMetrics.reductionRate }}%</div>
                <div class="metric-label">源头减少率</div>
              </div>
              <div class="effect-desc">通过源头防控措施，海漂垃圾产生量较上年减少了{{ effectMetrics.reductionRate }}%</div>
            </div>
            <div class="effect-item">
              <div class="effect-metric">
                <div class="metric-value">{{ effectMetrics.recoveryRate }}%</div>
                <div class="metric-label">资源回收率</div>
              </div>
              <div class="effect-desc">通过先进回收技术，海漂垃圾资源回收率达到{{ effectMetrics.recoveryRate }}%</div>
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 成功案例 -->
      <div v-if="activeTab === 'cases'" class="cases-section">
        <!-- 案例筛选 -->
        <el-card class="filter-card">
          <div class="filter-content">
            <el-form :inline="true" class="filter-form">
              <el-form-item label="案例类型">
                <el-select v-model="caseFilter.type" placeholder="请选择案例类型">
                  <el-option label="国内案例" value="domestic" />
                  <el-option label="国外案例" value="international" />
                  <el-option label="技术创新" value="technology" />
                  <el-option label="政策创新" value="policy" />
                  <el-option label="公众参与" value="participation" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="治理方式">
                <el-select v-model="caseFilter.method" placeholder="请选择治理方式">
                  <el-option label="源头防控" value="source" />
                  <el-option label="中端拦截" value="interception" />
                  <el-option label="末端清理" value="cleanup" />
                  <el-option label="综合整治" value="comprehensive" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="年份">
                <el-select v-model="caseFilter.year" placeholder="请选择年份">
                  <el-option label="2023年" value="2023" />
                  <el-option label="2024年" value="2024" />
                  <el-option label="2025年" value="2025" />
                  <el-option label="2026年" value="2026" />
                </el-select>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="filterCases">筛选</el-button>
                <el-button @click="resetCaseFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        
        <!-- 成功案例列表 -->
        <el-card class="cases-card" v-loading="loading.cases">
          <template #header>
            <div class="card-header">
              <span>成功案例展示</span>
              <el-tag type="info">{{ filteredCases.length }}个案例</el-tag>
            </div>
          </template>
          
          <!-- 案例网格 -->
          <div class="cases-content">
            <div class="case-grid">
              <div class="case-item" v-for="caseItem in filteredCases" :key="caseItem.id">
                <el-card 
                  shadow="hover" 
                  class="case-card"
                  @click="viewCaseDetail(caseItem)"
                >
                  <div class="case-image-container">
                    <img :src="caseItem.image" :alt="caseItem.title" class="case-image">
                    <div class="case-type-badge" :class="caseItem.type">
                      {{ caseItem.type === 'domestic' ? '国内' : '国际' }}案例
                    </div>
                  </div>
                  
                  <div class="case-info">
                    <h3 class="case-title">{{ caseItem.title }}</h3>
                    <div class="case-meta">
                      <div class="case-location">{{ caseItem.location }}</div>
                      <div class="case-date">{{ caseItem.date }}</div>
                    </div>
                    
                    <div class="case-tags">
                      <el-tag v-for="tag in caseItem.tags" :key="tag" size="small" type="primary" effect="plain">
                        {{ tag }}
                      </el-tag>
                    </div>
                    
                    <div class="case-description">{{ caseItem.description }}</div>
                    
                    <div class="case-results">
                      <div class="result-item">
                        <span class="result-label">清理率：</span>
                        <span class="result-value">{{ caseItem.results.cleanupRate }}%</span>
                      </div>
                      <div class="result-item">
                        <span class="result-label">参与人数：</span>
                        <span class="result-value">{{ caseItem.results.participants }}</span>
                      </div>
                    </div>
                    
                    <el-button type="primary" size="small" class="detail-btn">查看详情</el-button>
                  </div>
                </el-card>
              </div>
            </div>
          </div>
        </el-card>
        
        <!-- 案例详情弹窗 -->
        <el-dialog
          v-model="caseDetailVisible"
          :title="currentCase.title || '案例详情'"
          width="80%"
          :close-on-click-modal="false"
        >
          <div v-if="currentCase" class="case-detail-content">
            <div class="detail-header">
              <img :src="currentCase.image" :alt="currentCase.title" class="detail-image">
              <div class="detail-meta">
                <div class="detail-location">{{ currentCase.location }}</div>
                <div class="detail-date">{{ currentCase.date }}</div>
                <div class="detail-tags">
                  <el-tag v-for="tag in currentCase.tags" :key="tag" size="small">
                    {{ tag }}
                  </el-tag>
                </div>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>案例背景</h4>
              <p>{{ currentCase.background }}</p>
            </div>
            
            <div class="detail-section">
              <h4>治理措施</h4>
              <ul>
                <li v-for="(measure, index) in currentCase.measures" :key="index">{{ measure }}</li>
              </ul>
            </div>
            
            <div class="detail-section">
              <h4>治理成效</h4>
              <div class="results-grid">
                <div class="result-card">
                  <div class="result-value">{{ currentCase.results.cleanupRate }}%</div>
                  <div class="result-label">清理率提升</div>
                </div>
                <div class="result-card">
                  <div class="result-value">{{ currentCase.results.reductionRate }}%</div>
                  <div class="result-label">源头减少率</div>
                </div>
                <div class="result-card">
                  <div class="result-value">{{ currentCase.results.participants }}</div>
                  <div class="result-label">参与人数</div>
                </div>
                <div class="result-card">
                  <div class="result-value">{{ currentCase.results.duration }}个月</div>
                  <div class="result-label">实施周期</div>
                </div>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>经验启示</h4>
              <p>{{ currentCase.lessons }}</p>
            </div>
          </div>
        </el-dialog>
      </div>
      
      <!-- 公众参与 -->
      <div v-if="activeTab === 'participation'" class="participation-section">
        <!-- 参与概览 -->
        <el-card class="overview-card">
          <div class="overview-content">
            <h3>海漂垃圾治理公众参与</h3>
            <p>欢迎您参与到海漂垃圾治理中来，通过举报垃圾、加入志愿者队伍、参与互动活动等方式，共同守护我们的海洋环境。</p>
            <div class="participation-stats">
              <div class="stat-item">
                <div class="stat-value">{{ volunteerStats.totalVolunteers }}</div>
                <div class="stat-label">累计志愿者</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ volunteerStats.totalActivities }}</div>
                <div class="stat-label">累计活动</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ volunteerStats.totalCleaned }}</div>
                <div class="stat-label">清理垃圾(吨)</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ volunteerStats.totalReports }}</div>
                <div class="stat-label">累计举报</div>
              </div>
            </div>
          </div>
        </el-card>
        
        <!-- 参与方式 -->
        <div class="participation-tabs">
          <el-tabs v-model="activeParticipationTab" type="card">
            <el-tab-pane label="垃圾举报" name="report">
              <el-card class="report-card">
                <div class="report-content">
                  <el-form :model="reportForm" :rules="reportRules" ref="reportFormRef" label-width="100px">
                    <el-form-item label="举报类型" prop="type">
                      <el-select v-model="reportForm.type" placeholder="请选择举报类型">
                        <el-option label="海滩垃圾" value="beach" />
                        <el-option label="海上漂浮垃圾" value="sea" />
                        <el-option label="海洋污染" value="pollution" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="举报地点" prop="location">
                      <el-input v-model="reportForm.location" placeholder="请输入具体地点" />
                    </el-form-item>
                    <el-form-item label="详细描述" prop="description">
                      <el-input v-model="reportForm.description" type="textarea" :rows="4" placeholder="请详细描述情况" />
                    </el-form-item>
                    <el-form-item label="上传图片" prop="images">
                      <el-upload
                        v-model:file-list="reportForm.images"
                        list-type="picture"
                        action=""
                        :auto-upload="false"
                      >
                        <el-button type="primary">
                          <el-icon><Upload /></el-icon>
                          选择图片
                        </el-button>
                      </el-upload>
                      <div class="form-help">最多可上传5张图片，单张图片不超过2MB</div>
                    </el-form-item>
                    <el-form-item label="联系人" prop="contact">
                      <el-input v-model="reportForm.contact" placeholder="请输入联系人姓名" />
                    </el-form-item>
                    <el-form-item label="联系电话" prop="phone">
                      <el-input v-model="reportForm.phone" placeholder="请输入联系电话" />
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="submitReport">提交举报</el-button>
                      <el-button @click="resetReport">重置</el-button>
                    </el-form-item>
                  </el-form>
                </div>
              </el-card>
            </el-tab-pane>
            
            <el-tab-pane label="志愿者招募" name="volunteer">
              <el-card class="volunteer-card">
                <div class="volunteer-content">
                  <div class="volunteer-info">
                    <h3>加入我们，共同守护海洋环境！</h3>
                    <p>我们定期组织海滩清理、海洋保护宣传等志愿者活动，欢迎您的参与。</p>
                    
                    <div class="volunteer-benefits">
                      <h4>志愿者福利</h4>
                      <ul class="benefit-list">
                        <li><el-icon><Check /></el-icon> 志愿者证书</li>
                        <li><el-icon><Check /></el-icon> 参与活动获得积分奖励</li>
                        <li><el-icon><Check /></el-icon> 专业培训机会</li>
                        <li><el-icon><Check /></el-icon> 结识志同道合的朋友</li>
                        <li><el-icon><Check /></el-icon> 优先参与海洋保护活动</li>
                      </ul>
                    </div>
                    
                    <div class="volunteer-requirements">
                      <h4>招募要求</h4>
                      <ul class="requirement-list">
                        <li><el-icon><Check /></el-icon> 热爱海洋环境保护</li>
                        <li><el-icon><Check /></el-icon> 能够积极参与志愿活动</li>
                        <li><el-icon><Check /></el-icon> 年龄在18-60周岁之间</li>
                        <li><el-icon><Check /></el-icon> 身体健康，无传染病</li>
                      </ul>
                    </div>
                  </div>
                  
                  <el-button type="primary" size="large" @click="showVolunteerForm">立即报名</el-button>
                </div>
              </el-card>
            </el-tab-pane>
            
            <el-tab-pane label="互动活动" name="activities">
              <el-card class="activities-card">
                <template #header>
                  <div class="card-header">
                    <span>近期活动</span>
                    <el-button type="primary" size="small">查看全部</el-button>
                  </div>
                </template>
                
                <div class="activities-content">
                  <div class="activity-item" v-for="activity in activities" :key="activity.id">
                    <el-card shadow="hover" class="activity-item-card">
                      <div class="activity-header">
                        <div class="activity-title">{{ activity.title }}</div>
                        <div class="activity-date">{{ activity.date }}</div>
                      </div>
                      
                      <div class="activity-info">
                        <div class="activity-location">
                          <el-icon><Location /></el-icon>
                          {{ activity.location }}
                        </div>
                        <div class="activity-organizer">
                          <el-icon><User /></el-icon>
                          {{ activity.organizer }}
                        </div>
                        <div class="activity-participants">
                          <el-icon><User /></el-icon>
                          已有 {{ activity.participants }} 人报名
                        </div>
                      </div>
                      
                      <div class="activity-description">{{ activity.description }}</div>
                      
                      <div class="activity-footer">
                        <el-button type="primary" size="small">立即报名</el-button>
                      </div>
                    </el-card>
                  </div>
                </div>
              </el-card>
            </el-tab-pane>
          </el-tabs>
        </div>
        
        <!-- 用户参与记录 -->
        <el-card class="records-card">
          <template #header>
            <div class="card-header">
              <span>我的参与记录</span>
            </div>
          </template>
          
          <div class="records-content">
            <div class="record-item" v-for="record in userRecords" :key="record.id">
              <el-card shadow="hover" class="record-item-card">
                <div class="record-header">
                  <div class="record-type" :class="record.type">
                    {{ record.type === 'report' ? '垃圾举报' : record.type === 'volunteer' ? '志愿者活动' : '互动参与' }}
                  </div>
                  <div class="record-title">{{ record.title }}</div>
                  <div class="record-date">{{ record.date }}</div>
                </div>
                
                <div class="record-status">
                  <el-tag :type="record.status === 'pending' ? 'warning' : record.status === 'approved' ? 'success' : 'danger'">
                    {{ record.status === 'pending' ? '处理中' : record.status === 'approved' ? '已完成' : '已拒绝' }}
                  </el-tag>
                </div>
                
                <div class="record-description">{{ record.description }}</div>
                
                <div class="record-footer">
                  <el-button type="text" @click="viewRecordDetail(record)">查看详情</el-button>
                </div>
              </el-card>
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 志愿者报名弹窗 -->
      <el-dialog
        v-model="volunteerFormVisible"
        title="志愿者报名"
        width="600px"
        :close-on-click-modal="false"
      >
        <div class="volunteer-form-content">
          <el-form :model="volunteerForm" :rules="volunteerRules" ref="volunteerFormRef" label-width="100px">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="volunteerForm.name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-select v-model="volunteerForm.gender" placeholder="请选择性别">
                <el-option label="男" value="male" />
                <el-option label="女" value="female" />
              </el-select>
            </el-form-item>
            <el-form-item label="年龄" prop="age">
              <el-input v-model="volunteerForm.age" type="number" placeholder="请输入年龄" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="volunteerForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="volunteerForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="所在地区" prop="location">
              <el-input v-model="volunteerForm.location" placeholder="请输入所在地区" />
            </el-form-item>
            <el-form-item label="自我介绍" prop="introduction">
              <el-input v-model="volunteerForm.introduction" type="textarea" :rows="4" placeholder="请简要介绍自己" />
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="volunteerFormVisible = false">取消</el-button>
            <el-button type="primary" @click="submitVolunteerForm">提交报名</el-button>
          </div>
        </template>
      </el-dialog>
      
      <!-- 新闻资讯 -->
      <div v-if="activeTab === 'news'" class="news-section">
        <!-- 新闻筛选 -->
        <el-card class="filter-card">
          <div class="filter-content">
            <el-form :inline="true" class="filter-form">
              <el-form-item label="新闻分类">
                <el-select v-model="newsFilter.category" placeholder="请选择新闻分类">
                  <el-option label="政策动态" value="policy" />
                  <el-option label="技术进展" value="technology" />
                  <el-option label="活动通知" value="activity" />
                  <el-option label="媒体报道" value="media" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="关键词">
                <el-input v-model="newsFilter.keyword" placeholder="请输入关键词" />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="filterNews">筛选</el-button>
                <el-button @click="resetNewsFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        
        <!-- 新闻列表 -->
        <el-card class="news-card" v-loading="loading.news">
          <template #header>
            <div class="card-header">
              <span>最新治理动态</span>
              <el-tag type="info">{{ filteredNews.length }}条新闻</el-tag>
            </div>
          </template>
          <div class="news-content">
            <div class="news-item" v-for="news in filteredNews" :key="news.id">
              <el-card shadow="hover" class="news-item-card">
                <div class="news-header">
                  <div class="news-category" :class="news.category">
                    {{ news.category === 'policy' ? '政策动态' : 
                       news.category === 'technology' ? '技术进展' : 
                       news.category === 'activity' ? '活动通知' : '媒体报道' }}
                  </div>
                  <div class="news-title">{{ news.title }}</div>
                  <div class="news-date">{{ news.date }}</div>
                </div>
                <div class="news-summary">{{ news.summary }}</div>
                <div class="news-footer">
                  <el-button type="text" @click="viewNewsDetail(news)">查看详情</el-button>
                </div>
              </el-card>
            </div>
          </div>
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pageInfo.currentPage"
              v-model:page-size="pageInfo.pageSize"
              :page-sizes="[10, 20, 30]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="pageInfo.total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
        
        <!-- 新闻详情弹窗 -->
        <el-dialog
          v-model="newsDetailVisible"
          :title="currentNews.title || '新闻详情'"
          width="70%"
          :close-on-click-modal="false"
        >
          <div v-if="currentNews" class="news-detail-content">
            <div class="news-detail-header">
              <div class="news-detail-category" :class="currentNews.category">
                {{ currentNews.category === 'policy' ? '政策动态' : 
                   currentNews.category === 'technology' ? '技术进展' : 
                   currentNews.category === 'activity' ? '活动通知' : '媒体报道' }}
              </div>
              <div class="news-detail-title">{{ currentNews.title }}</div>
              <div class="news-detail-date">{{ currentNews.date }}</div>
            </div>
            
            <div class="news-detail-content">
              <div v-if="currentNews.coverImage" class="news-detail-image">
                <el-image :src="currentNews.coverImage" fit="cover" />
              </div>
              <div v-html="currentNews.content" class="news-detail-text"></div>
            </div>
            
            <div class="news-detail-footer">
              <div class="news-detail-tags">
                <el-tag v-for="tag in currentNews.tags" :key="tag" size="small" type="primary" effect="plain">
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-dialog>
      </div>
      
      <!-- 科研进展 -->
      <div v-if="activeTab === 'research'" class="research-section">
        <!-- 科研成果概览 -->
        <el-card class="overview-card">
          <div class="overview-content">
            <h3>海漂垃圾治理科研进展</h3>
            <p>展示国内外最新的海漂垃圾治理研究成果、技术突破和创新应用，推动科研成果转化为实际治理能力。</p>
            <div class="research-stats">
              <div class="stat-item">
                <div class="stat-value">{{ researchStats.totalPapers }}</div>
                <div class="stat-label">发表论文</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ researchStats.totalPatents }}</div>
                <div class="stat-label">申请专利</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ researchStats.totalProjects }}</div>
                <div class="stat-label">研究项目</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ researchStats.totalInstitutions }}</div>
                <div class="stat-label">研究机构</div>
              </div>
            </div>
          </div>
        </el-card>
        
        <!-- 科研成果分布 -->
        <el-card class="research-chart-card">
          <template #header>
            <div class="card-header">
              <span>研究领域分布</span>
            </div>
          </template>
          <div class="chart-container">
            <div id="researchFieldChart" ref="researchFieldChartRef"></div>
          </div>
        </el-card>
        
        <!-- 科研成果筛选 -->
        <el-card class="filter-card">
          <div class="filter-content">
            <el-form :inline="true" class="filter-form">
              <el-form-item label="研究类型">
                <el-select v-model="researchFilter.type" placeholder="请选择研究类型">
                  <el-option label="基础研究" value="basic" />
                  <el-option label="应用研究" value="applied" />
                  <el-option label="技术开发" value="technology" />
                  <el-option label="政策研究" value="policy" />
                  <el-option label="案例分析" value="case" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="研究领域">
                <el-select v-model="researchFilter.field" placeholder="请选择研究领域">
                  <el-option label="垃圾监测" value="monitoring" />
                  <el-option label="垃圾溯源" value="source" />
                  <el-option label="清理技术" value="cleanup" />
                  <el-option label="资源回收" value="recycling" />
                  <el-option label="环境影响" value="impact" />
                  <el-option label="政策制定" value="policy" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="年份">
                <el-select v-model="researchFilter.year" placeholder="请选择年份">
                  <el-option label="2023年" value="2023" />
                  <el-option label="2024年" value="2024" />
                  <el-option label="2025年" value="2025" />
                  <el-option label="2026年" value="2026" />
                </el-select>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="filterResearch">筛选</el-button>
                <el-button @click="resetResearchFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        
        <!-- 最新科研进展列表 -->
        <el-card class="research-card" v-loading="loading.research">
          <template #header>
            <div class="card-header">
              <span>最新科研进展</span>
              <el-tag type="info">{{ filteredResearch.length }}项成果</el-tag>
            </div>
          </template>
          <div class="research-content">
            <div class="research-item" v-for="research in filteredResearch" :key="research.id">
              <el-card shadow="hover" class="research-item-card">
                <div class="research-header">
                  <div class="research-type-badge" :class="research.type">
                    {{ research.type === 'basic' ? '基础研究' : 
                       research.type === 'applied' ? '应用研究' : 
                       research.type === 'technology' ? '技术开发' : 
                       research.type === 'policy' ? '政策研究' : '案例分析' }}
                  </div>
                  <div class="research-title">{{ research.title }}</div>
                  <div class="research-date">{{ research.date }}</div>
                </div>
                
                <div class="research-info">
                  <div class="research-institution">
                    <span class="institution-label">研究机构：</span>
                    <span class="institution-name">{{ research.institution }}</span>
                  </div>
                  <div class="research-authors">
                    <span class="authors-label">作者：</span>
                    <span class="authors-name">{{ research.authors }}</span>
                  </div>
                </div>
                
                <div class="research-tags">
                  <el-tag v-for="tag in research.tags" :key="tag" size="small" type="primary" effect="plain">
                    {{ tag }}
                  </el-tag>
                </div>
                
                <div class="research-summary">{{ research.summary }}</div>
                
                <div class="research-metrics">
                  <div class="metric-item">
                    <span class="metric-label">引用次数：</span>
                    <span class="metric-value">{{ research.metrics.citations }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">影响因子：</span>
                    <span class="metric-value">{{ research.metrics.impactFactor }}</span>
                  </div>
                </div>
                
                <div class="research-footer">
                  <el-button type="primary" size="small" @click="viewResearchDetail(research)">查看详情</el-button>
                  <el-button type="text" size="small" @click="downloadResearch(research)">下载论文</el-button>
                </div>
              </el-card>
            </div>
          </div>
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="researchPageInfo.currentPage"
              v-model:page-size="researchPageInfo.pageSize"
              :page-sizes="[10, 20, 30]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="researchPageInfo.total"
              @size-change="handleResearchSizeChange"
              @current-change="handleResearchCurrentChange"
            />
          </div>
        </el-card>
        
        <!-- 科研成果详情弹窗 -->
        <el-dialog
          v-model="researchDetailVisible"
          :title="currentResearch.title || '科研成果详情'"
          width="80%"
          :close-on-click-modal="false"
        >
          <div v-if="currentResearch" class="research-detail-content">
            <div class="detail-header">
              <h3 class="detail-title">{{ currentResearch.title }}</h3>
              <div class="detail-meta">
                <div class="detail-date">{{ currentResearch.date }}</div>
                <div class="detail-type">{{ currentResearch.type === 'basic' ? '基础研究' : 
                   currentResearch.type === 'applied' ? '应用研究' : 
                   currentResearch.type === 'technology' ? '技术开发' : 
                   currentResearch.type === 'policy' ? '政策研究' : '案例分析' }}</div>
              </div>
            </div>
            
            <div class="detail-authors">
              <span class="authors-label">作者：</span>
              <span class="authors-name">{{ currentResearch.authors }}</span>
            </div>
            
            <div class="detail-institution">
              <span class="institution-label">研究机构：</span>
              <span class="institution-name">{{ currentResearch.institution }}</span>
            </div>
            
            <div class="detail-tags">
              <el-tag v-for="tag in currentResearch.tags" :key="tag" size="small">
                {{ tag }}
              </el-tag>
            </div>
            
            <div class="detail-metrics">
              <div class="metric-item">
                <span class="metric-label">引用次数：</span>
                <span class="metric-value">{{ currentResearch.metrics.citations }}</span>
              </div>
              <div class="metric-item">
                <span class="metric-label">影响因子：</span>
                <span class="metric-value">{{ currentResearch.metrics.impactFactor }}</span>
              </div>
              <div class="metric-item">
                <span class="metric-label">DOI：</span>
                <span class="metric-value">{{ currentResearch.metrics.doi }}</span>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>摘要</h4>
              <div class="detail-content">{{ currentResearch.summary }}</div>
            </div>
            
            <div class="detail-section">
              <h4>研究方法</h4>
              <div class="detail-content">{{ currentResearch.methodology }}</div>
            </div>
            
            <div class="detail-section">
              <h4>研究结论</h4>
              <div class="detail-content">{{ currentResearch.conclusion }}</div>
            </div>
            
            <div class="detail-section">
              <h4>创新点</h4>
              <ul class="innovation-list">
                <li v-for="(innovation, index) in currentResearch.innovations" :key="index">
                  <el-icon><Check /></el-icon> {{ innovation }}
                </li>
              </ul>
            </div>
            
            <div class="detail-section">
              <h4>应用前景</h4>
              <div class="detail-content">{{ currentResearch.application }}</div>
            </div>
          </div>
          
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="researchDetailVisible = false">关闭</el-button>
              <el-button type="primary" @click="downloadResearch(currentResearch)">下载论文</el-button>
            </div>
          </template>
        </el-dialog>
      </div>
      
      <!-- 政策法规 -->
      <div v-if="activeTab === 'policies'" class="policies-section">
        <!-- 政策法规筛选 -->
        <el-card class="filter-card">
          <div class="filter-content">
            <el-form :inline="true" class="filter-form">
              <el-form-item label="政策类型">
                <el-select v-model="policyFilter.type" placeholder="请选择政策类型">
                  <el-option label="法律法规" value="law" />
                  <el-option label="部门规章" value="regulation" />
                  <el-option label="地方法规" value="local" />
                  <el-option label="政策文件" value="policy" />
                  <el-option label="技术标准" value="standard" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="发布部门">
                <el-select v-model="policyFilter.department" placeholder="请选择发布部门">
                  <el-option label="国家海洋局" value="国家海洋局" />
                  <el-option label="环境保护部" value="环境保护部" />
                  <el-option label="交通运输部" value="交通运输部" />
                  <el-option label="农业部" value="农业部" />
                  <el-option label="福建省政府" value="福建省政府" />
                  <el-option label="厦门市政府" value="厦门市政府" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="发布年份">
                <el-select v-model="policyFilter.year" placeholder="请选择发布年份">
                  <el-option label="2023年" value="2023" />
                  <el-option label="2024年" value="2024" />
                  <el-option label="2025年" value="2025" />
                  <el-option label="2026年" value="2026" />
                </el-select>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="filterPolicies">筛选</el-button>
                <el-button @click="resetPolicyFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        
        <!-- 政策法规列表 -->
        <el-card class="policies-card" v-loading="loading.policies">
          <template #header>
            <div class="card-header">
              <span>相关政策法规</span>
              <el-tag type="info">{{ filteredPolicies.length }}条政策</el-tag>
            </div>
          </template>
          <div class="policies-content">
            <div class="policy-item" v-for="policy in filteredPolicies" :key="policy.id">
              <el-card shadow="hover" class="policy-item-card">
                <div class="policy-header">
                  <div class="policy-type-badge" :class="policy.type">
                    {{ policy.type === 'law' ? '法律法规' : 
                       policy.type === 'regulation' ? '部门规章' : 
                       policy.type === 'local' ? '地方法规' : 
                       policy.type === 'policy' ? '政策文件' : '技术标准' }}
                  </div>
                  <div class="policy-title">{{ policy.title }}</div>
                  <div class="policy-date">{{ policy.issueDate }}</div>
                </div>
                <div class="policy-info">
                  <div class="policy-department">发布部门：{{ policy.department }}</div>
                  <div class="policy-status">状态：{{ policy.status === 'effective' ? '有效' : '失效' }}</div>
                </div>
                <div class="policy-summary">{{ policy.summary }}</div>
                <div class="policy-footer">
                  <el-button type="text" @click="viewPolicyDetail(policy)">查看详情</el-button>
                  <el-button type="text" @click="downloadPolicy(policy)">下载文件</el-button>
                </div>
              </el-card>
            </div>
          </div>
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="policyPageInfo.currentPage"
              v-model:page-size="policyPageInfo.pageSize"
              :page-sizes="[10, 20, 30]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="policyPageInfo.total"
              @size-change="handlePolicySizeChange"
              @current-change="handlePolicyCurrentChange"
            />
          </div>
        </el-card>
        
        <!-- 政策详情弹窗 -->
        <el-dialog
          v-model="policyDetailVisible"
          :title="currentPolicy.title || '政策详情'"
          width="70%"
          :close-on-click-modal="false"
        >
          <div v-if="currentPolicy" class="policy-detail-content">
            <div class="policy-detail-header">
              <div class="policy-type-badge" :class="currentPolicy.type">
                {{ currentPolicy.type === 'law' ? '法律法规' : 
                   currentPolicy.type === 'regulation' ? '部门规章' : 
                   currentPolicy.type === 'local' ? '地方法规' : 
                   currentPolicy.type === 'policy' ? '政策文件' : '技术标准' }}
              </div>
              <div class="policy-detail-title">{{ currentPolicy.title }}</div>
              <div class="policy-detail-meta">
                <div class="policy-detail-date">发布日期：{{ currentPolicy.issueDate }}</div>
                <div class="policy-detail-department">发布部门：{{ currentPolicy.department }}</div>
                <div class="policy-detail-status">状态：<span :class="currentPolicy.status">{{ currentPolicy.status === 'effective' ? '有效' : '失效' }}</span></div>
              </div>
            </div>
            
            <div class="policy-detail-content">
              <div class="policy-detail-summary">
                <h4>政策摘要：</h4>
                <p>{{ currentPolicy.summary }}</p>
              </div>
              
              <div class="policy-detail-body" v-if="currentPolicy.content">
                <h4>政策内容：</h4>
                <div v-html="currentPolicy.content"></div>
              </div>
              
              <div v-if="currentPolicy.keyPoints" class="policy-detail-key-points">
                <h4>重点内容：</h4>
                <ul>
                  <li v-for="(point, index) in currentPolicy.keyPoints" :key="index">{{ point }}</li>
                </ul>
              </div>
            </div>
            
            <div class="policy-detail-footer" v-if="currentPolicy.fileUrl">
              <el-button type="primary" @click="downloadPolicy(currentPolicy)">下载政策文件</el-button>
            </div>
          </div>
        </el-dialog>
      </div>
    </div>
    
    <!-- 页脚 -->
    <div class="page-footer">
      <div class="footer-content">
        <p>福建宁德智慧水产养殖综合管理系统 © 2026</p>
        <p>海洋环保，人人有责</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

import { ElMessage } from 'element-plus'
import { Refresh, ArrowDown, InfoFilled, Setting, SwitchButton, Upload, Location, User, Check, DataAnalysis, SoldOut, StarFilled, School, UserFilled, Document, Message } from '@element-plus/icons-vue'

// 当前激活的标签页
const activeTab = ref('status')

// 监听标签页变化，同步更新路由并实现按需加载
watch(() => activeTab.value, async (newVal) => {
  // 根据当前标签页加载对应数据
  switch (newVal) {
    case 'status':
      await getTrashStatusData()
      break
    case 'measures':
      await getMeasures()
      break
    case 'cases':
      await getSuccessCases()
      break
    case 'participation':
      await getVolunteerStats()
      break
    case 'news':
      await getNewsList()
      break
    case 'policies':
      await getPolicies()
      break
    case 'research':
      await getResearchList()
      break
  }
  // 这里可以根据需要更新路由参数
  // 例如: router.push({ name: 'trash-management', query: { tab: newVal } })
})

// 初始化时从路由参数获取标签页
onMounted(() => {
  // 如果路由中有标签页参数，则切换到对应标签页
  // const tab = route.query.tab
  // if (tab) {
  //   activeTab.value = tab
  // }
})

// 用户信息
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo')) || { username: 'admin' })

// 筛选条件
const filterForm = reactive({
  area: '',
  dateRange: [],
  trashType: '',
  density: '',
  status: ''
})

// 加载状态
const loading = reactive({
  status: false,
  measures: false,
  techniques: false,
  cases: false,
  participation: false,
  news: false,
  policies: false,
  research: false
})

// 核心指标
const metrics = reactive({
  totalWeight: 0,
  totalArea: 0,
  cleanedWeight: 0,
  cleanupRate: 0,
  dailyCleanup: 0,
  trashDensity: 0,
  recoveryRate: 0,
  recycledWeight: 0
})

// 治理措施
const measures = ref([])

// 治理技术
const techniques = ref([])
const activeTechnique = ref('')
const activeTechniqueTab = ref('')

// 治理成效指标
const effectMetrics = reactive({
  cleanupRate: 15.2,
  reductionRate: 23.5,
  recoveryRate: 45.8
})

// 治理措施详情
const showMeasureDetail = (measure) => {
  ElMessage.info(`查看治理措施详情：${measure.title}`)
  // 这里可以添加显示详情弹窗的逻辑
}

// 成功案例
const successCases = ref([])
const filteredCases = ref([])

// 案例筛选条件
const caseFilter = reactive({
  type: '',
  method: '',
  year: ''
})

// 案例详情
const caseDetailVisible = ref(false)
const currentCase = ref({})

// 案例筛选
const filterCases = () => {
  filteredCases.value = successCases.value.filter(caseItem => {
    let match = true
    
    // 按案例类型筛选
    if (caseFilter.type && caseFilter.type !== 'domestic' && caseFilter.type !== 'international') {
      match = match && caseItem.tags.includes(caseFilter.type)
    } else if (caseFilter.type) {
      match = match && caseItem.type === caseFilter.type
    }
    
    // 按治理方式筛选
    if (caseFilter.method) {
      match = match && caseItem.tags.includes(caseFilter.method)
    }
    
    // 按年份筛选
    if (caseFilter.year) {
      match = match && caseItem.date.includes(caseFilter.year)
    }
    
    return match
  })
}

// 重置案例筛选
const resetCaseFilter = () => {
  caseFilter.type = ''
  caseFilter.method = ''
  caseFilter.year = ''
  filteredCases.value = [...successCases.value]
}

// 查看案例详情
const viewCaseDetail = (caseItem) => {
  currentCase.value = caseItem
  caseDetailVisible.value = true
}

// 举报表单
const reportForm = reactive({
  type: '',
  location: '',
  description: '',
  images: [],
  contact: '',
  phone: ''
})
const reportRules = reactive({
  type: [{ required: true, message: '请选择举报类型', trigger: 'change' }],
  location: [{ required: true, message: '请输入举报地点', trigger: 'blur' }],
  description: [{ required: true, message: '请详细描述情况', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
})
const reportFormRef = ref(null)

// 志愿者统计
const volunteerStats = reactive({
  totalVolunteers: 0,
  totalActivities: 0,
  totalCleaned: 0,
  totalReports: 0
})

// 参与方式标签页
const activeParticipationTab = ref('report')

// 志愿者报名表单
const volunteerFormVisible = ref(false)
const volunteerForm = reactive({
  name: '',
  gender: '',
  age: '',
  phone: '',
  email: '',
  location: '',
  introduction: ''
})
const volunteerRules = reactive({
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }, { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }],
  location: [{ required: true, message: '请输入所在地区', trigger: 'blur' }],
  introduction: [{ required: true, message: '请简要介绍自己', trigger: 'blur' }]
})
const volunteerFormRef = ref(null)

// 互动活动
const activities = ref([
  {
    id: 1,
    title: '海滩垃圾清理活动',
    date: '2023-11-15',
    location: '厦门环岛路海滩',
    organizer: '厦门市海洋保护协会',
    participants: 125,
    description: '组织志愿者清理海滩垃圾，宣传海洋环境保护知识'
  },
  {
    id: 2,
    title: '海洋环保知识讲座',
    date: '2023-11-22',
    location: '厦门图书馆',
    organizer: '厦门大学生命科学学院',
    participants: 89,
    description: '邀请专家讲解海洋环保知识，提高公众环保意识'
  },
  {
    id: 3,
    title: '海洋垃圾监测活动',
    date: '2023-11-29',
    location: '厦门五缘湾',
    organizer: '厦门市海洋与渔业局',
    participants: 56,
    description: '组织志愿者参与海洋垃圾监测，收集科学数据'
  }
])

// 用户参与记录
const userRecords = ref([
  {
    id: 1,
    type: 'report',
    title: '海滩垃圾举报',
    date: '2023-11-10',
    status: 'approved',
    description: '举报厦门环岛路海滩发现大量塑料垃圾'
  },
  {
    id: 2,
    type: 'volunteer',
    title: '海滩垃圾清理活动',
    date: '2023-10-28',
    status: 'approved',
    description: '参与厦门环岛路海滩垃圾清理活动'
  },
  {
    id: 3,
    type: 'report',
    title: '海上漂浮垃圾举报',
    date: '2023-10-20',
    status: 'pending',
    description: '举报厦门海域发现大量漂浮垃圾'
  }
])

// 新闻资讯
const newsList = ref([])
const filteredNews = ref([])
const pageInfo = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 新闻筛选条件
const newsFilter = reactive({
  category: '',
  keyword: ''
})

// 新闻详情
const newsDetailVisible = ref(false)
const currentNews = ref({})

// 政策法规
const policies = ref([])
const filteredPolicies = ref([])
const policyPageInfo = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 政策法规筛选条件
const policyFilter = reactive({
  type: '',
  department: '',
  year: ''
})

// 政策详情
const policyDetailVisible = ref(false)
const currentPolicy = ref({})

// 科研进展
const researchList = ref([])
const filteredResearch = ref([])
const researchPageInfo = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 科研统计数据
const researchStats = reactive({
  totalPapers: 125,
  totalPatents: 38,
  totalProjects: 52,
  totalInstitutions: 47
})

// 科研筛选条件
const researchFilter = reactive({
  type: '',
  field: '',
  year: ''
})

// 科研详情
const researchDetailVisible = ref(false)
const currentResearch = ref({})

// 图表引用
const areaDistributionChartRef = ref(null)
const typePieChartRef = ref(null)
const trendChartRef = ref(null)
const densityChartRef = ref(null)
const researchFieldChartRef = ref(null)
let areaDistributionChart = null
let typePieChart = null
let trendChart = null
let densityChart = null
let researchFieldChart = null

// 初始化
onMounted(async () => {
  // 先初始化图表
  initCharts()
  // 然后加载数据，数据加载完成后会自动更新图表
  await initData()
  // 模拟实时数据更新
  startRealtimeUpdate()
})

// 初始化数据
const initData = async () => {
  try {
    // 只加载当前激活标签页的数据，提高初始加载速度
    switch (activeTab.value) {
      case 'status':
        await getTrashStatusData()
        await getTechniques() // 治理技术与垃圾现状紧密相关，一并加载
        break
      case 'measures':
        await getMeasures()
        await getTechniques() // 治理技术与治理措施紧密相关，一并加载
        break
      case 'cases':
        await getSuccessCases()
        break
      case 'participation':
        await getVolunteerStats()
        break
      case 'news':
        await getNewsList()
        break
      case 'policies':
        await getPolicies()
        break
      case 'research':
        await getResearchList()
        break
    }
  } catch (error) {
    console.error('初始化数据失败:', error)
  }
}

// 获取海漂垃圾现状数据
const getTrashStatusData = async () => {
  try {
    loading.status = true
    // 构建筛选参数
    const filterParams = {
      area: filterForm.area,
      startDate: filterForm.dateRange[0] || '',
      endDate: filterForm.dateRange[1] || '',
      trashType: filterForm.trashType,
      density: filterForm.density,
      status: filterForm.status
    }
    
    const res = await request({
      url: '/marine-supervision/trash-management/status',
      method: 'get',
      params: filterParams
    })
    
    if (res.code === 200) {
      const data = res.data
      
      // 确保数据存在
      const safeData = {
        metrics: data.metrics || {},
        areaDistribution: data.areaDistribution || { areas: [], weights: [] },
        typeDistribution: data.typeDistribution || [],
        trend: data.trend || { months: [], totalWeights: [], cleanedWeights: [] },
        densityDistribution: data.densityDistribution || { areas: [], densities: [] }
      }
      
      // 更新核心指标
      metrics.totalWeight = safeData.metrics.totalWeight || 0
      metrics.totalArea = safeData.metrics.totalArea || 0
      metrics.cleanedWeight = safeData.metrics.cleanedWeight || 0
      metrics.cleanupRate = safeData.metrics.cleanupRate || 0
      metrics.dailyCleanup = safeData.metrics.dailyCleanup || 0
      metrics.trashDensity = safeData.metrics.trashDensity || 0
      metrics.recoveryRate = safeData.metrics.recoveryRate || 0
      metrics.recycledWeight = safeData.metrics.recycledWeight || 0
      
      // 更新图表数据
      updateAreaDistributionChart(safeData.areaDistribution)
      updateTypePieChart(safeData.typeDistribution)
      updateTrendChart(safeData.trend)
      updateDensityDistributionChart(safeData.densityDistribution)
      
      ElMessage.success('数据加载成功')
    } else {
      ElMessage.error('数据加载失败: ' + (res.message || '未知错误'))
    }
  } catch (error) {
    console.error('获取垃圾现状数据失败:', error)
    ElMessage.error('数据加载失败，请检查网络连接')
  } finally {
    loading.status = false
  }
}

// 获取治理措施
const getMeasures = async () => {
  try {
    loading.measures = true
    import('@/utils/request').then(({ default: request }) => {
      request({
        url: '/marine-supervision/trash-management/measures',
        method: 'get'
      }).then(res => {
        if (res.code === 200) {
          measures.value = res.data
        }
      }).finally(() => {
        loading.measures = false
      })
    })
  } catch (error) {
    console.error('获取治理措施失败:', error)
    loading.measures = false
  }
}

// 获取治理技术
const getTechniques = async () => {
  try {
    loading.techniques = true
    import('@/utils/request').then(({ default: request }) => {
      request({
        url: '/marine-supervision/trash-management/techniques',
        method: 'get'
      }).then(res => {
        if (res.code === 200) {
          techniques.value = res.data
        }
      }).finally(() => {
        loading.techniques = false
      })
    })
  } catch (error) {
    console.error('获取治理技术失败:', error)
    loading.techniques = false
  }
}

// 获取成功案例
const getSuccessCases = async () => {
  try {
    loading.cases = true
    const res = await request({
      url: '/marine-supervision/trash-management/success-cases',
      method: 'get'
    })
    
    if (res.code === 200) {
      successCases.value = res.data
      // 初始化筛选结果
      filteredCases.value = [...successCases.value]
    }
  } catch (error) {
    console.error('获取成功案例失败:', error)
    loading.cases = false
  }
}

// 获取志愿者统计
const getVolunteerStats = async () => {
  try {
    loading.participation = true
    import('@/utils/request').then(({ default: request }) => {
      request({
        url: '/marine-supervision/trash-management/volunteer-stats',
        method: 'get'
      }).then(res => {
        if (res.code === 200) {
          const data = res.data
          volunteerStats.totalVolunteers = data.totalVolunteers
          volunteerStats.totalActivities = data.totalActivities
          volunteerStats.totalCleaned = data.totalCleaned
        }
      }).finally(() => {
        loading.participation = false
      })
    })
  } catch (error) {
    console.error('获取志愿者统计失败:', error)
    loading.participation = false
  }
}

// 获取新闻资讯
const getNewsList = async () => {
  try {
    loading.news = true
    import('@/utils/request').then(({ default: request }) => {
      request({
        url: '/marine-supervision/trash-management/news',
        method: 'get',
        params: {
          pageNum: pageInfo.currentPage,
          pageSize: pageInfo.pageSize
        }
      }).then(res => {
        if (res.code === 200) {
          newsList.value = res.data.newsList
          filteredNews.value = [...res.data.newsList]
          pageInfo.total = res.data.total
        }
      }).finally(() => {
        loading.news = false
      })
    })
  } catch (error) {
    console.error('获取新闻资讯失败:', error)
    loading.news = false
  }
}

// 新闻筛选
const filterNews = () => {
  filteredNews.value = newsList.value.filter(news => {
    let match = true
    
    // 按分类筛选
    if (newsFilter.category) {
      match = match && news.category === newsFilter.category
    }
    
    // 按关键词筛选
    if (newsFilter.keyword) {
      const keyword = newsFilter.keyword.toLowerCase()
      match = match && (
        news.title.toLowerCase().includes(keyword) || 
        news.summary.toLowerCase().includes(keyword) ||
        news.content.toLowerCase().includes(keyword)
      )
    }
    
    return match
  })
}

// 重置新闻筛选
const resetNewsFilter = () => {
  newsFilter.category = ''
  newsFilter.keyword = ''
  filteredNews.value = [...newsList.value]
}

// 获取政策法规
const getPolicies = async () => {
  try {
    loading.policies = true
    import('@/utils/request').then(({ default: request }) => {
      request({
        url: '/marine-supervision/trash-management/policies',
        method: 'get',
        params: {
          pageNum: policyPageInfo.currentPage,
          pageSize: policyPageInfo.pageSize
        }
      }).then(res => {
        if (res.code === 200) {
          policies.value = res.data.policies
          filteredPolicies.value = [...res.data.policies]
          policyPageInfo.total = res.data.total
        }
      }).finally(() => {
        loading.policies = false
      })
    })
  } catch (error) {
    console.error('获取政策法规失败:', error)
    loading.policies = false
  }
}

// 获取科研进展
const getResearchList = async () => {
  try {
    loading.research = true
    import('@/utils/request').then(({ default: request }) => {
      request({
        url: '/marine-supervision/trash-management/research',
        method: 'get',
        params: {
          pageNum: researchPageInfo.currentPage,
          pageSize: researchPageInfo.pageSize
        }
      }).then(res => {
        if (res.code === 200) {
          researchList.value = res.data.researchList
          filteredResearch.value = [...res.data.researchList]
          researchPageInfo.total = res.data.total
        }
      }).finally(() => {
        loading.research = false
      })
    })
  } catch (error) {
    console.error('获取科研进展失败:', error)
    loading.research = false
  }
}

// 科研筛选
const filterResearch = () => {
  filteredResearch.value = researchList.value.filter(research => {
    let match = true
    
    // 按研究类型筛选
    if (researchFilter.type) {
      match = match && research.type === researchFilter.type
    }
    
    // 按研究领域筛选
    if (researchFilter.field) {
      match = match && research.tags.includes(researchFilter.field)
    }
    
    // 按年份筛选
    if (researchFilter.year) {
      match = match && research.date.includes(researchFilter.year)
    }
    
    return match
  })
}

// 重置科研筛选
const resetResearchFilter = () => {
  researchFilter.type = ''
  researchFilter.field = ''
  researchFilter.year = ''
  filteredResearch.value = [...researchList.value]
}

// 下载科研论文
const downloadResearch = (research) => {
  ElMessage.info(`正在下载论文：${research.title}`)
  // 这里可以添加下载逻辑
}

// 科研进展分页处理
const handleResearchSizeChange = (size) => {
  researchPageInfo.pageSize = size
  getResearchList()
}

const handleResearchCurrentChange = (currentPage) => {
  researchPageInfo.currentPage = currentPage
  getResearchList()
}

// 查看科研进展详情
const viewResearchDetail = (research) => {
  currentResearch.value = research
  researchDetailVisible.value = true
}

// 初始化研究领域分布图表
const initResearchFieldChart = () => {
  if (researchFieldChartRef.value) {
    researchFieldChart = echarts.init(researchFieldChartRef.value)
    researchFieldChart.setOption({
      title: {
        text: '研究领域分布',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)\n点击查看详细研究进展'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        type: 'scroll'
      },
      series: [
        {
          name: '研究领域',
          type: 'pie',
          radius: '50%',
          data: [
            { name: '垃圾监测', value: 25 },
            { name: '垃圾溯源', value: 18 },
            { name: '清理技术', value: 32 },
            { name: '资源回收', value: 20 },
            { name: '环境影响', value: 15 },
            { name: '政策制定', value: 10 }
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
    
    // 添加点击事件，用于查看该研究领域的详细进展
    researchFieldChart.on('click', function(params) {
      ElMessage.info(`正在加载${params.name}领域的详细研究进展...`)
      // 这里可以添加加载该研究领域详细信息的逻辑
      // 例如：loadResearchFieldDetail(params.name)
    })
  }
}

// 更新研究领域分布图表
const updateResearchFieldChart = (data) => {
  if (researchFieldChart && data) {
    researchFieldChart.setOption({
      series: [
        {
          data: data
        }
      ]
    })
  }
}

// 初始化图表
const initCharts = () => {
  // 区域分布地图
  if (areaDistributionChartRef.value) {
    areaDistributionChart = echarts.init(areaDistributionChartRef.value)
    areaDistributionChart.setOption({
      title: {
        text: '海漂垃圾区域分布',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}吨\n点击查看详细分布'
      },
      visualMap: {
        type: 'continuous',
        left: 'left',
        bottom: '10%',
        min: 0,
        max: 500,
        text: ['高', '低'],
        calculable: true,
        inRange: {
          color: ['#e0f3ff', '#165DFF']
        }
      },
      series: [
        {
          name: '垃圾量(吨)',
          type: 'map',
          map: 'china',
          roam: true,
          emphasis: {
            label: {
              show: true
            },
            itemStyle: {
              areaColor: '#3175FF'
            }
          },
          data: []
        }
      ]
    })
    
    // 添加点击事件，用于查看详细的区域分布
    areaDistributionChart.on('click', function(params) {
      ElMessage.info(`正在加载${params.name}的详细垃圾分布数据...`)
      // 这里可以添加加载该区域详细数据的逻辑
      // 例如：loadAreaDetailData(params.name)
    })
  }
  
  // 种类占比环形图
  if (typePieChartRef.value) {
    typePieChart = echarts.init(typePieChartRef.value)
    typePieChart.setOption({
      title: {
        text: '垃圾种类占比',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)\n点击查看详细信息'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        type: 'scroll',
        formatter: function(name) {
          const data = typePieChart.getOption().series[0].data
          const item = data.find(item => item.name === name)
          return `${name}: ${item ? item.d + '%' : ''}`
        }
      },
      series: [
        {
          name: '垃圾种类',
          type: 'pie',
          radius: ['40%', '70%'], // 环形图
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold'
            },
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          labelLine: {
            show: false
          },
          data: [],
          select: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
    
    // 添加点击事件，用于查看该类型垃圾的详细信息
    typePieChart.on('click', function(params) {
      ElMessage.info(`正在加载${params.name}垃圾的详细信息...`)
      // 这里可以添加加载该类型垃圾详细信息的逻辑
      // 例如：loadTrashTypeDetail(params.name)
      // 也可以根据垃圾类型更新其他图表的数据
      // 例如：filterByTrashType(params.name)
    })
  }
  
  // 数量趋势图表
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      title: {
        text: '垃圾数量变化趋势',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'cross',
          label: {
            backgroundColor: '#6a7985'
          }
        }
      },
      legend: {
        data: ['垃圾总量', '已清理量'],
        top: '10%',
        selectedMode: 'multiple',
        formatter: function(name) {
          return name + ' (可点击切换显示/隐藏)'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        containLabel: true
      },
      toolbox: {
        feature: {
          saveAsImage: {},
          dataZoom: {
            yAxisIndex: 'none'
          },
          restore: {},
          magicType: {
            type: ['line', 'bar']
          }
        }
      },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          start: 0,
          end: 100,
          bottom: '5%'
        }
      ],
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: [],
        axisLabel: {
          interval: 0,
          rotate: 30
        }
      },
      yAxis: {
        type: 'value',
        name: '垃圾量(吨)',
        splitLine: {
          lineStyle: {
            type: 'dashed'
          }
        }
      },
      series: [
        {
          name: '垃圾总量',
          type: 'line',
          data: [],
          itemStyle: {
            color: '#f56c6c'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
              { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
            ])
          },
          markPoint: {
            data: [
              { type: 'max', name: '最大值' },
              { type: 'min', name: '最小值' }
            ]
          },
          markLine: {
            data: [
              { type: 'average', name: '平均值' }
            ]
          }
        },
        {
          name: '已清理量',
          type: 'line',
          data: [],
          itemStyle: {
            color: '#67c23a'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
            ])
          },
          markPoint: {
            data: [
              { type: 'max', name: '最大值' },
              { type: 'min', name: '最小值' }
            ]
          },
          markLine: {
            data: [
              { type: 'average', name: '平均值' }
            ]
          }
        }
      ]
    })
    
    // 添加点击事件，用于查看特定时间点的详细数据
    trendChart.on('click', function(params) {
      const timePoint = params.name
      const value = params.value
      ElMessage.info(`正在加载${timePoint}的详细垃圾数据...`)
      // 这里可以添加加载该时间点详细数据的逻辑
      // 例如：loadTrendDetail(timePoint)
    })
  }
  
  // 垃圾密度热力图
  if (densityChartRef.value) {
    densityChart = echarts.init(densityChartRef.value)
    densityChart.setOption({
      title: {
        text: '垃圾密度分布热力图',
        left: 'center'
      },
      tooltip: {
        position: 'top',
        formatter: function(params) {
          return `${params.name}: ${params.value[2]} kg/㎡`
        }
      },
      grid: {
        height: '50%',
        top: '10%'
      },
      visualMap: {
        min: 0,
        max: 10,
        calculable: true,
        orient: 'horizontal',
        left: 'center',
        bottom: '5%',
        text: ['高', '低'],
        inRange: {
          color: ['#e0f3ff', '#165DFF']
        }
      },
      xAxis: {
        type: 'category',
        data: [],
        splitArea: {
          show: true
        }
      },
      yAxis: {
        type: 'category',
        data: [],
        splitArea: {
          show: true
        }
      },
      series: [
        {
          name: '垃圾密度',
          type: 'heatmap',
          data: [],
          label: {
            show: true
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
    
    // 添加点击事件，用于查看特定位置的详细垃圾密度数据
    densityChart.on('click', function(params) {
      const position = params.name
      const density = params.value[2]
      ElMessage.info(`正在加载位置${position}的详细垃圾密度数据...`)
      // 这里可以添加加载该位置详细密度数据的逻辑
      // 例如：loadDensityDetail(position)
    })
  }
  
  // 研究领域分布图表
  initResearchFieldChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    areaDistributionChart?.resize()
    typePieChart?.resize()
    trendChart?.resize()
    densityChart?.resize()
    researchFieldChart?.resize()
  })
}

// 更新区域分布地图
const updateAreaDistributionChart = (data) => {
  if (areaDistributionChart) {
    // 使用默认数据作为备选
    const defaultData = {
      areas: ['福建省', '浙江省', '广东省', '山东省', '江苏省'],
      weights: [120, 90, 150, 80, 100]
    }
    const useData = data || defaultData
    
    // 将原始数据转换为地图所需格式
    const mapData = useData.areas.map((area, index) => ({
      name: area,
      value: useData.weights[index]
    }))
    areaDistributionChart.setOption({
      visualMap: {
        max: Math.max(...useData.weights)
      },
      series: [
        {
          data: mapData
        }
      ]
    })
  }
}

// 更新种类占比图表
const updateTypePieChart = (data) => {
  if (typePieChart) {
    // 使用默认数据作为备选
    const defaultData = [
      { name: '塑料垃圾', value: 45 },
      { name: '渔业垃圾', value: 20 },
      { name: '生活垃圾', value: 15 },
      { name: '工业垃圾', value: 10 },
      { name: '其他垃圾', value: 10 }
    ]
    const useData = data && data.length > 0 ? data : defaultData
    
    typePieChart.setOption({
      series: [
        {
          data: useData
        }
      ]
    })
  }
}

// 更新趋势图表
const updateTrendChart = (data) => {
  if (trendChart) {
    // 使用默认数据作为备选
    const defaultData = {
      months: ['2023-01', '2023-02', '2023-03', '2023-04', '2023-05', '2023-06'],
      totalWeights: [120, 150, 130, 180, 160, 200],
      cleanedWeights: [80, 100, 90, 120, 110, 140]
    }
    const useData = data || defaultData
    
    trendChart.setOption({
      xAxis: {
        data: useData.months
      },
      series: [
        {
          data: useData.totalWeights
        },
        {
          data: useData.cleanedWeights
        }
      ]
    })
  }
}

// 更新垃圾密度热力图
const updateDensityDistributionChart = (data) => {
  if (densityChart) {
    // 使用默认数据作为备选
    const defaultData = {
      areas: ['区域1', '区域2', '区域3', '区域4', '区域5', '区域6', '区域7', '区域8', '区域9', '区域10'],
      densities: [2.5, 4.8, 1.2, 6.7, 3.9, 5.1, 2.3, 7.4, 4.2, 1.8]
    }
    const useData = data || defaultData
    
    // 将原始数据转换为热力图所需格式
    const heatmapData = []
    const areas = useData.areas || []
    const densities = useData.densities || []
    
    // 创建网格数据
    const rows = 5 // 行数
    const cols = Math.ceil(areas.length / rows) // 列数
    
    areas.forEach((area, index) => {
      const col = index % cols
      const row = Math.floor(index / cols)
      heatmapData.push([col, row, densities[index] || 0])
    })
    
    // 生成列名和行名
    const xAxisData = Array.from({ length: cols }, (_, i) => `区域组${i + 1}`)
    const yAxisData = Array.from({ length: rows }, (_, i) => `第${i + 1}行`)
    
    densityChart.setOption({
      xAxis: {
        data: xAxisData
      },
      yAxis: {
        data: yAxisData
      },
      visualMap: {
        max: Math.max(...densities)
      },
      series: [
        {
          data: heatmapData
        }
      ]
    })
  }
}

// 查询数据
const handleQuery = () => {
  try {
    // 实际项目中应根据筛选条件查询数据
    getTrashStatusData()
  } catch (error) {
    console.error('查询数据失败:', error)
  }
}

// 重置筛选条件
const handleReset = () => {
  filterForm.area = ''
  filterForm.dateRange = []
  filterForm.trashType = ''
  filterForm.density = ''
  filterForm.status = ''
  handleQuery()
}

// 刷新数据
const refreshData = () => {
  initData()
}

// 提交举报
const submitReport = () => {
  try {
    console.log('提交举报:', reportForm)
    ElMessage.success('举报提交成功，感谢您的参与！')
    resetReport()
  } catch (error) {
    console.error('提交举报失败:', error)
    ElMessage.error('举报提交失败，请重试')
  }
}

// 重置举报表单
const resetReport = () => {
  reportForm.type = ''
  reportForm.location = ''
  reportForm.description = ''
  reportForm.images = []
  reportForm.contact = ''
  reportForm.phone = ''
  if (reportFormRef.value) {
    reportFormRef.value.resetFields()
  }
}

// 加入志愿者
const showVolunteerForm = () => {
  volunteerFormVisible.value = true
}

// 提交志愿者报名
const submitVolunteerForm = () => {
  try {
    if (volunteerFormRef.value) {
      volunteerFormRef.value.validate((valid) => {
        if (valid) {
          console.log('提交志愿者报名:', volunteerForm)
          ElMessage.success('志愿者报名提交成功，我们会尽快与您联系！')
          volunteerFormVisible.value = false
          resetVolunteerForm()
        }
      })
    }
  } catch (error) {
    console.error('提交志愿者报名失败:', error)
    ElMessage.error('志愿者报名提交失败，请重试')
  }
}

// 重置志愿者报名表单
const resetVolunteerForm = () => {
  volunteerForm.name = ''
  volunteerForm.gender = ''
  volunteerForm.age = ''
  volunteerForm.phone = ''
  volunteerForm.email = ''
  volunteerForm.location = ''
  volunteerForm.introduction = ''
  if (volunteerFormRef.value) {
    volunteerFormRef.value.resetFields()
  }
}

// 查看参与记录详情
const viewRecordDetail = (record) => {
  console.log('查看参与记录详情:', record)
  ElMessage.info('参与记录详情查看功能开发中...')
}

// 查看新闻详情
const viewNewsDetail = (news) => {
  currentNews.value = news
  newsDetailVisible.value = true
}

// 政策法规筛选
const filterPolicies = () => {
  filteredPolicies.value = policies.value.filter(policy => {
    let match = true
    
    // 按政策类型筛选
    if (policyFilter.type) {
      match = match && policy.type === policyFilter.type
    }
    
    // 按发布部门筛选
    if (policyFilter.department) {
      match = match && policy.department === policyFilter.department
    }
    
    // 按发布年份筛选
    if (policyFilter.year) {
      match = match && policy.issueDate.includes(policyFilter.year)
    }
    
    return match
  })
}

// 重置政策法规筛选
const resetPolicyFilter = () => {
  policyFilter.type = ''
  policyFilter.department = ''
  policyFilter.year = ''
  filteredPolicies.value = [...policies.value]
}

// 查看政策详情
const viewPolicyDetail = (policy) => {
  currentPolicy.value = policy
  policyDetailVisible.value = true
}

// 下载政策文件
const downloadPolicy = (policy) => {
  if (policy.fileUrl) {
    // 创建下载链接
    const link = document.createElement('a')
    link.href = policy.fileUrl
    link.download = policy.title + '.pdf' // 假设文件是 PDF 格式
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    ElMessage.success('文件下载开始！')
  } else {
    ElMessage.warning('该政策没有可下载的文件')
  }
}

// 分页处理 - 新闻
const handleSizeChange = (size) => {
  pageInfo.pageSize = size
  getNewsList()
}

const handleCurrentChange = (current) => {
  pageInfo.currentPage = current
  getNewsList()
}

// 分页处理 - 政策法规
const handlePolicySizeChange = (size) => {
  policyPageInfo.pageSize = size
  getPolicies()
}

const handlePolicyCurrentChange = (current) => {
  policyPageInfo.currentPage = current
  getPolicies()
}

// 实时数据更新
const startRealtimeUpdate = () => {
  // 每30秒更新一次数据
  setInterval(() => {
    getTrashStatusData()
  }, 30000)
}
</script>

<style scoped>
.trash-management-container {
  padding: 20px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 3px solid #165DFF;
  background: rgba(255, 255, 255, 0.8);
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.nav-tabs {
  margin-bottom: 25px;
  background: rgba(255, 255, 255, 0.9);
  padding: 10px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tab-label .el-icon {
  font-size: 16px;
  color: inherit;
}

.nav-tabs .el-tabs__item {
  padding: 12px 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.nav-tabs .el-tabs__item.is-active {
  background-color: #165DFF;
  color: white;
}

.nav-tabs .el-tabs__item:hover {
  color: #165DFF;
  background-color: rgba(22, 93, 255, 0.1);
}

.main-content {
  background-color: #fff;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
}

.main-content:hover {
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.15);
}

/* 宣传横幅 */
.hero-banner {
  background: linear-gradient(135deg, #165DFF 0%, #0F48D3 100%);
  color: white;
  border-radius: 16px;
  padding: 60px 40px;
  margin-bottom: 30px;
  box-shadow: 0 8px 30px rgba(22, 93, 255, 0.3);
  position: relative;
  overflow: hidden;
}

.hero-banner::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 80%;
  height: 200%;
  background: rgba(255, 255, 255, 0.05);
  transform: rotate(15deg);
  border-radius: 50%;
}

.banner-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.banner-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 15px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.banner-subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.banner-stats {
  display: flex;
  justify-content: center;
  gap: 50px;
  flex-wrap: wrap;
}

.banner-stat {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 5px;
  color: #FFD700;
}

.stat-label {
  font-size: 14px;
  opacity: 0.8;
}

/* 自定义按钮 */
.custom-button {
  background: linear-gradient(135deg, #165DFF 0%, #0F48D3 100%);
  border: none;
  border-radius: 8px;
  padding: 10px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.custom-button:hover {
  background: linear-gradient(135deg, #0F48D3 0%, #0A38A6 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(22, 93, 255, 0.4);
}

/* 垃圾现状区域 */
.status-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.metrics-content {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 10px;
}

.metric-item {
  text-align: center;
  padding: 30px 20px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  min-width: 180px;
  flex: 1;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid rgba(22, 93, 255, 0.1);
}

.metric-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(22, 93, 255, 0.2);
  border-color: rgba(22, 93, 255, 0.3);
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
  color: #165DFF;
  margin-bottom: 8px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.metric-label {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.visualization-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
  margin-top: 10px;
}

.row {
  display: flex;
  gap: 25px;
  flex-wrap: wrap;
}

.col-6 {
  flex: 1;
  min-width: 400px;
}

.col-12 {
  width: 100%;
}

.chart-card {
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid rgba(22, 93, 255, 0.1);
}

.chart-card:hover {
  box-shadow: 0 8px 25px rgba(22, 93, 255, 0.15);
  border-color: rgba(22, 93, 255, 0.3);
}

.chart-container {
  height: 350px;
  padding: 10px;
}

/* 治理措施区域 */
.measures-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.measures-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
  margin-top: 10px;
}

.measure-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 30px 25px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid rgba(22, 93, 255, 0.1);
}

.measure-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(22, 93, 255, 0.2);
  border-color: rgba(22, 93, 255, 0.3);
}

.measure-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.measure-icon {
  font-size: 36px;
  margin-right: 15px;
  color: #165DFF;
}

.measure-title {
  font-size: 18px;
  font-weight: 700;
  color: #1E293B;
}

.measure-description {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
  flex: 1;
}

.techniques-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 10px;
}

.technique-detail {
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  margin-top: 10px;
}

.technique-advantages {
  margin-top: 15px;
  background: #ffffff;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #165DFF;
}

.technique-advantages h4 {
  font-size: 16px;
  font-weight: 600;
  color: #165DFF;
  margin-bottom: 10px;
}

.technique-advantages ul {
  padding-left: 20px;
}

.technique-advantages li {
  color: #475569;
  margin-bottom: 5px;
  line-height: 1.5;
}

/* 成功案例区域 */
.cases-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.case-item {
  display: flex;
  height: 100%;
  gap: 30px;
  padding: 30px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid rgba(22, 93, 255, 0.1);
}

.case-item:hover {
  box-shadow: 0 8px 25px rgba(22, 93, 255, 0.15);
  border-color: rgba(22, 93, 255, 0.3);
}

.case-image {
  flex: 1;
  max-width: 400px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.case-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.case-item:hover .case-image img {
  transform: scale(1.05);
}

.case-info {
  flex: 2;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.case-title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 15px;
  color: #1E293B;
}

.case-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #E2E8F0;
}

.case-location, .case-date {
  font-size: 14px;
  color: #475569;
  display: flex;
  align-items: center;
  gap: 5px;
}

.case-description {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 30px;
  color: #475569;
  flex: 1;
}

.el-button[type="primary"][size="small"] {
  background: linear-gradient(135deg, #165DFF 0%, #0F48D3 100%);
  border: none;
  border-radius: 6px;
  padding: 8px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.el-button[type="primary"][size="small"]:hover {
  background: linear-gradient(135deg, #0F48D3 0%, #0A38A6 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(22, 93, 255, 0.4);
}

/* 公众参与区域 */
.participation-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.report-card, .volunteer-card {
  height: 100%;
}

.volunteer-info {
  text-align: center;
  padding: 20px;
}

.volunteer-info h3 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #67c23a;
}

.volunteer-info p {
  font-size: 16px;
  margin-bottom: 30px;
  line-height: 1.5;
  color: #606266;
}

.volunteer-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #67c23a;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

/* 新闻资讯区域 */
.news-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.news-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.news-item-card {
  height: 100%;
}

.news-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.news-title {
  font-size: 16px;
  font-weight: bold;
  flex: 1;
}

.news-date {
  font-size: 12px;
  color: #909399;
}

.news-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 10px;
}

.news-footer {
  text-align: right;
}

/* 政策法规区域 */
.policies-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.policies-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.policy-item-card {
  height: 100%;
}

.policy-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.policy-title {
  font-size: 16px;
  font-weight: bold;
  flex: 1;
}

.policy-date {
  font-size: 12px;
  color: #909399;
}

.policy-info {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.policy-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 10px;
}

.policy-footer {
  text-align: right;
}

/* 分页样式 */
.pagination-container {
  margin-top: 20px;
  text-align: right;
}

/* 页脚样式 */
.page-footer {
  margin-top: 30px;
  text-align: center;
  padding: 20px;
  background-color: #f0f9eb;
  border-radius: 8px;
}

.footer-content {
  font-size: 14px;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .trash-management-container {
    padding: 15px;
  }
  
  .hero-banner {
    padding: 40px 30px;
  }
  
  .banner-title {
    font-size: 36px;
  }
  
  .col-6 {
    min-width: 350px;
  }
  
  .measures-content {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
}

@media (max-width: 768px) {
  .trash-management-container {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .hero-banner {
    padding: 30px 20px;
  }
  
  .banner-title {
    font-size: 28px;
  }
  
  .banner-subtitle {
    font-size: 16px;
    margin-bottom: 25px;
  }
  
  .banner-stats {
    gap: 30px;
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .col-6 {
    min-width: 100%;
  }
  
  .row {
    flex-direction: column;
    gap: 20px;
  }
  
  .metrics-content {
    flex-wrap: wrap;
    gap: 15px;
  }
  
  .metric-item {
    min-width: 140px;
    padding: 20px 15px;
    flex: 1;
  }
  
  .metric-value {
    font-size: 24px;
  }
  
  .chart-container {
    height: 300px;
  }
  
  .measures-content {
    grid-template-columns: 1fr;
  }
  
  .case-item {
    flex-direction: column;
  }
  
  .case-image {
    max-width: 100%;
    height: 200px;
  }
  
  .case-info {
    padding: 20px;
  }
  
  .volunteer-stats {
    flex-direction: column;
    gap: 20px;
  }
  
  .policy-info {
    flex-direction: column;
    gap: 5px;
  }
  
  .research-institution {
    flex-direction: column;
    gap: 5px;
  }
  
  .pagination-container {
    text-align: center;
  }
}

@media (max-width: 480px) {
  .dashboard-container {
    padding: 5px;
  }
  
  .nav-tabs {
    overflow-x: auto;
  }
  
  .el-tabs__header {
    width: max-content;
  }
  
  .el-tabs__item {
    min-width: 80px;
    font-size: 13px;
  }
  
  .hero-banner {
    padding: 25px 15px;
  }
  
  .banner-title {
    font-size: 24px;
  }
  
  .banner-subtitle {
    font-size: 14px;
    margin-bottom: 20px;
  }
  
  .banner-stats {
    gap: 20px;
  }
  
  .stat-number {
    font-size: 24px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .metric-item {
    min-width: 120px;
    padding: 15px 10px;
  }
  
  .metric-value {
    font-size: 20px;
  }
  
  .metric-label {
    font-size: 12px;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .case-image {
    height: 150px;
  }
  
  .case-title {
    font-size: 18px;
  }
  
  .volunteer-card h3 {
    font-size: 18px;
  }
  
  .filter-form {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .el-form-item {
    width: 100%;
  }
  
  .el-form-item__content {
    width: 100%;
  }
  
  .page-footer {
    padding: 15px;
  }
  
  .footer-content {
    font-size: 12px;
  }
  
  /* 科研进展响应式样式 */
  .research-content {
    grid-template-columns: 1fr;
  }
  
  .research-metrics {
    flex-direction: column;
    gap: 10px;
  }
}

/* 科研进展样式 */
.research-section {
  padding: 0 20px;
}

.research-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-top: 5px;
}

.research-chart-card {
  margin-top: 20px;
}

.filter-card {
  margin-top: 20px;
}

.filter-content {
  padding: 10px 0;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.research-card {
  margin-top: 20px;
}

.research-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.research-item-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.research-header {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.research-type-badge {
  align-self: flex-start;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
  color: #fff;
}

.research-type-badge.basic {
  background-color: #409eff;
}

.research-type-badge.applied {
  background-color: #67c23a;
}

.research-type-badge.technology {
  background-color: #e6a23c;
}

.research-type-badge.policy {
  background-color: #f56c6c;
}

.research-type-badge.case {
  background-color: #909399;
}

.research-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.research-date {
  font-size: 12px;
  color: #909399;
}

.research-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 15px;
}

.research-institution,
.research-authors {
  font-size: 14px;
}

.institution-label,
.authors-label {
  font-weight: bold;
  color: #606266;
}

.institution-name,
.authors-name {
  color: #303133;
}

.research-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 15px;
}

.research-summary {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  margin-bottom: 15px;
  flex-grow: 1;
}

.research-metrics {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  font-size: 14px;
}

.metric-item {
  color: #606266;
}

.metric-value {
  font-weight: bold;
  color: #409eff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 科研详情弹窗 */
.research-detail-content {
  padding: 20px 0;
}

.detail-header {
  margin-bottom: 20px;
}

.detail-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.detail-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #909399;
}

.detail-authors,
.detail-institution {
  font-size: 14px;
  margin-bottom: 10px;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 20px;
}

.innovation-list {
  padding-left: 20px;
  line-height: 1.8;
}

.innovation-list li {
  margin-bottom: 10px;
  color: #606266;
}

/* 公众参与区域 */
.participation-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.participation-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
  flex-wrap: wrap;
  gap: 20px;
}

.participation-stats .stat-item {
  text-align: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  min-width: 150px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.participation-stats .stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.participation-stats .stat-label {
  font-size: 14px;
  color: #666;
}

.participation-tabs {
  margin-bottom: 25px;
}

.report-card, .volunteer-card, .activities-card, .records-card {
  margin-bottom: 25px;
}

.report-content {
  max-width: 800px;
  margin: 0 auto;
}

.form-help {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.volunteer-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.volunteer-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.volunteer-benefits, .volunteer-requirements {
  background: rgba(240, 249, 235, 0.5);
  padding: 20px;
  border-radius: 12px;
  border-left: 4px solid #67c23a;
}

.volunteer-benefits h4, .volunteer-requirements h4 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #67c23a;
  font-size: 16px;
  font-weight: 600;
}

.benefit-list, .requirement-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.benefit-list li, .requirement-list li {
  margin-bottom: 10px;
  color: #555;
  display: flex;
  align-items: center;
  gap: 8px;
}

.benefit-list li .el-icon, .requirement-list li .el-icon {
  color: #67c23a;
}

.activities-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.activity-item-card {
  transition: all 0.3s ease;
}

.activity-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.activity-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
}

.activity-date {
  font-size: 14px;
  color: #409eff;
  font-weight: 500;
}

.activity-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
  color: #666;
  font-size: 14px;
}

.activity-info div {
  display: flex;
  align-items: center;
  gap: 5px;
}

.activity-description {
  color: #555;
  line-height: 1.6;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-footer {
  display: flex;
  justify-content: flex-end;
}

.records-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.record-item-card {
  transition: all 0.3s ease;
}

.record-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.record-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 15px;
}

.record-type {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  width: fit-content;
}

.record-type.report {
  background: #fef0f0;
  color: #f56c6c;
}

.record-type.volunteer {
  background: #ecf5ff;
  color: #409eff;
}

.record-type.participation {
  background: #f0f9eb;
  color: #67c23a;
}

.record-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.record-date {
  font-size: 12px;
  color: #909399;
}

.record-status {
  margin-bottom: 15px;
}

.record-description {
  color: #555;
  line-height: 1.6;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.record-footer {
  display: flex;
  justify-content: flex-end;
}

.volunteer-form-content {
  max-height: 600px;
  overflow-y: auto;
}

/* 政策法规区域 */
.policies-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.policies-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 20px;
}

.policy-item-card {
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.policy-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.policy-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 15px;
}

.policy-type-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  width: fit-content;
  color: #fff;
}

.policy-type-badge.law {
  background: #409eff;
}

.policy-type-badge.regulation {
  background: #67c23a;
}

.policy-type-badge.local {
  background: #e6a23c;
}

.policy-type-badge.policy {
  background: #f56c6c;
}

.policy-type-badge.standard {
  background: #909399;
}

.policy-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
}

.policy-date {
  font-size: 12px;
  color: #909399;
}

.policy-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  color: #606266;
}

.policy-department {
  flex: 1;
}

.policy-status {
  color: #67c23a;
}

.policy-status.effective {
  color: #67c23a;
}

.policy-status.invalid {
  color: #f56c6c;
}

.policy-summary {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  margin-bottom: 15px;
  flex-grow: 1;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.policy-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
}

/* 政策详情弹窗 */
.policy-detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.policy-detail-header {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.policy-detail-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  line-height: 1.4;
  margin-bottom: 15px;
}

.policy-detail-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #909399;
  flex-wrap: wrap;
}

.policy-detail-summary {
  margin-bottom: 25px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
}

.policy-detail-body {
  margin-bottom: 25px;
}

.policy-detail-key-points {
  margin-bottom: 25px;
}

.policy-detail-key-points ul {
  margin-left: 20px;
  padding-left: 0;
}

.policy-detail-key-points li {
  margin-bottom: 10px;
  line-height: 1.6;
  color: #303133;
}

/* 新闻资讯区域 */
.news-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.filter-card {
  margin-bottom: 25px;
}

.filter-content {
  padding: 10px 0;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.news-card {
  margin-bottom: 25px;
}

.news-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.news-item-card {
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.news-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.news-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 15px;
}

.news-category {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  width: fit-content;
  color: #fff;
}

.news-category.policy {
  background: #409eff;
}

.news-category.technology {
  background: #67c23a;
}

.news-category.activity {
  background: #e6a23c;
}

.news-category.media {
  background: #f56c6c;
}

.news-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
}

.news-date {
  font-size: 12px;
  color: #909399;
}

.news-summary {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  margin-bottom: 15px;
  flex-grow: 1;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-footer {
  display: flex;
  justify-content: flex-end;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 新闻详情弹窗 */
.news-detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.news-detail-header {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.news-detail-category {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  width: fit-content;
}

.news-detail-category.policy {
  background: #409eff;
}

.news-detail-category.technology {
  background: #67c23a;
}

.news-detail-category.activity {
  background: #e6a23c;
}

.news-detail-category.media {
  background: #f56c6c;
}

.news-detail-title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  line-height: 1.4;
}

.news-detail-date {
  font-size: 14px;
  color: #909399;
}

.news-detail-content {
  margin-bottom: 20px;
}

.news-detail-image {
  margin-bottom: 20px;
}

.news-detail-image img {
  width: 100%;
  border-radius: 8px;
}

.news-detail-text {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
}

.news-detail-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.news-detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .research-stats, .participation-stats, .metrics-content {
    flex-direction: column;
    align-items: center;
  }
  
  .research-content, .activities-content, .records-content, .news-content, .cases-content {
    grid-template-columns: 1fr;
  }
  
  .research-filter .filter-row, .filter-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-form {
    gap: 10px;
  }
  
  .filter-form .el-form-item {
    margin-right: 0;
    width: 100%;
  }
  
  .filter-form .el-select,
  .filter-form .el-input,
  .filter-form .el-date-picker {
    width: 100%;
    max-width: 300px;
  }
  
  .report-content {
    padding: 0 15px;
  }
  
  /* 图表响应式设计 */
  #areaDistributionChart,
  #typePieChart,
  #trendChart,
  #densityChart,
  #researchFieldChart {
    width: 100% !important;
    min-height: 300px;
  }
  
  .news-detail-title {
    font-size: 20px;
  }
}
</style>
