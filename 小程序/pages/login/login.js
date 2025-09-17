Page({
  data: {
    tel: "",
    password: "",
  },
  onTelInput(e) {
    this.setData({ tel: e.detail.value });
  },
  onPwdInput(e) {
    this.setData({ password: e.detail.value });
  },
  onLogin() {
    const { tel, password } = this.data;
    if (!/^\d{11}$/.test(tel)) {
      wx.showToast({ title: "请输入正确手机号", icon: "none" });
      return;
    }
    if (!password) {
      wx.showToast({ title: "请输入密码", icon: "none" });
      return;
    }
    wx.request({
      url: "http://localhost:9000/customer/login",
      method: "POST",
      data: { tel, password },
      header: {
        "content-type": "application/json",
        "X-Client-Type": "miniapp",
      },
      success: (res) => {
        console.log("登录response:", res);
        if (res.data.states === 200) {
          wx.setStorageSync("customer", res.data.data);
          wx.showToast({ title: "登录成功", icon: "success" });
          wx.reLaunch({ url: "/pages/index/index" });
        } else {
          wx.showToast({
            title: res.data.msg || "账号或密码错误",
            icon: "none",
          });
        }
      },
      fail: () => {
        wx.showToast({ title: "网络错误", icon: "none" });
      },
    });
  },
});
