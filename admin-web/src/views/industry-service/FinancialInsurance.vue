<template>
  <el-row :gutter="20">
    <el-col :span="12">
      <el-card>
        <div class="card-header">金融产品</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="product" label="产品名称" />
          <el-table-column prop="rate" label="利率" />
          <el-table-column prop="maxAmount" label="最高额度" />
          <el-table-column label="操作" width="120">
            <template #default>
              <el-button size="small" type="primary">申请</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card>
        <div class="card-header">保险方案</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="plan" label="方案名称" />
          <el-table-column prop="coverage" label="保障范围" />
          <el-table-column prop="premium" label="保费" />
          <el-table-column label="操作" width="120">
            <template #default>
              <el-button size="small" type="success">投保</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>