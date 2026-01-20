<template>
  <el-row :gutter="20">
    <el-col :span="16">
      <el-card>
        <div class="card-header">技术培训课程</div>
        <el-table :data="[]" style="width: 100%; margin-top: 12px;">
          <el-table-column prop="course" label="课程名称" />
          <el-table-column prop="instructor" label="讲师" />
          <el-table-column prop="time" label="时间" />
          <el-table-column prop="location" label="地点/形式" />
          <el-table-column prop="enrolled" label="已报名" />
          <el-table-column label="操作" width="120">
            <template #default>
              <el-button size="small" type="primary">报名</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="8">
      <el-card>
        <div class="card-header">我的学习记录</div>
        <el-descriptions :column="1" style="margin-top: 12px;">
          <el-descriptions-item label="已完成课程">5 门</el-descriptions-item>
          <el-descriptions-item label="学时">24 小时</el-descriptions-item>
          <el-descriptions-item label="证书">2 张</el-descriptions-item>
        </el-descriptions>
        <el-button type="primary" size="small" style="margin-top: 16px;">查看证书</el-button>
      </el-card>
    </el-col>
  </el-row>
</template>