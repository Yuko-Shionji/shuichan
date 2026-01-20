<template>
  <el-card>
    <div class="card-header">质量检测报告</div>
    <el-descriptions :column="2" border style="margin-top: 20px;">
      <el-descriptions-item label="检测机构">福建省水产质检中心</el-descriptions-item>
      <el-descriptions-item label="报告编号">FJ202512001</el-descriptions-item>
      <el-descriptions-item label="样品名称">大黄鱼成品</el-descriptions-item>
      <el-descriptions-item label="检测日期">2025-12-10</el-descriptions-item>
      <el-descriptions-item label="重金属">未检出</el-descriptions-item>
      <el-descriptions-item label="药物残留">合格</el-descriptions-item>
      <el-descriptions-item label="微生物">符合标准</el-descriptions-item>
      <el-descriptions-item label="结论">合格</el-descriptions-item>
    </el-descriptions>
    <div style="text-align: center; margin-top: 20px;">
      <el-button type="primary">下载PDF报告</el-button>
    </div>
  </el-card>
</template>