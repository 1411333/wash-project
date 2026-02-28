<template>
  <view class="page-rules">
    <view class="card">
      <view class="title">规则说明</view>
      <view class="section">
        <view class="subtitle">数字规则</view>
        <view class="text">
          - 数字位数可选：3 位 / 4 位 / 5 位。
          {"\n"}- 每位为 0-9，允许重复。
        </view>
      </view>
      <view class="section">
        <view class="subtitle">命中规则</view>
        <view class="text">
          仅当数字与位置都正确时才算命中，不计算“数字正确但位置错误”。
        </view>
      </view>
      <view class="section">
        <view class="subtitle">胜负判定</view>
        <view class="text">
          双方轮流猜测，谁先完全猜中对方数字立即获胜。
        </view>
      </view>
      <view class="section">
        <view class="subtitle">超时与离线</view>
        <view class="text">
          - 房间 3 分钟无人加入自动失效。
          {"\n"}- 设置数字 3 分钟未完成退回房间。
          {"\n"}- 游戏阶段前端无焦点 3 分钟弹窗，1 分钟无响应自动退出。
          {"\n"}- 对手离线可在 3 分钟内重连，超时视为弃权。
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts"></script>

<style scoped>
.page-rules {
  padding: 32rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  margin-bottom: 16rpx;
}

.section {
  margin-top: 16rpx;
}

.subtitle {
  font-size: 28rpx;
  font-weight: 500;
  margin-bottom: 8rpx;
}

.text {
  font-size: 24rpx;
  color: #d1d5db;
  white-space: pre-wrap;
}
</style>

