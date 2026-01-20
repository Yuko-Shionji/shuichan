<template>
  <el-row :gutter="20">
    <el-col :span="16">
      <el-card>
        <div class="card-header">智能投喂计划</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="time" label="投喂时间" />
          <el-table-column prop="feedType" label="饲料类型" />
          <el-table-column prop="amount" label="投喂量(kg)" />
          <el-table-column prop="pond" label="池塘/网箱" />
          <el-table-column prop="status" label="执行状态" />
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="8">
      <el-card>
        <div class="card-header">饲料库存</div>
        <el-descriptions :column="1" style="margin-top: 12px;">
          <el-descriptions-item label="A型饲料">1,240 kg</el-descriptions-item>
          <el-descriptions-item label="B型饲料">860 kg</el-descriptions-item>
          <el-descriptions-item label="C型饲料">320 kg</el-descriptions-item>
        </el-descriptions>
        <el-button type="primary" size="small" style="margin-top: 16px;">补充库存</el-button>
      </el-card>
    </el-col>
  </el-row>
</template>