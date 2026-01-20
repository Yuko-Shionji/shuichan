<template>
  <el-card>
    <div class="card-header">产品分级结果</div>
    <el-table :data="[]" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="batch" label="产品批次" />
      <el-table-column prop="grade" label="等级" />
      <el-table-column prop="weight" label="平均重量(g)" />
      <el-table-column prop="fat" label="脂肪含量(%)" />
      <el-table-column prop="certified" label="是否认证" />
      <el-table-column label="操作" width="120">
        <template #default>
          <el-button size="small" type="primary">生成标签</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>