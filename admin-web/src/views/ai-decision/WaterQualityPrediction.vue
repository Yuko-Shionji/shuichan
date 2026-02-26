<template>
  <div class="water-quality-prediction">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>水质预测预警</span>
          <el-button type="primary" @click="predictWaterQuality" :loading="loading">
            <el-icon><Refresh /></el-icon>
            预测
          </el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form :model="waterQualityForm" label-width="120px" class="mb-4">
            <el-form-item label="水温(°C)">
              <el-input-number v-model="waterQualityForm.water_temperature" :min="0" :max="40" :step="0.1" />
            </el-form-item>
            <el-form-item label="溶解氧(mg/L)">
              <el-input-number v-model="waterQualityForm.dissolved_oxygen" :min="0" :max="20" :step="0.1" />
            </el-form-item>
            <el-form-item label="pH值">
              <el-input-number v-model="waterQualityForm.ph" :min="0" :max="14" :step="0.1" />
            </el-form-item>
            <el-form-item label="氨氮(mg/L)">
              <el-input-number v-model="waterQualityForm.ammonia_nitrogen" :min="0" :max="10" :step="0.01" />
            </el-form-item>
            <el-form-item label="浊度(NTU)">
              <el-input-number v-model="waterQualityForm.turbidity" :min="0" :max="1000" :step="1" />
            </el-form-item>
            <el-form-item label="盐度(‰)">
              <el-input-number v-model="waterQualityForm.salinity" :min="0" :max="50" :step="0.1" />
            </el-form-item>
          </el-form>
        </el-col>
        
        <el-col :span="12">
          <el-card class="risk-card" :class="{ 'high-risk': predictionResult?.overall_risk === 'high', 'medium-risk': predictionResult?.overall_risk === 'medium' }">
            <template #header>
              <span>预测结果</span>
            </template>
            <div v-if="predictionResult" class="prediction-result">
              <div class="overall-risk">
                <span class="label">整体风险等级：</span>
                <el-tag :type="getRiskType(predictionResult.overall_risk)">
                  {{ getRiskText(predictionResult.overall_risk) }}
                </el-tag>
              </div>
              <div class="recommendations mt-4">
                <h4>建议措施：</h4>
                <ul>
                  <li v-for="(recommendation, index) in predictionResult.recommendations" :key="index">
                    {{ recommendation }}
                  </li>
                </ul>
              </div>
              <div class="processing-time mt-2">
                <span class="text-gray">处理时间：{{ predictionResult.processing_time.toFixed(4) }}秒</span>
              </div>
            </div>
            <div v-else class="empty-result">
              <el-empty description="点击预测按钮获取水质预测结果" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
    
    <el-card v-if="predictionResult" class="mb-4">
      <template #header>
        <span>水质参数预测趋势</span>
      </template>
      <div class="chart-container">
        <div ref="chartRef" class="chart" style="height: 400px;"></div>
      </div>
    </el-card>
    
    <el-card v-if="predictionResult" class="mb-4">
      <template #header>
        <span>详细预测数据</span>
      </template>
      <el-table :data="predictionResult.predictions" style="width: 100%">
        <el-table-column prop="parameter" label="参数" width="120">
          <template #default="scope">
            {{ getParameterText(scope.row.parameter) }}
          </template>
        </el-table-column>
        <el-table-column prop="current_value" label="当前值" width="100" />
        <el-table-column prop="predicted_value" label="预测值" width="100" />
        <el-table-column prop="trend" label="趋势" width="100">
          <template #default="scope">
            <el-tag :type="getTrendType(scope.row.trend)">
              {{ getTrendText(scope.row.trend) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="risk_level" label="风险等级" width="100">
          <template #default="scope">
            <el-tag :type="getRiskType(scope.row.risk_level)">
              {{ getRiskText(scope.row.risk_level) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

// 表单数据
const waterQualityForm = reactive({
  water_temperature: 25.0,
  dissolved_oxygen: 6.5,
  ph: 7.5,
  ammonia_nitrogen: 0.1,
  turbidity: 15.0,
  salinity: 28.0
})

// 预测结果
const predictionResult = ref(null)
const loading = ref(false)
const chartRef = ref(null)
let chart = null

// 预测水质
const generateMockPrediction = (formData) => {
  const predictions = [
    {
      parameter: 'water_temperature',
      current_value: formData.water_temperature,
      predicted_value: formData.water_temperature + (Math.random() * 2 - 1),
      trend: formData.water_temperature > 28 ? 'worsening' : 'stable',
      risk_level: formData.water_temperature > 32 || formData.water_temperature < 15 ? 'high' : 'low',
      timestamp: Date.now()
    },
    {
      parameter: 'dissolved_oxygen',
      current_value: formData.dissolved_oxygen,
      predicted_value: formData.dissolved_oxygen + (Math.random() * 1 - 0.5),
      trend: formData.dissolved_oxygen < 5 ? 'worsening' : 'improving',
      risk_level: formData.dissolved_oxygen < 4 ? 'high' : formData.dissolved_oxygen < 5 ? 'medium' : 'low',
      timestamp: Date.now()
    },
    {
      parameter: 'ph',
      current_value: formData.ph,
      predicted_value: formData.ph + (Math.random() * 0.5 - 0.25),
      trend: formData.ph < 6.5 || formData.ph > 8.5 ? 'worsening' : 'stable',
      risk_level: formData.ph < 6 || formData.ph > 9 ? 'high' : formData.ph < 6.5 || formData.ph > 8.5 ? 'medium' : 'low',
      timestamp: Date.now()
    },
    {
      parameter: 'ammonia_nitrogen',
      current_value: formData.ammonia_nitrogen,
      predicted_value: formData.ammonia_nitrogen + (Math.random() * 0.1 - 0.05),
      trend: formData.ammonia_nitrogen > 0.5 ? 'worsening' : 'stable',
      risk_level: formData.ammonia_nitrogen > 1 ? 'high' : formData.ammonia_nitrogen > 0.5 ? 'medium' : 'low',
      timestamp: Date.now()
    },
    {
      parameter: 'turbidity',
      current_value: formData.turbidity,
      predicted_value: formData.turbidity + (Math.random() * 10 - 5),
      trend: formData.turbidity > 50 ? 'worsening' : 'stable',
      risk_level: formData.turbidity > 100 ? 'high' : formData.turbidity > 50 ? 'medium' : 'low',
      timestamp: Date.now()
    },
    {
      parameter: 'salinity',
      current_value: formData.salinity,
      predicted_value: formData.salinity + (Math.random() * 2 - 1),
      trend: 'stable',
      risk_level: formData.salinity < 5 || formData.salinity > 35 ? 'medium' : 'low',
      timestamp: Date.now()
    }
  ]

  const highRiskCount = predictions.filter(p => p.risk_level === 'high').length
  const mediumRiskCount = predictions.filter(p => p.risk_level === 'medium').length
  
  let overallRisk = 'low'
  if (highRiskCount >= 2) {
    overallRisk = 'high'
  } else if (highRiskCount >= 1 || mediumRiskCount >= 3) {
    overallRisk = 'medium'
  }

  const recommendations = []
  if (formData.dissolved_oxygen < 5) {
    recommendations.push('溶解氧偏低，建议开启增氧设备')
  }
  if (formData.ph < 6.5 || formData.ph > 8.5) {
    recommendations.push('pH值异常，建议使用生石灰或有机酸调节')
  }
  if (formData.ammonia_nitrogen > 0.5) {
    recommendations.push('氨氮偏高，建议换水并使用硝化细菌')
  }
  if (formData.turbidity > 50) {
    recommendations.push('浊度偏高，建议使用絮凝剂或换水')
  }
  if (formData.water_temperature > 30) {
    recommendations.push('水温偏高，建议加深水位或增加遮阳设施')
  }
  if (formData.water_temperature < 18) {
    recommendations.push('水温偏低，建议减少投喂量')
  }
  if (recommendations.length === 0) {
    recommendations.push('水质状况良好，继续保持当前管理')
    recommendations.push('定期监测水质参数，预防异常情况')
  }

  return {
    predictions,
    overall_risk: overallRisk,
    recommendations,
    processing_time: Math.random() * 0.5 + 0.1
  }
}

const predictWaterQuality = async () => {
  loading.value = true
  try {
    const response = await axios.post('/api/v1/water-quality/predict', waterQualityForm, {
      timeout: 5000
    })
    predictionResult.value = response.data.result || response.data
    ElMessage.success('预测成功')
    renderChart()
  } catch (error) {
    console.warn('后端服务不可用，使用模拟数据:', error.message)
    predictionResult.value = generateMockPrediction(waterQualityForm)
    ElMessage.warning('后端服务未启动，显示模拟预测结果')
    renderChart()
  } finally {
    loading.value = false
  }
}

// 渲染图表
const renderChart = () => {
  if (!chartRef.value || !predictionResult.value) return
  
  if (chart) {
    chart.dispose()
  }
  
  chart = echarts.init(chartRef.value)
  
  const predictions = predictionResult.value.predictions
  const parameters = predictions.map(p => getParameterText(p.parameter))
  const currentValues = predictions.map(p => p.current_value)
  const predictedValues = predictions.map(p => p.predicted_value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['当前值', '预测值']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: parameters
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [
      {
        name: '当前值',
        type: 'bar',
        data: currentValues,
        itemStyle: {
          color: '#67c23a'
        }
      },
      {
        name: '预测值',
        type: 'bar',
        data: predictedValues,
        itemStyle: {
          color: '#409eff'
        }
      }
    ]
  }
  
  chart.setOption(option)
}

// 获取风险类型
const getRiskType = (riskLevel) => {
  switch (riskLevel) {
    case 'high':
      return 'danger'
    case 'medium':
      return 'warning'
    case 'low':
      return 'success'
    default:
      return 'info'
  }
}

// 获取风险文本
const getRiskText = (riskLevel) => {
  switch (riskLevel) {
    case 'high':
      return '高风险'
    case 'medium':
      return '中风险'
    case 'low':
      return '低风险'
    default:
      return '未知'
  }
}

// 获取趋势类型
const getTrendType = (trend) => {
  switch (trend) {
    case 'improving':
      return 'success'
    case 'stable':
      return 'info'
    case 'worsening':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取趋势文本
const getTrendText = (trend) => {
  switch (trend) {
    case 'improving':
      return '改善'
    case 'stable':
      return '稳定'
    case 'worsening':
      return '恶化'
    default:
      return '未知'
  }
}

// 获取参数文本
const getParameterText = (parameter) => {
  const parameterMap = {
    'water_temperature': '水温',
    'dissolved_oxygen': '溶解氧',
    'ph': 'pH值',
    'ammonia_nitrogen': '氨氮',
    'turbidity': '浊度',
    'salinity': '盐度'
  }
  return parameterMap[parameter] || parameter
}

// 监听窗口大小变化
const handleResize = () => {
  if (chart) {
    chart.resize()
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (chart) {
    chart.dispose()
  }
})
</script>

<style scoped>
.water-quality-prediction {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.risk-card {
  height: 100%;
}

.risk-card.high-risk {
  border-left: 4px solid #f56c6c;
}

.risk-card.medium-risk {
  border-left: 4px solid #e6a23c;
}

.prediction-result {
  padding: 10px 0;
}

.overall-risk {
  margin-bottom: 20px;
}

.overall-risk .label {
  font-weight: bold;
  margin-right: 10px;
}

.recommendations ul {
  list-style: disc;
  padding-left: 20px;
}

.recommendations li {
  margin-bottom: 8px;
  line-height: 1.5;
}

.processing-time {
  margin-top: 10px;
  font-size: 14px;
}

.text-gray {
  color: #909399;
}

.empty-result {
  padding: 40px 0;
  text-align: center;
}

.chart-container {
  width: 100%;
  height: 400px;
}

.chart {
  width: 100%;
  height: 100%;
}

.mb-4 {
  margin-bottom: 20px;
}

.mt-2 {
  margin-top: 10px;
}

.mt-4 {
  margin-top: 20px;
}
</style>
