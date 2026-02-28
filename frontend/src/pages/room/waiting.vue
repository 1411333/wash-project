<template>
  <view class="page-waiting">
    <view class="card header">
      <view class="title">好友对战房间</view>
      <view class="sub">房间号：{{ roomNo || "-" }}</view>
      <view class="sub" v-if="countdown > 0">房间将在 {{ countdown }} 秒后自动失效</view>
    </view>

    <view class="card players">
      <view class="player">
        <image class="avatar" :src="owner.avatarUrl || defaultAvatar" mode="aspectFill" />
        <view class="name">
          {{ owner.nickName || "房主" }}
          <text class="tag">房主</text>
        </view>
      </view>
      <view class="player">
        <image class="avatar" :src="guest?.avatarUrl || defaultAvatar" mode="aspectFill" />
        <view class="name">
          {{ guest?.nickName || "等待好友加入..." }}
        </view>
      </view>
    </view>

    <view class="tips">
      <button class="btn-primary full" @tap="shareRoom">邀请好友进入房间</button>
    </view>

    <view class="footer">
      <button class="btn-primary full" v-if="isOwner" @tap="dismissRoom">
        解散房间
      </button>
      <button class="btn-primary full" v-else @tap="leaveRoom">
        退出房间
      </button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { onLoad, onUnload } from "@dcloudio/uni-app";
import { reactive, computed } from "vue";

const defaultAvatar = "/static/default-avatar.png";

const state = reactive({
  roomNo: "",
  countdown: 180,
  timer: 0 as any,
  owner: { nickName: "", avatarUrl: "" },
  guest: null as null | { nickName: string; avatarUrl: string },
  isOwner: true
});

const roomNo = computed(() => state.roomNo);
const countdown = computed(() => state.countdown);
const owner = computed(() => state.owner);
const guest = computed(() => state.guest);
const isOwner = computed(() => state.isOwner);

onLoad((query) => {
  if (query.roomNo) state.roomNo = query.roomNo;
  // TODO: 调用后端获取房间详情、判断是否房主、初始化 WebSocket
  startTimer();
});

onUnload(() => {
  clearInterval(state.timer);
  // TODO: 关闭 WebSocket
});

const startTimer = () => {
  state.timer = setInterval(() => {
    if (state.countdown > 0) {
      state.countdown -= 1;
    } else {
      clearInterval(state.timer);
      uni.showToast({ title: "房间已超时", icon: "none" });
      uni.reLaunch({ url: "/pages/home/index" });
    }
  }, 1000);
};

const shareRoom = () => {
  uni.showToast({ title: "请使用右上角菜单进行转发", icon: "none" });
};

const dismissRoom = () => {
  uni.showModal({
    title: "解散房间",
    content: "确定要解散当前房间吗？",
    success(res) {
      if (res.confirm) {
        // TODO: 调用后端解散接口
        uni.reLaunch({ url: "/pages/home/index" });
      }
    }
  });
};

const leaveRoom = () => {
  uni.showModal({
    title: "退出房间",
    content: "确定要退出当前房间吗？",
    success(res) {
      if (res.confirm) {
        // TODO: 调用后端退出接口
        uni.reLaunch({ url: "/pages/home/index" });
      }
    }
  });
};
</script>

<style scoped>
.page-waiting {
  padding: 32rpx;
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

.players {
  margin-top: 24rpx;
}

.player {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}

.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 9999rpx;
  background-color: #111827;
}

.name {
  margin-left: 16rpx;
  font-size: 28rpx;
}

.tag {
  margin-left: 8rpx;
  font-size: 22rpx;
  color: #22c55e;
}

.tips {
  margin-top: 24rpx;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 40rpx;
  padding: 0 32rpx;
}

.btn-primary {
  background-color: #22c55e;
  color: #0b1120;
  border-radius: 9999rpx;
  padding: 24rpx 40rpx;
  font-size: 30rpx;
  font-weight: 600;
}

.full {
  width: 100%;
  justify-content: center;
}
</style>

