<template>
  <el-row :gutter="20">
    <el-col :span="12">
      <el-card>
        <div class="card-header">尾水排放监测点</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="name" label="监测点" />
          <el-table-column prop="cod" label="COD(mg/L)" />
          <el-table-column prop="nh3n" label="氨氮(mg/L)" />
          <el-table-column prop="status" label="是否超标" />
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card>
        <div class="card-header">超标趋势（近30天）</div>
        <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
          📉 趋势图（后续接入）
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>