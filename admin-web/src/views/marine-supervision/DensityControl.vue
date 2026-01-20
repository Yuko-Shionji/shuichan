<template>
  <el-row :gutter="20">
    <el-col :span="16">
      <el-card>
        <div class="card-header">养殖密度热力图</div>
        <div style="height: 400px; display: flex; align-items: center; justify-content: center; color: #999;">
          🗺️ GIS 热力图（后续接入）
        </div>
      </el-card>
    </el-col>
    <el-col :span="8">
      <el-card>
        <div class="card-header">密度超标区域</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="zone" label="区域" />
          <el-table-column prop="density" label="密度(%)"/>
          <el-table-column prop="limit" label="限值(%)"/>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>