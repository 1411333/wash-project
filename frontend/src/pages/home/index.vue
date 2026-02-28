<template>
  <view class="page-home">
    <view class="card user-card">
      <view class="user-info">
        <image class="avatar" :src="userInfo.avatarUrl || defaultAvatar" mode="aspectFill" />
        <view class="meta">
          <view class="nick">{{ userInfo.nickName || "未登录用户" }}</view>
          <view class="sub">
            总场次 {{ stats.totalMatches }} ｜ 胜率 {{ stats.winRate }}%
          </view>
        </view>
      </view>
    </view>

    <view class="actions">
      <button class="btn-primary action-btn" @tap="goAi">挑战 AI</button>
      <button class="btn-primary action-btn" @tap="createRoom">邀请好友</button>
      <button class="btn-primary action-btn" @tap="goRules">规则说明</button>
      <button class="btn-primary action-btn" @tap="goHistory">对战记录</button>
      <button class="btn-primary action-btn" @tap="goStats">胜率统计</button>
    </view>
  </view>
</template>

<script setup lang="ts">
const defaultAvatar = "/static/default-avatar.png";

const userInfo = {
  nickName: "",
  avatarUrl: ""
};

const stats = {
  totalMatches: 0,
  winRate: 0
};

const goAi = () => {
  uni.navigateTo({ url: "/pages/ai/level" });
};

const createRoom = () => {
  // TODO: 调用后端创建房间，再跳转等待页
  uni.navigateTo({ url: "/pages/room/waiting" });
};

const goRules = () => {
  uni.navigateTo({ url: "/pages/rules/index" });
};

const goHistory = () => {
  uni.navigateTo({ url: "/pages/history/index" });
};

const goStats = () => {
  uni.navigateTo({ url: "/pages/stats/index" });
};
</script>

<style scoped>
.page-home {
  padding: 40rpx 32rpx;
}

.user-card {
  margin-bottom: 48rpx;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 9999rpx;
  background-color: #111827;
}

.meta {
  margin-left: 24rpx;
}

.nick {
  font-size: 32rpx;
  font-weight: 600;
}

.sub {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}

.actions {
  display: flex;
  flex-direction: column;
  row-gap: 24rpx;
}

.btn-primary {
  background-color: #22c55e;
  color: #0b1120;
  border-radius: 9999rpx;
  padding: 24rpx 40rpx;
  font-size: 30rpx;
  font-weight: 600;
}

.action-btn {
  width: 100%;
  justify-content: center;
}
</style>

