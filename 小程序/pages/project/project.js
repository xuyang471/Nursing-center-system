Page({
  data: {
    customer: null,
    projects: [],
    filteredProjects: [],
    search: "",
    showRenewModal: false, // 弹窗显示
    renewInfo: {
      customerId: "",
      projectId: "",
      projectName: "",
      money: "",
      remaining: "",
      addQuantity: 1,
      deadline: "",
      num: 1, // 周期护理频次
      totalPrice: 0,
    },
  },
  onLoad() {
    // 获取customer
    const customer = wx.getStorageSync("customer");
    if (!customer || !customer.customerId) {
      wx.showToast({ title: "未登录", icon: "none" });
      wx.reLaunch({ url: "/pages/login/login" });
      return;
    }
    this.setData({ customer });
    this.fetchProjects(customer.customerId);
  },
  fetchProjects(customerId) {
    wx.request({
      url: "http://localhost:9000/customerproject/projects",
      method: "GET",
      data: {
        customerId,
        current: 1,
        pageSize: 9999,
        projectName: this.data.search || "",
      },
      header: { "X-Client-Type": "miniapp" },
      success: (res) => {
        const arr = res.data.data || [];
        // 并发查详情
        Promise.all(
          arr.map((item) =>
            this.getProjectInfo(item.projectId).then((info) => ({
              ...item,
              ...info,
            }))
          )
        ).then((fullList) => {
          // 随机分配颜色
          fullList.forEach((item) => {
            item.colorIndex = Math.floor(Math.random() * 5);
          });
          // 关键：同步 levelId 到 customer
          if (fullList.length > 0) {
            const customer = this.data.customer || {};
            customer.levelId = fullList[0].levelId; // 取第一个项目的 levelId
            this.setData({
              customer,
              projects: fullList,
              filteredProjects: fullList,
            });
          } else {
            this.setData({
              projects: [],
              filteredProjects: [],
            });
          }
          console.log("filteredProjects", this.data.filteredProjects);
        });
      },
    });
  },
  getProjectInfo(projectId) {
    return new Promise((resolve) => {
      wx.request({
        url: "http://localhost:9000/nursingproject/name",
        method: "GET",
        data: { projectId },
        header: { "X-Client-Type": "miniapp" },
        success: (res) => {
          console.log("项目详情", res.data.data); // 打印看字段
          resolve(res.data && res.data.data ? res.data.data : {});
        },
        fail: () => resolve({}),
      });
    });
  },
  onSearchInput(e) {
    const value = e.detail.value.trim();
    this.setData({ search: value });
    if (!value) {
      this.setData({ filteredProjects: this.data.projects });
      return;
    }
    const filtered = this.data.projects.filter(
      (item) => item.projectName && item.projectName.includes(value)
    );
    this.setData({ filteredProjects: filtered });
  },
  colorClass(index) {
    return "color" + (index % 5);
  },
  onCardTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/projectDetail/projectDetail?projectId=${id}`,
    });
  },
  onRenew(e) {
    const id = e.currentTarget.dataset.id;
    const item = this.data.filteredProjects.find((i) => i.projectId === id);
    const addQuantity = 1;
    const num = item.num || 1;
    const money = Number(item.money) || 0;
    const totalPrice = addQuantity * num * money;
    this.setData({
      showRenewModal: true,
      renewInfo: {
        customerId: this.data.customer.customerId,
        projectId: item.projectId,
        projectName: item.projectName,
        money: money,
        remaining: item.remaining,
        addQuantity: addQuantity,
        deadline: item.deadline,
        num: num,
        totalPrice: totalPrice,
      },
    });
  },
  onRenewQuantityChange(e) {
    const addQuantity = e.detail.value;
    const { num, money } = this.data.renewInfo;
    const totalPrice = addQuantity * num * money;
    this.setData({
      "renewInfo.addQuantity": addQuantity,
      "renewInfo.totalPrice": totalPrice,
    });
  },
  onRenewDeadlinePick(e) {
    this.setData({ "renewInfo.deadline": e.detail.value });
  },
  onRenewCancel() {
    this.setData({ showRenewModal: false });
  },
  onRenewConfirm() {
    const { customerId, projectId, addQuantity, deadline, num, remaining } =
      this.data.renewInfo;
    const additionalQuantity = addQuantity * num;
    // 构造 x-www-form-urlencoded 字符串
    const params = `customerId=${encodeURIComponent(
      customerId
    )}&projectId=${encodeURIComponent(
      projectId
    )}&originalQuantity=${encodeURIComponent(
      remaining
    )}&additionalQuantity=${encodeURIComponent(
      additionalQuantity
    )}&deadline=${encodeURIComponent(deadline)}`;
    wx.request({
      url: "http://localhost:9000/customerproject/renew",
      method: "POST",
      data: params,
      header: {
        "content-type": "application/x-www-form-urlencoded",
        "X-Client-Type": "miniapp",
      },
      success: (res) => {
        if (res.data.states === 200) {
          wx.showToast({ title: "续费成功", icon: "success" });
          this.setData({ showRenewModal: false });
          this.fetchProjects(customerId);
        } else {
          wx.showToast({ title: "续费失败", icon: "none" });
        }
      },
      fail: () => {
        wx.showToast({ title: "请求失败", icon: "none" });
      },
    });
  },
  onBack() {
    wx.reLaunch({ url: "/pages/index/index" });
  },
});
