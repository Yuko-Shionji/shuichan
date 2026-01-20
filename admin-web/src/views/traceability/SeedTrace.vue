<template>
  <el-card>
    <div class="card-header">苗种溯源信息</div>
    <el-form :inline="true" style="margin-top: 12px;">
      <el-form-item label="苗种批次号">
        <el-input placeholder="请输入批次号" style="width: 200px;" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary">查询</el-button>
      </el-form-item>
    </el-form>

    <el-descriptions :column="2" border style="margin-top: 20px;">
      <el-descriptions-item label="苗种名称">大黄鱼苗</el-descriptions-item>
      <el-descriptions-item label="供应商">宁德水产良种场</el-descriptions-item>
      <el-descriptions-item label="生产日期">2025-10-15</el-descriptions-item>
      <el-descriptions-item label="检疫合格证">已通过</el-descriptions-item>
      <el-descriptions-item label="投放养殖场">霞浦三号网箱</el-descriptions-item>
      <el-descriptions-item label="投放数量">50,000 尾</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>