Page({
  data: {
    mealTypes: [
      { type: "breakfast", label: "早餐" },
      { type: "lunch", label: "午餐" },
      { type: "dinner", label: "晚餐" },
    ],
    currentType: "breakfast",
    meals: [],
    showDialog: false,
    selectedMeal: null,
    remark: "",
    value: "meal",
  },
  onLoad() {
    this.fetchMeals();
  },
  onShow() {
    this.setData({ value: "meal" });
  },
  onTabChange(e) {
    const { value } = e.detail;
    if (value === "home") wx.reLaunch({ url: "/pages/index/index" });
    if (value === "meal") return;
    if (value === "report") wx.reLaunch({ url: "/pages/request/request" });
    if (value === "mine") wx.reLaunch({ url: "/pages/mine/mine" });
  },
  onMealTypeChange(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ currentType: type }, () => {
      this.fetchMeals();
    });
  },
  fetchMeals() {
    const today = this.formatDate(new Date());
    const { currentType } = this.data;
    console.log("请求膳食:", { today, currentType });
    wx.request({
      url: "http://localhost:9000/mealcalendar/get-meals-by-type",
      method: "GET",
      data: { date: today, type: currentType },
      header: { "X-Client-Type": "miniapp" },
      success: (res) => {
        console.log("膳食响应:", res);
        if (res.data) {
          console.log("设置meals:", res.data);
          this.setData({ meals: res.data });
        } else {
          this.setData({ meals: [] });
        }
      },
      fail: (err) => {
        console.log("膳食请求失败:", err);
        this.setData({ meals: [] });
      },
    });
  },
  getImageFileName(imagePath) {
    if (!imagePath) return "";
    const idx = imagePath.lastIndexOf("/");
    return idx !== -1 ? imagePath.substring(idx + 1) : imagePath;
  },
  onMealTap(e) {
    let meal = e.currentTarget.dataset.meal;
    // 处理image字段，确保只保留文件名
    if (meal.image) {
      meal = { ...meal, image: this.getImageFileName(meal.image) };
    }
    console.log("点击餐食卡片:", meal);
    this.setData({ showDialog: true, selectedMeal: meal, remark: "" });
  },
  onRemarkChange(e) {
    this.setData({ remark: e.detail.value });
  },
  onDialogCancel() {
    this.setData({ showDialog: false, selectedMeal: null, remark: "" });
  },
  onDialogConfirm() {
    const customer = wx.getStorageSync("customer");
    const customerId = customer?.customerId;
    const { selectedMeal, remark } = this.data;
    const now = this.formatDateTime(new Date());
    console.log("提交膳食安排:", {
      customerId,
      calendarId: selectedMeal && selectedMeal.calendarId,
      time: now,
      info: remark,
      selectedMeal,
    });
    wx.request({
      url: "http://localhost:9000/customermealcalendar/add-meal",
      method: "POST",
      data: {
        customerId,
        calendarId: selectedMeal && selectedMeal.calendarId,
        time: now,
        info: remark,
      },
      header: {
        "content-type": "application/json",
        "X-Client-Type": "miniapp",
      },
      success: (res) => {
        console.log("提交响应:", res);
        wx.showToast({ title: "提交成功", icon: "success" });
        this.setData({ showDialog: false, selectedMeal: null, remark: "" });
        this.fetchMeals();
      },
      fail: (err) => {
        console.log("提交失败:", err);
        wx.showToast({ title: "提交失败", icon: "none" });
      },
    });
  },
  onBack() {
    wx.reLaunch({ url: "/pages/index/index" });
  },
  formatDate(date) {
    const y = date.getFullYear();
    const m = (date.getMonth() + 1).toString().padStart(2, "0");
    const d = date.getDate().toString().padStart(2, "0");
    return `${y}-${m}-${d}`;
  },
  formatDateTime(date) {
    const y = date.getFullYear();
    const m = (date.getMonth() + 1).toString().padStart(2, "0");
    const d = date.getDate().toString().padStart(2, "0");
    const h = date.getHours().toString().padStart(2, "0");
    const min = date.getMinutes().toString().padStart(2, "0");
    const s = date.getSeconds().toString().padStart(2, "0");
    return `${y}-${m}-${d} ${h}:${min}:${s}`;
  },
});
 