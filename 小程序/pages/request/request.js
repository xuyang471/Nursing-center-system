Page({
  data: {
    type: "out",
    loading: false,
    form: {
      // 外出
      outReason: "",
      outTime: "",
      planTime: "",
      people: "",
      relationship: "",
      tel: "",
      // 退住
      checkoutType: "",
      checkoutReason: "",
      checkoutTime: "",
    },
    showOutTimePicker: false,
    showPlanTimePicker: false,
    showCheckoutTimePicker: false,
    value: "report",
  },
  onShow() {
    this.setData({ value: "report" });
  },
  onBack() {
    wx.reLaunch({ url: "/pages/index/index" });
  },

  onSwitchType(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ type });
    // 清空表单
    this.setData({
      form: {
        outReason: "",
        outTime: "",
        planTime: "",
        people: "",
        relationship: "",
        tel: "",
        checkoutType: "",
        checkoutReason: "",
        checkoutTime: "",
      },
    });
  },
  onInput(e) {
    const value = e.detail.value;
    const name = e.currentTarget.dataset.name || e.currentTarget.name;
    if (!name) {
      console.error("onInput: name not found", e);
      return;
    }
    this.setData({ [`form.${name}`]: value });
  },
  onOutTimeChange(e) {
    this.setData({ "form.outTime": e.detail.value, showOutTimePicker: false });
  },
  onPlanTimeChange(e) {
    this.setData({
      "form.planTime": e.detail.value,
      showPlanTimePicker: false,
    });
  },
  onCheckoutTimeChange(e) {
    this.setData({
      "form.checkoutTime": e.detail.value,
      showCheckoutTimePicker: false,
    });
  },
  onCheckoutTypeChange(e) {
    this.setData({ "form.checkoutType": e.detail.value });
  },
  onPickerTap(e) {
    console.log("picker tapped:", e);
  },
  onOutTimeTap() {
    this.setData({ showOutTimePicker: true });
  },
  onPlanTimeTap() {
    this.setData({ showPlanTimePicker: true });
  },
  onCheckoutTimeTap() {
    this.setData({ showCheckoutTimePicker: true });
  },
  onOutTimeConfirm(e) {
    this.setData({
      "form.outTime": e.detail.value,
      showOutTimePicker: false,
    });
  },
  onPlanTimeConfirm(e) {
    this.setData({
      "form.planTime": e.detail.value,
      showPlanTimePicker: false,
    });
  },
  onCheckoutTimeConfirm(e) {
    this.setData({
      "form.checkoutTime": e.detail.value,
      showCheckoutTimePicker: false,
    });
  },
  onPickerCancel() {
    this.setData({
      showOutTimePicker: false,
      showPlanTimePicker: false,
      showCheckoutTimePicker: false,
    });
  },
  onTabChange(e) {
    const { value } = e.detail;
    if (value === "home") wx.reLaunch({ url: "/pages/index/index" });
    if (value === "meal") wx.reLaunch({ url: "/pages/meal/meal" });
    if (value === "report") return;
    if (value === "mine") wx.reLaunch({ url: "/pages/mine/mine" });
  },
  async onSubmit(e) {
    this.setData({ loading: true });
    const { type, form } = this.data;
    const customer = wx.getStorageSync("customer");
    const customerId = customer?.customerId;
    // 表单校验
    if (type === "out" && !form.outReason.trim()) {
      wx.showToast({ title: "请填写外出事由", icon: "none" });
      this.setData({ loading: false });
      return;
    }
    if (type === "checkout" && !form.checkoutReason.trim()) {
      wx.showToast({ title: "请填写退住原因", icon: "none" });
      this.setData({ loading: false });
      return;
    }
    let url = "",
      data = {};
    if (type === "out") {
      url = "http://localhost:9000/outrecord/add";
      data = {
        customerId, // 新增
        outReason: form.outReason,
        outTime: form.outTime,
        planTime: form.planTime,
        people: form.people,
        relationship: form.relationship,
        tel: form.tel,
        status: 0,
      };
    } else {
      url = "http://localhost:9000/checkout/add";
      data = {
        customerId,
        checkoutType: form.checkoutType,
        checkoutReason: form.checkoutReason,
        checkoutTime: form.checkoutTime,
        status: 0,
      };
    }
    wx.request({
      url,
      method: "POST",
      data,
      header: {
        "content-type": "application/json",
        "X-Client-Type": "miniapp",
      },
      success: (res) => {
        if (res.data.states === 200) {
          wx.showToast({ title: "提交成功", icon: "success" });
          if (type === "out") {
            wx.redirectTo({ url: "/pages/out/out" });
          } else {
            wx.redirectTo({ url: "/pages/checkout/checkout" });
          }
        } else {
          wx.showToast({ title: res.data.msg || "提交失败", icon: "none" });
        }
      },
      fail: () => {
        wx.showToast({ title: "请求失败", icon: "none" });
      },
      complete: () => {
        this.setData({ loading: false });
      },
    });
  },
});
