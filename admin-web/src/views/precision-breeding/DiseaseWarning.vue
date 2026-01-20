<template>
  <el-card>
    <div class="card-header">病害预警信息</div>
    <el-table :data="[]" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="farm" label="养殖场" />
      <el-table-column prop="species" label="养殖品种" />
      <el-table-column prop="risk" label="风险等级" />
      <el-table-column prop="symptom" label="疑似症状" />
      <el-table-column prop="time" label="预警时间" />
      <el-table-column label="操作" width="180">
        <template #default>
          <el-button size="small" type="warning">专家会诊</el-button>
          <el-button size="small" type="success">已处理</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>