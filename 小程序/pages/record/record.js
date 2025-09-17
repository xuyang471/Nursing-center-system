Page({
  data: {
    customerId: null,
    date: "",
    records: [],
  },
  onLoad() {
    const customer = wx.getStorageSync("customer");
    if (!customer || !customer.customerId) {
      wx.showToast({ title: "未登录", icon: "none" });
      wx.reLaunch({ url: "/pages/login/login" });
      return;
    }
    this.setData({ customerId: customer.customerId });
    this.fetchRecords();
  },
  fetchRecords() {
    const { customerId, date } = this.data;
    wx.request({
      url: "http://localhost:9000/nursingrecord/page",
      method: "GET",
      data: {
        customerId,
        current: 1,
        pageSize: 100,
        startTime: date || "",
      },
      header: { "X-Client-Type": "miniapp" },
      success: async (res) => {
        if (
          res.data.states === 200 &&
          res.data.data &&
          res.data.data.length > 0
        ) {
          const data = res.data.data;
          // 并发查项目名和护工名
          const enhanced = await Promise.all(
            data.map(async (item, idx) => {
              const projectName = await this.getProjectNameById(item.projectId);
              const careStaff = await this.getCareStaffNameById(item.userId);
              return {
                ...item,
                time: this.formatDateWithTime(item.time),
                projectName,
                careStaff,
                colorIndex: idx % 5,
              };
            })
          );
          this.setData({ records: enhanced });
        } else {
          this.setData({ records: [] });
        }
      },
      fail: () => {
        this.setData({ records: [] });
      },
    });
  },
  getProjectNameById(projectId) {
    return new Promise((resolve) => {
      wx.request({
        url: "http://localhost:9000/nursingproject/name",
        method: "GET",
        data: { projectId },
        header: { "X-Client-Type": "miniapp" },
        success: (res) => {
          if (
            res.data.states === 200 &&
            res.data.data &&
            res.data.data.projectName
          ) {
            resolve(res.data.data.projectName);
          } else {
            resolve("未知项目");
          }
        },
        fail: () => resolve("未知项目"),
      });
    });
  },
  getCareStaffNameById(userId) {
    return new Promise((resolve) => {
      wx.request({
        url: "http://localhost:9000/user/careStaff",
        method: "GET",
        data: { userId },
        header: { "X-Client-Type": "miniapp" },
        success: (res) => {
          if (res.data.states === 200 && res.data.data && res.data.data.name) {
            resolve(res.data.data.name);
          } else {
            resolve("未知护工");
          }
        },
        fail: () => resolve("未知护工"),
      });
    });
  },
  formatDateWithTime(date) {
    if (!date) return "";
    const d = new Date(date);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    const hours = String(d.getHours()).padStart(2, "0");
    const minutes = String(d.getMinutes()).padStart(2, "0");
    const seconds = String(d.getSeconds()).padStart(2, "0");
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  },
  onDateChange(e) {
    this.setData({ date: e.detail.value }, () => {
      this.fetchRecords();
    });
  },
  onSearch() {
    this.fetchRecords();
  },
  onReset() {
    this.setData({ date: "" });
    this.fetchRecords();
  },
  onBack() {
    wx.reLaunch({ url: "/pages/index/index" });
  },
});
