<template>
  <el-card>
    <div class="card-header">海漂垃圾监测与清理</div>
    <el-table :data="[]" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="location" label="发现位置" />
      <el-table-column prop="type" label="垃圾类型" />
      <el-table-column prop="area" label="覆盖面积(m²)" />
      <el-table-column prop="detectedTime" label="发现时间" />
      <el-table-column prop="status" label="清理状态" />
      <el-table-column label="操作" width="120">
        <template #default>
          <el-button size="small" type="success">派发任务</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>