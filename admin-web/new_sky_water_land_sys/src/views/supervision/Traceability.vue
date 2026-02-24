<template>
  <div class="traceability-page">
    <div class="page-header">
      <h2>质量安全溯源</h2>
      <div class="header-actions">
        <el-input v-model="searchCode" placeholder="输入溯源码查询" style="width: 300px">
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>
    
    <div class="traceability-body" v-if="traceData">
      <div class="trace-header">
        <div class="qr-section">
          <div class="qr-code">
            <el-icon class="qr-icon"><Grid /></el-icon>
          </div>
          <div class="qr-info">
            <span class="trace-code">溯源码: {{ traceData.code }}</span>
            <span class="trace-status" :class="traceData.status">{{ traceData.statusText }}</span>
          </div>
        </div>
        <div class="product-info">
          <h3>{{ traceData.productName }}</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">养殖基地</span>
              <span class="value">{{ traceData.base }}</span>
            </div>
            <div class="info-item">
              <span class="label">养殖塘口</span>
              <span class="value">{{ traceData.pond }}</span>
            </div>
            <div class="info-item">
              <span class="label">养殖周期</span>
              <span class="value">{{ traceData.cycle }}</span>
            </div>
            <div class="info-item">
              <span class="label">检验状态</span>
              <span class="value success">{{ traceData.inspectStatus }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="trace-timeline">
        <h4>全程溯源信息</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(step, index) in traceSteps"
            :key="index"
            :timestamp="step.time"
            placement="top"
            :type="step.type"
          >
            <div class="timeline-card">
              <h5>{{ step.title }}</h5>
              <div class="timeline-content">
                <div class="content-item" v-for="(value, key) in step.details" :key="key">
                  <span class="item-label">{{ key }}:</span>
                  <span class="item-value">{{ value }}</span>
                </div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      
      <div class="blockchain-info">
        <h4>区块链存证</h4>
        <div class="chain-data">
          <div class="chain-item">
            <span class="chain-label">区块高度</span>
            <span class="chain-value">{{ blockchain.height }}</span>
          </div>
          <div class="chain-item">
            <span class="chain-label">交易哈希</span>
            <span class="chain-value hash">{{ blockchain.hash }}</span>
          </div>
          <div class="chain-item">
            <span class="chain-label">上链时间</span>
            <span class="chain-value">{{ blockchain.time }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="empty-state" v-else>
      <el-empty description="请输入溯源码查询产品信息" />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Grid } from '@element-plus/icons-vue'

const searchCode = ref('')
const traceData = ref(null)

const blockchain = ref({
  height: '18,256,432',
  hash: '0x8f4d2c...3a9b1e',
  time: '2024-03-15 10:30:45'
})

const traceSteps = ref([
  {
    time: '2024-03-15 08:00',
    title: '出塘检测',
    type: 'success',
    details: { '检测项目': '药残、重金属、微生物', '检测结果': '合格', '检测机构': '第三方检测中心' }
  },
  {
    time: '2024-03-10 14:00',
    title: '停药期管理',
    type: 'primary',
    details: { '停药时间': '2024-02-25', '停药天数': '14天', '合规状态': '符合标准' }
  },
  {
    time: '2024-02-20 09:00',
    title: '病害防治',
    type: 'warning',
    details: { '诊断结果': '细菌性肠炎', '用药名称': '恩诺沙星', '用药量': '50g/亩' }
  },
  {
    time: '2024-01-15 10:00',
    title: '苗种投放',
    type: 'primary',
    details: { '苗种来源': '广东水产良种场', '投放数量': '5000尾', '苗种规格': '5-6cm' }
  },
  {
    time: '2024-01-10 14:00',
    title: '塘口准备',
    type: 'info',
    details: { '清塘消毒': '生石灰100kg/亩', '水质检测': '合格', '设备检查': '正常' }
  }
])

const search = () => {
  if (!searchCode.value) {
    ElMessage.warning('请输入溯源码')
    return
  }
  
  traceData.value = {
    code: searchCode.value,
    productName: '生鱼（黑鱼）',
    base: '恒兴南沙基地',
    pond: '1号塘',
    cycle: '60天',
    inspectStatus: '检验合格',
    status: 'verified',
    statusText: '已验证'
  }
  
  ElMessage.success('查询成功')
}
</script>

<style lang="scss" scoped>
.traceability-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  
  h2 { font-size: 18px; font-weight: 600; color: #fff; margin: 0; }
  
  .header-actions { display: flex; gap: 12px; }
}

.traceability-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: auto;
}

.trace-header {
  display: flex;
  gap: 24px;
  padding: 20px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  
  .qr-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .qr-code {
      width: 120px;
      height: 120px;
      background: #fff;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 12px;
      
      .qr-icon { font-size: 80px; color: #409EFF; }
    }
    
    .qr-info {
      text-align: center;
      
      .trace-code { display: block; font-size: 12px; color: #909399; }
      .trace-status {
        font-size: 12px;
        padding: 2px 8px;
        border-radius: 4px;
        margin-top: 4px;
        display: inline-block;
        
        &.verified { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
      }
    }
  }
  
  .product-info {
    flex: 1;
    
    h3 { font-size: 20px; font-weight: 600; color: #fff; margin: 0 0 16px 0; }
    
    .info-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;
      
      .info-item {
        .label { display: block; font-size: 12px; color: #909399; margin-bottom: 4px; }
        .value { font-size: 14px; color: #fff;
          &.success { color: #67C23A; }
        }
      }
    }
  }
}

.trace-timeline, .blockchain-info {
  padding: 20px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  
  h4 {
    font-size: 14px;
    color: #fff;
    margin: 0 0 16px 0;
    padding-left: 10px;
    border-left: 3px solid #409EFF;
  }
}

.timeline-card {
  h5 { font-size: 14px; color: #fff; margin: 0 0 10px 0; }
  
  .timeline-content {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
    
    .content-item {
      padding: 8px 12px;
      background: rgba(64, 158, 255, 0.05);
      border-radius: 4px;
      
      .item-label { font-size: 11px; color: #909399; }
      .item-value { display: block; font-size: 12px; color: #c0c4cc; margin-top: 2px; }
    }
  }
}

.chain-data {
  display: flex;
  gap: 24px;
  
  .chain-item {
    flex: 1;
    padding: 12px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    
    .chain-label { display: block; font-size: 12px; color: #909399; }
    .chain-value { display: block; font-size: 14px; color: #409EFF; margin-top: 4px;
      &.hash { font-family: monospace; font-size: 12px; }
    }
  }
}

.empty-state {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
}
</style>
