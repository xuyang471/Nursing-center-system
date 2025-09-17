Page({
  data: {
    user: {},
    value: "mine",
  },
  onLoad() {
    const user = wx.getStorageSync("customer") || {};
    this.setData({ user });
  },
  onShow() {
    this.setData({ value: "mine" });
  },
  toInfo() {
    wx.navigateTo({ url: "/pages/info/info" });
  },
  toMenu(e) {
    const url = e.currentTarget.dataset.url;
    wx.navigateTo({ url });
  },
  toLogout() {
    wx.removeStorageSync("customer");
    wx.reLaunch({ url: "/pages/login/login" });
  },
  toRecord() {
    wx.navigateTo({ url: "/pages/record/record" });
  },
  toOut() {
    wx.navigateTo({ url: "/pages/out/out" });
  },
  toCheckout() {
    wx.navigateTo({ url: "/pages/checkout/checkout" });
  },
  toProject() {
    wx.navigateTo({ url: "/pages/project/project" });
  },
  onTabChange(e) {
    const { value } = e.detail;
    if (value === "home") wx.reLaunch({ url: "/pages/index/index" });
    if (value === "meal") wx.reLaunch({ url: "/pages/meal/meal" });
    if (value === "report") wx.reLaunch({ url: "/pages/request/request" });
    if (value === "mine") return;
  },
});
