Page({
  data: {
    user: {},
    showPwdDialog: false,
    newPwd: "",
    confirmPwd: "",
  },
  onLoad() {
    const user = wx.getStorageSync("customer") || {};
    // 补充字段，防止undefined
    this.setData({
      user: {
        ...user,
        age: user.age || "--",
        idCard: user.idCard || "--",
        bloodType: user.bloodType || "--",
        familyName: user.familyName || "--",
      },
    });
  },
  openPwdDialog() {
    this.setData({ showPwdDialog: true, newPwd: "", confirmPwd: "" });
  },
  closePwdDialog() {
    this.setData({ showPwdDialog: false });
  },
  onPwdInput(e) {
    this.setData({ newPwd: e.detail.value });
  },
  onConfirmPwdInput(e) {
    this.setData({ confirmPwd: e.detail.value });
  },
  submitPwd() {
    const { newPwd, confirmPwd, user } = this.data;
    if (!newPwd || !confirmPwd) {
      wx.showToast({ title: "请输入新密码", icon: "none" });
      return;
    }
    if (newPwd !== confirmPwd) {
      wx.showToast({ title: "两次密码不一致", icon: "none" });
      return;
    }
    wx.request({
      url: "http://localhost:9000/customer/updatePassword",
      method: "POST",
      data: { customerId: user.customerId, password: newPwd },
      header: {
        "content-type": "application/json",
        "X-Client-Type": "miniapp",
      },
      success: (res) => {
        if (res.data && res.data.states === 200) {
          wx.showToast({ title: "修改成功", icon: "success" });
          wx.removeStorageSync("customer");
          setTimeout(() => {
            wx.reLaunch({ url: "/pages/login/login" });
          }, 1000);
        } else {
          wx.showToast({ title: res.data.msg || "修改失败", icon: "none" });
        }
      },
      fail: () => {
        wx.showToast({ title: "请求失败", icon: "none" });
      },
    });
  },
  onBack() {
    wx.navigateTo({ url: "/pages/mine/mine" });
  },
});
