<template>
  <view class="page-friend-battle">
    <view class="card top">
      <view class="players-row">
        <view class="player">
          <image class="avatar" :src="self.avatarUrl || defaultAvatar" mode="aspectFill" />
          <view class="name">{{ self.nickName || "我" }}</view>
        </view>
        <view class="center">
          <view class="label">先手：{{ firstPlayer === selfOpenid ? "你" : "对手" }}</view>
          <view class="label">当前轮到：{{ currentTurn === selfOpenid ? "你" : "对手" }}</view>
        </view>
        <view class="player">
          <image class="avatar" :src="opponent.avatarUrl || defaultAvatar" mode="aspectFill" />
          <view class="name">{{ opponent.nickName || "对手" }}</view>
        </view>
      </view>
    </view>

    <view class="card history-card">
      <view class="history-title">对战记录</view>
      <scroll-view scroll-y class="history-list">
        <view class="round" v-for="item in rounds" :key="item.turn">
          <view class="round-no">回合 {{ item.turn }}</view>
          <view class="line">
            <text>你：{{ item.selfGuess ?? "-" }}</text>
            <text v-if="item.selfGuess">命中 {{ item.selfHitCount }}</text>
          </view>
          <view class="line">
            <text>对手：{{ item.opponentGuess ?? "-" }}</text>
            <text v-if="item.opponentGuess">命中 {{ item.opponentHitCount }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="card input-card">
      <view v-if="currentTurn === selfOpenid">
        <view class="sub">轮到你出手，对方数字为 {{ digitLength }} 位</view>
        <view class="digits">
          <view class="digit-slot" v-for="(_, idx) in digitLength" :key="idx">
            <text>{{ guess[idx] ?? "-" }}</text>
          </view>
        </view>
      </view>
      <view v-else class="sub">
        等待对手出手...
      </view>
    </view>

    <view class="keyboard" v-if="currentTurn === selfOpenid && !finished">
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
      <view class="row">
        <button class="btn-primary submit-btn" :disabled="!canSubmit" @tap="onSubmitGuess">
          提交猜测
        </button>
      </view>
    </view>

    <view v-if="finished" class="result-overlay">
      <view class="result-card">
        <view class="result-title">{{ isWinner ? "你赢了！" : "你输了..." }}</view>
        <view class="result-body">
          <view>你的数字：{{ selfSecret }}</view>
          <view>对手的数字：{{ opponentSecret }}</view>
          <view>总回合数：{{ rounds.length }}</view>
        </view>
        <view class="result-actions">
          <button class="btn-primary" @tap="goHome">返回首页</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { onLoad, onUnload } from "@dcloudio/uni-app";
import { reactive, computed } from "vue";

interface Round {
  turn: number;
  selfGuess?: string;
  selfHitCount?: number;
  opponentGuess?: string;
  opponentHitCount?: number;
}

const defaultAvatar = "/static/default-avatar.png";

const state = reactive({
  roomNo: "",
  digitLength: 3,
  selfOpenid: "",
  firstPlayer: "",
  currentTurn: "",
  self: { nickName: "", avatarUrl: "" },
  opponent: { nickName: "", avatarUrl: "" },
  rounds: [] as Round[],
  guess: [] as string[],
  finished: false,
  isWinner: false,
  selfSecret: "",
  opponentSecret: ""
});

const roomNo = computed(() => state.roomNo);
const digitLength = computed(() => state.digitLength);
const self = computed(() => state.self);
const opponent = computed(() => state.opponent);
const rounds = computed(() => state.rounds);
const guess = computed(() => state.guess);
const finished = computed(() => state.finished);
const isWinner = computed(() => state.isWinner);
const selfSecret = computed(() => state.selfSecret);
const opponentSecret = computed(() => state.opponentSecret);
const firstPlayer = computed(() => state.firstPlayer);
const currentTurn = computed(() => state.currentTurn);
const selfOpenid = computed(() => state.selfOpenid);

const canSubmit = computed(
  () => state.currentTurn === state.selfOpenid && state.guess.length === state.digitLength
);

onLoad((query) => {
  if (query.roomNo) state.roomNo = query.roomNo;
  // TODO: 从全局 store 中拿 selfOpenid / 用户信息
  // TODO: 通过 REST + WebSocket 拉取房间和历史状态，订阅房间事件
});

onUnload(() => {
  // TODO: 断开 WebSocket
});

const onKeyTap = (digit: string) => {
  if (state.guess.length >= state.digitLength) return;
  state.guess.push(digit);
};

const onBackspace = () => {
  state.guess.pop();
};

const onClear = () => {
  state.guess = [];
};

const onSubmitGuess = () => {
  if (!canSubmit.value) return;
  const guessStr = state.guess.join("");
  state.guess = [];
  // TODO: 通过 REST 或 WebSocket 提交本回合猜测，由后端广播结果并落在 rounds 中
};

const goHome = () => {
  uni.reLaunch({ url: "/pages/home/index" });
};
</script>

<style scoped>
.page-friend-battle {
  padding: 32rpx;
}

.players-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.player {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 9999rpx;
  background-color: #111827;
}

.name {
  margin-top: 8rpx;
  font-size: 26rpx;
}

.center {
  align-items: center;
  text-align: center;
}

.label {
  font-size: 24rpx;
  color: #9ca3af;
}

.history-card {
  margin-top: 24rpx;
}

.history-title {
  font-size: 28rpx;
  margin-bottom: 12rpx;
}

.history-list {
  max-height: 400rpx;
}

.round {
  padding: 16rpx 0;
  border-bottom: 1px solid #111827;
}

.round-no {
  font-size: 24rpx;
  color: #9ca3af;
  margin-bottom: 4rpx;
}

.line {
  display: flex;
  justify-content: space-between;
  font-size: 26rpx;
}

.input-card {
  margin-top: 16rpx;
}

.sub {
  font-size: 24rpx;
  color: #9ca3af;
}

.digits {
  margin-top: 12rpx;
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

.btn-primary {
  background-color: #22c55e;
  color: #0b1120;
  border-radius: 9999rpx;
  padding: 24rpx 40rpx;
  font-size: 30rpx;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  justify-content: center;
}

.result-overlay {
  position: fixed;
  left: 0;
  top: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-card {
  width: 80%;
  background-color: #020617;
  border-radius: 24rpx;
  padding: 32rpx;
  text-align: center;
}

.result-title {
  font-size: 32rpx;
  font-weight: 700;
  margin-bottom: 16rpx;
}

.result-body {
  font-size: 26rpx;
  color: #e5e7eb;
  margin-bottom: 24rpx;
}

.result-body view {
  margin-bottom: 8rpx;
}
</style>

