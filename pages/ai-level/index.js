Page({
  data: {
    aiLevel: "easy",
    digitLength: 3,
    canNext: true
  },

  onLevelChange(e) {
    this.setData({
      aiLevel: e.detail.value
    });
  },

  onDigitTap(e) {
    const len = Number(e.currentTarget.dataset.len);
    this.setData({
      digitLength: len
    });
  },

  onNext() {
    const { aiLevel, digitLength } = this.data;
    wx.navigateTo({
      url: `/pages/secret-setup/index?mode=ai&aiLevel=${aiLevel}&digitLength=${digitLength}`
    });
  }
});

