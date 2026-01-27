<template>
  <el-card>
    <div class="card-header">产品全链路溯源</div>
    <el-steps :active="3" finish-status="success" simple style="margin: 20px 0;">
      <el-step title="苗种投放" />
      <el-step title="养殖过程" />
      <el-step title="捕捞加工" />
      <el-step title="质检包装" />
      <el-step title="市场销售" />
    </el-steps>

    <el-timeline>
      <el-timeline-item timestamp="2025-10-20" placement="top">
        <el-card>
          <h4>苗种投放</h4>
          <p>霞浦三号网箱，投放大黄鱼苗 50,000 尾</p>
        </el-card>
      </el-timeline-item>
      <el-timeline-item timestamp="2025-11-15" placement="top">
        <el-card>
          <h4>首次投喂</h4>
          <p>A型饲料，投喂量 200kg</p>
        </el-card>
      </el-timeline-item>
      <el-timeline-item timestamp="2025-12-01" placement="top">
        <el-card>
          <h4>病害预警</h4>
          <p>低风险，已加强监测</p>
        </el-card>
      </el-timeline-item>
      <el-timeline-item timestamp="2026-01-10" placement="top">
        <el-card>
          <h4>捕捞上市</h4>
          <p>总产量 8.6 吨，分级包装</p>
        </el-card>
      </el-timeline-item>
    </el-timeline>
  </el-card>
</template>