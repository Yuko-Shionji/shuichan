<template>
  <el-card>
    <div class="card-header">病害应急处置</div>
    <el-form :inline="true" style="margin-top: 12px;">
      <el-form-item label="养殖场">
        <el-select placeholder="请选择" style="width: 180px;">
          <el-option label="霞浦三号" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary">查询处置方案</el-button>
      </el-form-item>
    </el-form>

    <el-steps :active="2" finish-status="success" simple style="margin: 20px 0;">
      <el-step title="上报病害" />
      <el-step title="专家诊断" />
      <el-step title="下发方案" />
      <el-step title="执行反馈" />
    </el-steps>

    <el-descriptions :column="1" border>
      <el-descriptions-item label="诊断结果">细菌性烂鳃病</el-descriptions-item>
      <el-descriptions-item label="处置方案">1. 停食2天；2. 使用XX消毒剂全池泼洒；3. 隔离病鱼</el-descriptions-item>
      <el-descriptions-item label="责任人">张技术员</el-descriptions-item>
      <el-descriptions-item label="截止时间">2026-01-20</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>