<template>
  <el-row :gutter="20">
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">开放海域</div>
        <div style="font-size: 28px; font-weight: bold; color: #1890ff; margin-top: 12px;">86%</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">水质达标率</div>
        <div style="font-size: 28px; font-weight: bold; color: #52c41a; margin-top: 12px;">92%</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">投诉处理</div>
        <div style="font-size: 28px; font-weight: bold; color: #fa8c16; margin-top: 12px;">98%</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">可溯源产品</div>
        <div style="font-size: 28px; font-weight: bold; color: #722ed1; margin-top: 12px;">12,450 件</div>
      </el-card>
    </el-col>

    <el-col :span="12">
      <el-card>
        <div class="card-header">公众关心热点</div>
        <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
          🔥 热词云（后续接入）
        </div>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card>
        <div class="card-header">近期政策公告</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="date" label="发布日期" width="120" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>