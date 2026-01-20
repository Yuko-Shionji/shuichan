<template>
  <el-card>
    <div class="card-header">养殖设施管理</div>
    <el-table :data="[]" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="name" label="设施名称" />
      <el-table-column prop="type" label="类型" />
      <el-table-column prop="location" label="位置" />
      <el-table-column prop="status" label="运行状态" />
      <el-table-column prop="lastCheck" label="上次巡检" />
      <el-table-column label="操作" width="150">
        <template #default>
          <el-button size="small" type="primary">查看详情</el-button>
          <el-button size="small" type="danger">报修</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>