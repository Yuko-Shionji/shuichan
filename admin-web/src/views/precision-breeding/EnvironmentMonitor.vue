<template>
  <el-row :gutter="20">
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">水温</div>
        <div style="font-size: 28px; font-weight: bold; color: #1890ff; margin-top: 12px;">24.5°C</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">溶解氧</div>
        <div style="font-size: 28px; font-weight: bold; color: #52c41a; margin-top: 12px;">6.8 mg/L</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">pH值</div>
        <div style="font-size: 28px; font-weight: bold; color: #fa8c16; margin-top: 12px;">7.8</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">盐度</div>
        <div style="font-size: 28px; font-weight: bold; color: #722ed1; margin-top: 12px;">28‰</div>
      </el-card>
    </el-col>

    <el-col :span="24">
      <el-card>
        <div class="card-header">环境参数历史曲线</div>
        <div style="height: 350px; display: flex; align-items: center; justify-content: center; color: #999;">
          📈 多参数折线图（后续接入 ECharts）
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>