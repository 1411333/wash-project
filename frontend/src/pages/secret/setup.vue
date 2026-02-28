<template>
  <view class="page-secret">
    <view class="card header">
      <view class="title">设置你的数字</view>
      <view class="sub">
        请选择一个由 {{ digitLength }} 位数字组成的秘密数字（允许重复，仅 0-9）
      </view>
      <view class="countdown" v-if="countdown > 0">
        剩余时间：{{ countdown }} 秒
      </view>
    </view>

    <view class="card input-card">
      <view class="digits">
        <view class="digit-slot" v-for="(_, idx) in digitLength" :key="idx">
          <text>{{ secret[idx] ?? "-" }}</text>
        </view>
      </view>
      <view class="error" v-if="errorMsg">
        {{ errorMsg }}
      </view>
    </view>

    <view class="keyboard">
      <view class="row">
        <button class="key" v-for="n in [1,2,3]" :key="n" @tap="onKeyTap(n.toString())">{{ n }}</button>
      </view>
      <view class="row">
        <button class="key" v-for="n in [4,5,6]" :key="n" @tap="onKeyTap(n.toString())">{{ n }}</button>
      </view>
      <view class="row">
        <button class="key" v-for="n in [7,8,9]" :key="n" @tap="onKeyTap(n.toString())">{{ n }}</button>
      </view>
      <view class="row">
        <button class="key" @tap="onKeyTap('0')">0</button>
        <button class="key secondary" @tap="onBackspace">删除</button>
        <button class="key secondary" @tap="onClear">清空</button>
      </view>
    </view>

    <view class="footer">
      <button class="btn-primary confirm-btn" :disabled="!canConfirm" @tap="onConfirm">
        确认数字
      </button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { onLoad, onUnload } from "@dcloudio/uni-app";
import { reactive, computed } from "vue";

const state = reactive({
  mode: "ai" as "ai" | "friend",
  aiLevel: "easy",
  digitLength: 3,
  secret: [] as string[],
  errorMsg: "",
  countdown: 180,
  timer: 0 as any
});

const digitLength = computed(() => state.digitLength);
const secret = computed(() => state.secret);
const errorMsg = computed(() => state.errorMsg);
const countdown = computed(() => state.countdown);

const canConfirm = computed(
  () => state.secret.length === state.digitLength && state.secret.every((c) => /^[0-9]$/.test(c))
);

onLoad((query) => {
  if (query.mode === "friend") {
    state.mode = "friend";
  }
  if (query.aiLevel) {
    state.aiLevel = query.aiLevel as any;
  }
  if (query.digitLength) {
    const len = Number(query.digitLength);
    if ([3, 4, 5].includes(len)) {
      state.digitLength = len;
    }
  }
  startTimer();
});

onUnload(() => {
  clearInterval(state.timer);
});

const startTimer = () => {
  state.timer = setInterval(() => {
    if (state.countdown > 0) {
      state.countdown -= 1;
    } else {
      clearInterval(state.timer);
      // TODO: 触发超时逻辑（回到房间/首页）
    }
  }, 1000);
};

const onKeyTap = (digit: string) => {
  if (state.secret.length >= state.digitLength) return;
  state.secret.push(digit);
  state.errorMsg = "";
};

const onBackspace = () => {
  state.secret.pop();
};

const onClear = () => {
  state.secret = [];
};

const onConfirm = () => {
  if (!canConfirm.value) {
    state.errorMsg = "请先输入完整的数字";
    return;
  }
  const value = state.secret.join("");
  // TODO: 调用后端接口保存 secret
  if (state.mode === "ai") {
    uni.navigateTo({
      url: `/pages/ai/battle?aiLevel=${state.aiLevel}&digitLength=${state.digitLength}&secret=${value}`
    });
  } else {
    uni.navigateBack();
  }
};
</script>

<style scoped>
.page-secret {
  padding: 40rpx 32rpx 140rpx;
}

.header {
  margin-bottom: 32rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  margin-bottom: 12rpx;
}

.sub {
  font-size: 24rpx;
  color: #9ca3af;
}

.countdown {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #facc15;
}

.input-card {
  margin-bottom: 32rpx;
}

.digits {
  display: flex;
  justify-content: center;
  column-gap: 16rpx;
}

.digit-slot {
  width: 72rpx;
  height: 72rpx;
  border-radius: 16rpx;
  background-color: #020617;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
}

.error {
  margin-top: 16rpx;
  font-size: 24rpx;
  color: #f97373;
  text-align: center;
}

.keyboard {
  margin-top: 16rpx;
}

.row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.key {
  flex: 1;
  margin-right: 12rpx;
  background-color: #111827;
  color: #e5e7eb;
  border-radius: 16rpx;
  padding: 20rpx 0;
  text-align: center;
  font-size: 32rpx;
}

.key:last-child {
  margin-right: 0;
}

.key.secondary {
  background-color: #374151;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 40rpx;
  padding: 0 32rpx;
}

.confirm-btn {
  width: 100%;
  justify-content: center;
}

.btn-primary {
  background-color: #22c55e;
  color: #0b1120;
  border-radius: 9999rpx;
  padding: 24rpx 40rpx;
  font-size: 30rpx;
  font-weight: 600;
}
</style>

