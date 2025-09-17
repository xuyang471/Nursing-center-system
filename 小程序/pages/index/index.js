// 首页逻辑
Page({
  data: {
    value: "home",
    customerId: null,
    mealMap: { breakfast: [], lunch: [], dinner: [] },
  },
  onLoad() {
    // 获取customerId（假设已存储在Storage）
    const customer = wx.getStorageSync("customer");
    if (customer && customer.customerId) {
      this.setData({ customerId: customer.customerId });
      this.fetchMeals(customer.customerId);
    } else {
      wx.showToast({ title: "未登录", icon: "none" });
      wx.reLaunch({ url: "/pages/login/login" });
    }
  },
  onShow() {
    this.setData({ value: "home" });
  },
  fetchMeals(customerId) {
    const today = this.formatDate(new Date());
    wx.request({
      url: "http://localhost:9000/customermealcalendar/get-meals",
      method: "GET",
      data: { customerId, time: today },
      header: { "X-Client-Type": "miniapp" },
      success: (res) => {
        if (res.data && res.data.data && res.data.data.length > 0) {
          const mealMap = { breakfast: [], lunch: [], dinner: [] };
          res.data.data.forEach((item) => {
            if (item.type == "breakfast") mealMap.breakfast.push(item);
            if (item.type === "lunch") mealMap.lunch.push(item);
            if (item.type === "dinner") mealMap.dinner.push(item);
          });
          this.setData({ mealMap });
        } else {
          this.setData({
            mealMap: { breakfast: [], lunch: [], dinner: [] },
          });
        }
      },
      fail: () => {
        wx.showToast({ title: "获取膳食失败", icon: "none" });
        this.setData({
          mealMap: { breakfast: [], lunch: [], dinner: [] },
        });
      },
    });
  },
  formatDate(date) {
    const y = date.getFullYear();
    const m = (date.getMonth() + 1).toString().padStart(2, "0");
    const d = date.getDate().toString().padStart(2, "0");
    return `${y}-${m}-${d}`;
  },
  onFunc1() {
    wx.navigateTo({ url: "/pages/project/project" });
  },
  onFunc2() {
    wx.navigateTo({ url: "/pages/record/record" });
  },
  onFunc3() {
    wx.navigateTo({ url: "/pages/checkout/checkout" });
  },
  onFunc4() {
    wx.navigateTo({ url: "/pages/out/out" });
  },
  onTabChange(e) {
    const { value } = e.detail;
    if (value === "home") return;
    if (value === "report") {
      this.setData({ value: "report" });
      wx.navigateTo({ url: "/pages/request/request" });
    }
    if (value === "meal") {
      this.setData({ value: "meal" });
      wx.navigateTo({ url: "/pages/meal/meal" });
    }
    if (value === "mine") {
      this.setData({ value: "mine" });
      wx.navigateTo({ url: "/pages/mine/mine" });
    }
  },
});
