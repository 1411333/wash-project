<template>
  <view class="page-stats">
    <view class="card">
      <view class="title">总体战绩</view>
      <view class="summary">
        <view>总对战：{{ stats.totalMatches }} 场</view>
        <view>胜场：{{ stats.totalWins }} 场</view>
        <view>败场：{{ stats.totalLosses }} 场</view>
        <view>总胜率：{{ stats.winRate }}%</view>
      </view>
    </view>

    <view class="card">
      <view class="subtitle">AI 胜率</view>
      <view class="row" v-for="item in aiStats" :key="item.level">
        <text>{{ item.label }}</text>
        <text>{{ item.matches }} 场 · 胜率 {{ item.winRate }}%</text>
      </view>
    </view>

    <view class="card">
      <view class="subtitle">好友对战</view>
      <view class="row">
        <text>好友对战</text>
        <text>{{ friendStats.matches }} 场 · 胜率 {{ friendStats.winRate }}%</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { reactive, computed, onMounted } from "vue";

const state = reactive({
  totalMatches: 0,
  totalWins: 0,
  totalLosses: 0,
  winRate: 0,
  ai: {
    easy: { matches: 0, winRate: 0 },
    medium: { matches: 0, winRate: 0 },
    hard: { matches: 0, winRate: 0 }
  },
  friend: { matches: 0, winRate: 0 }
});

const stats = computed(() => ({
  totalMatches: state.totalMatches,
  totalWins: state.totalWins,
  totalLosses: state.totalLosses,
  winRate: state.winRate
}));

const aiStats = computed(() => [
  { level: "easy", label: "AI 初级", ...state.ai.easy },
  { level: "medium", label: "AI 中级", ...state.ai.medium },
  { level: "hard", label: "AI 高级", ...state.ai.hard }
]);

const friendStats = computed(() => state.friend);

onMounted(() => {
  // TODO: 调用后端 REST 接口获取统计数据
});
</script>

<style scoped>
.page-stats {
  padding: 32rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  margin-bottom: 12rpx;
}

.summary view {
  font-size: 26rpx;
  margin-bottom: 8rpx;
}

.subtitle {
  font-size: 28rpx;
  font-weight: 500;
  margin-bottom: 12rpx;
}

.row {
  display: flex;
  justify-content: space-between;
  font-size: 26rpx;
  margin-bottom: 8rpx;
}
</style>

