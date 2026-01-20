<template>
  <el-card>
    <div class="card-header">灾害预警通知</div>
    <el-alert
        title="【台风预警】预计24小时内将有强台风'海神'登陆，风力12级，请立即加固设施！"
        type="error"
        show-icon
        closable
        style="margin-bottom: 20px;"
    />

    <el-table :data="[]" style="width: 100%;">
      <el-table-column prop="disaster" label="灾害类型" />
      <el-table-column prop="level" label="预警等级" />
      <el-table-column prop="area" label="影响区域" />
      <el-table-column prop="startTime" label="开始时间" />
      <el-table-column prop="measures" label="应对措施" />
    </el-table>
  </el-card>
</template>