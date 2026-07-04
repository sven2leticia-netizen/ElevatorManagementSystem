<script setup lang="ts">
const metrics = [
  { label: '电梯总数', value: 0 },
  { label: '维保人员数', value: 0 },
  { label: '待办任务数', value: 0 },
  { label: '逾期任务数', value: 0 },
  { label: '已完成任务数', value: 0 },
  { label: '故障/维修工单数', value: 0 },
]
</script>

<template>
  <section class="content-panel">
    <div class="section-heading">
      <div>
        <h2>首页看板</h2>
        <p>核心运行数据概览</p>
      </div>
    </div>
    <section class="dashboard-grid" aria-label="基础统计">
      <el-card v-for="metric in metrics" :key="metric.label" class="metric-card" shadow="never">
        <el-statistic :title="metric.label" :value="metric.value" />
      </el-card>
    </section>
  </section>
</template>
