<template>
  <view class="page-ai-level">
    <view class="card section">
      <view class="title">选择 AI 等级</view>
      <radio-group @change="onLevelChange">
        <label class="option">
          <radio value="easy" :checked="aiLevel === 'easy'" /> 初级（简单随机）
        </label>
        <label class="option">
          <radio value="medium" :checked="aiLevel === 'medium'" /> 中级（策略 AI）
        </label>
        <label class="option">
          <radio value="hard" :checked="aiLevel === 'hard'" /> 高级（高手 AI）
        </label>
      </radio-group>
    </view>

    <view class="card section">
      <view class="title">选择数字位数</view>
      <view class="digits">
        <button
          class="btn-primary digit-btn"
          :class="{ active: digitLength === 3 }"
          @tap="setDigitLength(3)"
        >
          3 位
        </button>
        <button
          class="btn-primary digit-btn"
          :class="{ active: digitLength === 4 }"
          @tap="setDigitLength(4)"
        >
          4 位
        </button>
        <button
          class="btn-primary digit-btn"
          :class="{ active: digitLength === 5 }"
          @tap="setDigitLength(5)"
        >
          5 位
        </button>
      </view>
    </view>

    <view class="footer">
      <button class="btn-primary start-btn" :disabled="!canNext" @tap="goNext">
        下一步：设置数字
      </button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { reactive, computed } from "vue";

const state = reactive({
  aiLevel: "easy" as "easy" | "medium" | "hard",
  digitLength: 3
});

const canNext = computed(() => !!state.aiLevel && !!state.digitLength);

const onLevelChange = (e: any) => {
  state.aiLevel = e.detail.value;
};

const setDigitLength = (len: number) => {
  state.digitLength = len;
};

const goNext = () => {
  uni.navigateTo({
    url: `/pages/secret/setup?mode=ai&aiLevel=${state.aiLevel}&digitLength=${state.digitLength}`
  });
};
</script>

<style scoped>
.page-ai-level {
  padding: 40rpx 32rpx 120rpx;
}

.section {
  margin-bottom: 32rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  margin-bottom: 24rpx;
}

.option {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
  font-size: 28rpx;
}

.digits {
  display: flex;
  justify-content: space-between;
}

.digit-btn {
  flex: 1;
  margin-right: 16rpx;
}

.digit-btn:last-child {
  margin-right: 0;
}

.digit-btn.active {
  background-color: #4ade80;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 40rpx;
  padding: 0 32rpx;
}

.start-btn {
  width: 100%;
  justify-content: center;
}
</style>

