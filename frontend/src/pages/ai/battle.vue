<template>
  <view class="page-battle">
    <view class="card header">
      <view class="title">AI 对战（{{ aiLevelLabel }}）</view>
      <view class="sub">
        当前轮到：<text class="highlight">{{ currentTurn === "player" ? "你" : "AI" }}</text>
      </view>
    </view>

    <view class="card history-card">
      <view class="history-title">对战记录</view>
      <scroll-view scroll-y class="history-list">
        <view class="round" v-for="item in rounds" :key="item.turn">
          <view class="round-no">回合 {{ item.turn }}</view>
          <view class="line">
            <text>你：{{ item.playerGuess ?? "-" }}</text>
            <text v-if="item.playerGuess">命中 {{ item.playerHitCount }}</text>
          </view>
          <view class="line">
            <text>AI：{{ item.aiGuess ?? "-" }}</text>
            <text v-if="item.aiGuess">命中 {{ item.aiHitCount }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="card input-card">
      <view v-if="currentTurn === 'player'">
        <view class="sub">轮到你猜，对方数字为 {{ digitLength }} 位</view>
        <view class="digits">
          <view class="digit-slot" v-for="(_, idx) in digitLength" :key="idx">
            <text>{{ guess[idx] ?? "-" }}</text>
          </view>
        </view>
      </view>
      <view v-else class="sub">
        AI 思考中...
      </view>
    </view>

    <view class="keyboard" v-if="currentTurn === 'player' && !finished">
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
        <view class="result-title">{{ isPlayerWinner ? "你赢了！" : "你输了..." }}</view>
        <view class="result-body">
          <view>你的数字：{{ playerSecret }}</view>
          <view>AI 的数字：{{ aiSecret }}</view>
          <view>总回合数：{{ rounds.length }}</view>
        </view>
        <view class="result-actions">
          <button class="btn-primary" @tap="playAgain">再来一局</button>
          <button class="btn-primary" @tap="goHome">返回首页</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { onLoad } from "@dcloudio/uni-app";
import { reactive, computed } from "vue";

interface Round {
  turn: number;
  playerGuess?: string;
  playerHitCount?: number;
  aiGuess?: string;
  aiHitCount?: number;
}

const state = reactive({
  aiLevel: "easy",
  digitLength: 3,
  playerSecret: "",
  aiSecret: "",
  currentTurn: "player" as "player" | "ai",
  guess: [] as string[],
  rounds: [] as Round[],
  finished: false,
  isPlayerWinner: false
});

const aiLevelLabel = computed(() => {
  if (state.aiLevel === "easy") return "初级";
  if (state.aiLevel === "medium") return "中级";
  return "高级";
});

const digitLength = computed(() => state.digitLength);
const guess = computed(() => state.guess);
const rounds = computed(() => state.rounds);
const finished = computed(() => state.finished);
const isPlayerWinner = computed(() => state.isPlayerWinner);
const playerSecret = computed(() => state.playerSecret);
const aiSecret = computed(() => state.aiSecret);
const currentTurn = computed(() => state.currentTurn);

const canSubmit = computed(
  () => state.currentTurn === "player" && state.guess.length === state.digitLength
);

onLoad((query) => {
  if (query.aiLevel) state.aiLevel = query.aiLevel as any;
  if (query.digitLength) {
    const len = Number(query.digitLength);
    if ([3, 4, 5].includes(len)) state.digitLength = len;
  }
  if (query.secret) {
    state.playerSecret = query.secret;
  }
  // TODO: 后端生成 AI secret / 初始化对局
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

const calcHit = (a: string, b: string) => {
  let cnt = 0;
  for (let i = 0; i < a.length; i++) {
    if (a[i] === b[i]) cnt++;
  }
  return cnt;
};

const onSubmitGuess = () => {
  if (!canSubmit.value) return;
  const guessStr = state.guess.join("");
  const turn = state.rounds.length + 1;
  const hit = calcHit(guessStr, state.aiSecret);

  const round: Round = {
    turn,
    playerGuess: guessStr,
    playerHitCount: hit
  };

  state.rounds.push(round);
  state.guess = [];

  if (hit === state.digitLength) {
    state.finished = true;
    state.isPlayerWinner = true;
    // TODO: 通知后端记录结果
    return;
  }

  state.currentTurn = "ai";
  // TODO: 调用后端 AI 接口获取 AI 猜测，更新 round.aiGuess / aiHitCount，再判断胜负与轮转
};

const playAgain = () => {
  uni.reLaunch({ url: "/pages/ai/level" });
};

const goHome = () => {
  uni.reLaunch({ url: "/pages/home/index" });
};
</script>

<style scoped>
.page-battle {
  padding: 32rpx;
}

.header {
  margin-bottom: 24rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 600;
}

.sub {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}

.highlight {
  color: #22c55e;
}

.history-card {
  margin-bottom: 24rpx;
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
  margin-bottom: 16rpx;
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
  margin-top: 8rpx;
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

.submit-btn {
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

.result-actions button {
  margin-top: 8rpx;
  width: 100%;
  justify-content: center;
}
</style>

