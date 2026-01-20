<template>
  <el-row :gutter="20">
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">我的养殖场</div>
        <div style="font-size: 28px; font-weight: bold; color: #1890ff; margin-top: 12px;">3 个</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">当前水质</div>
        <div style="font-size: 28px; font-weight: bold; color: #52c41a; margin-top: 12px;">优</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">待办任务</div>
        <div style="font-size: 28px; font-weight: bold; color: #fa8c16; margin-top: 12px;">2 项</div>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="stat-card">
        <div class="card-header">补贴申请</div>
        <div style="font-size: 28px; font-weight: bold; color: #722ed1; margin-top: 12px;">已提交</div>
      </el-card>
    </el-col>

    <el-col :span="12">
      <el-card>
        <div class="card-header">养殖环境实时监测</div>
        <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
          🌡️ 多参数仪表盘（后续接入）
        </div>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card>
        <div class="card-header">投喂计划</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="time" label="时间" />
          <el-table-column prop="feed" label="饲料类型" />
          <el-table-column prop="amount" label="投喂量(kg)" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>