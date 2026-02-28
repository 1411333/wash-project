<template>
  <view class="page-history">
    <view class="card">
      <view class="title">对战记录</view>
      <view class="filters">
        <button class="filter-btn" :class="{ active: filter === 'all' }" @tap="setFilter('all')">
          全部
        </button>
        <button class="filter-btn" :class="{ active: filter === 'ai' }" @tap="setFilter('ai')">
          AI
        </button>
        <button class="filter-btn" :class="{ active: filter === 'friend' }" @tap="setFilter('friend')">
          好友
        </button>
      </view>
      <scroll-view scroll-y class="list">
        <view class="item" v-for="item in filteredList" :key="item.id">
          <view class="row-top">
            <view class="opponent">{{ item.opponentName }}</view>
            <view class="tag">{{ item.typeLabel }}</view>
          </view>
          <view class="row-mid">
            <text>{{ item.resultLabel }}</text>
            <text> · {{ item.digitLength }} 位 · {{ item.rounds }} 回合</text>
          </view>
          <view class="row-bottom">
            <text class="time">{{ item.time }}</text>
          </view>
        </view>
        <view v-if="!filteredList.length" class="empty">暂无对战记录</view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { reactive, computed, onMounted } from "vue";

type Filter = "all" | "ai" | "friend";

interface HistoryItem {
  id: string;
  type: "ai" | "friend";
  typeLabel: string;
  opponentName: string;
  resultLabel: string;
  digitLength: number;
  rounds: number;
  time: string;
}

const state = reactive({
  filter: "all" as Filter,
  list: [] as HistoryItem[]
});

const filter = computed(() => state.filter);

const filteredList = computed(() => {
  if (state.filter === "all") return state.list;
  return state.list.filter((x) => x.type === state.filter);
});

const setFilter = (f: Filter) => {
  state.filter = f;
};

onMounted(() => {
  // TODO: 调用后端 REST 接口获取对战记录
  state.list = [];
});
</script>

<style scoped>
.page-history {
  padding: 32rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  margin-bottom: 16rpx;
}

.filters {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.filter-btn {
  flex: 1;
  margin-right: 12rpx;
  background-color: #111827;
  color: #e5e7eb;
  border-radius: 9999rpx;
  padding: 12rpx 0;
  font-size: 26rpx;
  text-align: center;
}

.filter-btn:last-child {
  margin-right: 0;
}

.filter-btn.active {
  background-color: #22c55e;
  color: #0b1120;
}

.list {
  max-height: 900rpx;
}

.item {
  padding: 16rpx 0;
  border-bottom: 1px solid #111827;
}

.row-top {
  display: flex;
  justify-content: space-between;
  font-size: 28rpx;
}

.opponent {
  font-weight: 500;
}

.tag {
  font-size: 22rpx;
  color: #9ca3af;
}

.row-mid {
  margin-top: 4rpx;
  font-size: 24rpx;
}

.row-bottom .time {
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #6b7280;
}

.empty {
  margin-top: 32rpx;
  text-align: center;
  color: #6b7280;
  font-size: 26rpx;
}
</style>

