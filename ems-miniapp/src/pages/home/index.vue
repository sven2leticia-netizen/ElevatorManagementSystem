<script setup lang="ts">
const cards = [
  { label: '待执行任务', value: 0 },
  { label: '逾期任务', value: 0 },
  { label: '维修工单', value: 0 },
  { label: '未读消息', value: 0 },
]
</script>

<template>
  <view class="page">
    <view class="header">
      <text class="title">EMS</text>
      <text class="subtitle">电梯维保工作台</text>
    </view>

    <view class="grid">
      <view v-for="card in cards" :key="card.label" class="card">
        <text class="value">{{ card.value }}</text>
        <text class="label">{{ card.label }}</text>
      </view>
    </view>
  </view>
</template>

<style>
.page {
  min-height: 100vh;
  padding: 32rpx;
  background: #f5f7fb;
}

.header {
  display: flex;
  flex-direction: column;
  margin-bottom: 28rpx;
}

.title {
  color: #1f2937;
  font-size: 44rpx;
  font-weight: 700;
}

.subtitle {
  margin-top: 8rpx;
  color: #6b7280;
  font-size: 26rpx;
}

.grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20rpx;
}

.card {
  display: flex;
  min-height: 150rpx;
  flex-direction: column;
  justify-content: center;
  padding: 24rpx;
  border: 1rpx solid #e5e7eb;
  border-radius: 8rpx;
  background: #ffffff;
}

.value {
  color: #0f766e;
  font-size: 42rpx;
  font-weight: 700;
}

.label {
  margin-top: 10rpx;
  color: #4b5563;
  font-size: 24rpx;
}
</style>
