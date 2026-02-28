Page({
  data: {
    userInfo: {},
    stats: {
      totalMatches: 0,
      winRate: 0
    }
  },

  onLoad() {
    // TODO: 从全局或后端加载用户信息与统计
  },

  onGoAi() {
    wx.navigateTo({
      url: "/pages/ai-level/index"
    });
  },

  onCreateRoom() {
    // TODO: 调用后端创建房间，成功后跳转等待页
    wx.navigateTo({
      url: "/pages/room-waiting/index"
    });
  },

  onShowRules() {
    wx.navigateTo({
      url: "/pages/rules/index"
    });
  },

  onGoHistory() {
    wx.navigateTo({
      url: "/pages/match-history/index"
    });
  },

  onGoStats() {
    wx.navigateTo({
      url: "/pages/statistics/index"
    });
  }
});

