<template>
  <el-card>
    <div class="card-header">执法调度任务</div>
    <el-button type="primary" size="small" style="margin-bottom: 16px;">新建任务</el-button>
    <el-table :data="[]" style="width: 100%;">
      <el-table-column prop="task" label="任务名称" />
      <el-table-column prop="target" label="执法对象" />
      <el-table-column prop="type" label="类型" />
      <el-table-column prop="assignee" label="执法人员" />
      <el-table-column prop="deadline" label="截止时间" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="120">
        <template #default>
          <el-button size="small" type="primary">派发</el-button>
          <el-button size="small" type="success">完成</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>