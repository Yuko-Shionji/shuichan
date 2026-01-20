<template>
  <el-card>
    <div class="card-header">惠农政策对接</div>
    <el-table :data="[]" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="policy" label="政策名称" />
      <el-table-column prop="dept" label="发布部门" />
      <el-table-column prop="applyCondition" label="申报条件" />
      <el-table-column prop="deadline" label="截止日期" />
      <el-table-column label="操作" width="150">
        <template #default>
          <el-button size="small" type="primary">查看详情</el-button>
          <el-button size="small" type="warning">在线申报</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>