Page({
  data: {
    customerId: null,
    date: "",
    records: [],
    showDetail: false,
    detail: {},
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
      url: "http://localhost:9000/checkout/customerpage",
      method: "GET",
      data: {
        customerId,
        current: 1,
        pageSize: 100,
        startTime: date ? date + " 00:00:00" : "",
      },
      header: { "X-Client-Type": "miniapp" },
      success: (res) => {
        if (
          res.data.states === 200 &&
          res.data.data &&
          res.data.data.length > 0
        ) {
          const data = res.data.data.map((item, idx) => ({
            ...item,
            checkoutTime: this.formatDateWithTime(item.checkoutTime),
            checkoutTypeText: this.formatCheckoutType(item.checkoutType),
            statusText: this.formatStatus(item.status),
            checkTime: item.checkTime
              ? this.formatDateWithTime(item.checkTime)
              : "-",
            colorIndex: idx % 5,
          }));
          this.setData({ records: data });
        } else {
          this.setData({ records: [] });
        }
      },
      fail: () => {
        this.setData({ records: [] });
      },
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
  formatCheckoutType(type) {
    if (type === 0) return "正常退住";
    if (type === 1) return "死亡退住";
    if (type === 2) return "保留床位退住";
    return "-";
  },
  formatStatus(status) {
    if (status === 1) return "审核通过";
    if (status === 2) return "审核不通过";
    return "已提交";
  },
  onDateChange(e) {
    this.setData({ date: e.detail.value }, () => {
      this.fetchRecords();
    });
  },
  onCardTap(e) {
    const idx = e.currentTarget.dataset.idx;
    this.setData({
      showDetail: true,
      detail: this.data.records[idx],
    });
  },
  onCloseDetail() {
    this.setData({ showDetail: false });
  },
  onBack() {
    wx.reLaunch({ url: "/pages/index/index" });
  },
  onReset() {
    this.setData({ date: "" });
    this.fetchRecords();
  },
});
