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
      url: "http://localhost:9000/outrecord/customerpage",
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
            outTime: this.formatDateWithTime(item.outTime),
            planTime: this.formatDateWithTime(item.planTime),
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
  formatStatus(status) {
    if (status === 1) return "审批通过";
    if (status === 2) return "审批不通过";
    return "已提交";
  },
  onDateChange(e) {
    this.setData({ date: e.detail.value }, () => {
      this.fetchRecords();
    });
  },
  onCardTap(e) {
    const idx = e.currentTarget.dataset.idx;
    const detail = { ...this.data.records[idx], tempInTime: "" };
    // 格式化 inTime
    if (detail.inTime) {
      detail.inTime = this.formatDateWithTime(detail.inTime);
    }
    // 设置进度条
    if (detail.status === 0) {
      detail.progress = 30;
    } else if (detail.status === 1 || detail.status === 2) {
      detail.progress = 100;
    } else {
      detail.progress = 0;
    }
    this.setData({
      showDetail: true,
      detail,
    });
  },
  onInTimeInput(e) {
    this.setData({ "detail.tempInTime": e.detail.value });
  },
  onInTimePickerChange(e) {
    this.setData({
      "detail.tempInTime": e.detail.value,
    });
  },
  onSaveInTime() {
    const { detail } = this.data;
    if (!detail.tempInTime) {
      wx.showToast({ title: "请选择时间", icon: "none" });
      return;
    }
    // 保存逻辑，调用后端接口
    wx.request({
      url: "http://localhost:9000/outrecord/updateInTime",
      method: "POST",
      data: { outId: detail.outId, inTime: detail.tempInTime },
      header: {
        "content-type": "application/x-www-form-urlencoded",
        "X-Client-Type": "miniapp",
      },
      success: (res) => {
        if (res.data.states === 200) {
          wx.showToast({ title: "保存成功", icon: "success" });
          this.setData({ showDetail: false });
          this.fetchRecords();
        } else {
          wx.showToast({ title: "保存失败", icon: "none" });
        }
      },
      fail: () => {
        wx.showToast({ title: "请求失败", icon: "none" });
      },
    });
  },
  onCancelRecord() {
    const { detail } = this.data;
    wx.showModal({
      title: "撤销确认",
      content: "确定要撤销该外出记录吗？",
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: "http://localhost:9000/outrecord/delete",
            method: "POST",
            data: { outId: detail.outId },
            header: {
              "content-type": "application/x-www-form-urlencoded",
              "X-Client-Type": "miniapp",
            },
            success: (res) => {
              if (res.data.states === 200) {
                wx.showToast({ title: "撤销成功", icon: "success" });
                this.setData({ showDetail: false });
                this.fetchRecords();
              } else {
                wx.showToast({ title: "撤销失败", icon: "none" });
              }
            },
            fail: () => {
              wx.showToast({ title: "请求失败", icon: "none" });
            },
          });
        }
      },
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
