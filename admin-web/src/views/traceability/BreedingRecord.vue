<template>
  <el-card>
    <div class="card-header">养殖过程记录</div>
    <el-table :data="[]" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="date" label="日期" />
      <el-table-column prop="operation" label="操作类型" />
      <el-table-column prop="details" label="详情" />
      <el-table-column prop="operator" label="操作人" />
      <el-table-column prop="proof" label="凭证" />
    </el-table>
  </el-card>
</template>