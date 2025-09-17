import { createRouter, createWebHashHistory } from "vue-router";
import Home from "@/views/Home.vue";
import login from "@/views/login.vue";
import AdminCustomerList from "@/views/AdminCustomerList.vue";
import AdminBedHistory from "@/views/AdminBedHistory.vue";
import AdminBedInformation from "@/views/AdminBedInformation.vue";
import AdminCheckOutList from "@/views/AdminCheckOutList.vue";
import AdminCustomerLevel from "@/views/AdminCustomerLevel.vue";
import AdminCustomerMealCalendar from "@/views/AdminCustomerMealCalendar.vue";
import AdminCustomerNurse from "@/views/AdminCustomerNurse.vue";
import AdminCustomerProject from "@/views/AdminCustomerProject.vue";
import AdminCustomerService from "@/views/AdminCustomerService.vue";
import AdminLevelProject from "@/views/AdminLevelProject.vue";
import AdminMeal from "@/views/AdminMeal.vue";
import AdminMealCalendar from "@/views/AdminMealCalendar.vue";
import AdminNurse from "@/views/AdminNurse.vue";
import AdminNursingLevelLIst from "@/views/AdminNursingLevelLIst.vue";
import AdminNursingProject from "@/views/AdminNursingProject.vue";
import AdminNursingRecord from "@/views/AdminNursingRecord.vue";
import AdminOutList from "@/views/AdminOutList.vue";
import AdminUser from "@/views/AdminUser.vue";
import AdminNursingRecordDetail from "@/views/AdminNursingRecordDetail.vue";
import AdminCustomerBuyProject from "@/views/AdminCustomerBuyProject.vue";
import AdminHome from "@/views/AdminHome.vue";
import NursingHome from "@/views/NursingHome.vue";
import NursingIndex from "@/views/NursingIndex.vue";
import NursingRequest from "@/views/NursingRequest.vue";
import NursingService from "@/views/NursingService.vue";
import NursingCustomerService from "@/views/NursingCustomerService.vue";
import NursingCustomerRecord from "@/views/NursingCustomerRecord.vue";
import NursingCustomerCheckOut from "@/views/NursingCustomerCheckOut.vue";
import NursingCustomerOut from "@/views/NursingCustomerOut.vue";
import AdminCustomerMealDetail from "@/views/AdminCustomerMealDetail.vue";
import AdminProfile from "@/views/AdminProfile.vue";
import NursingProfile from "@/views/NursingProfile.vue";
const routes = [
  {
    path: "/admin",
    component: Home,
    children: [
      {
        path: "/admin/",
        component: AdminHome,
      },
      {
        path: "/admin/customer",
        component: AdminCustomerList,
        meta: { breadcrumbName: "客户列表" },
      },
      {
        path: "/admin/bedHistory",
        component: AdminBedHistory,
        meta: { breadcrumbName: "床位使用记录" },
      },
      {
        path: "/admin/BedInformation",
        component: AdminBedInformation,
        meta: { breadcrumbName: "床位示意图" },
      },
      {
        path: "/admin/CheckOutList",
        component: AdminCheckOutList,
        meta: { breadcrumbName: "退住列表" },
      },
      {
        path: "/admin/CustomerLevel",
        component: AdminCustomerLevel,
        meta: { breadcrumbName: "客户配置" },
      },
      {
        path: "/admin/CustomerMealCalendar",
        component: AdminCustomerMealCalendar,
        meta: { breadcrumbName: "客户膳食安排" },
      },
      {
        path: "/admin/CustomerNurse",
        component: AdminCustomerNurse,
        meta: { breadcrumbName: "查看所有护工" },
      },
      {
        path: "/admin/CustomerProject",
        component: AdminCustomerProject,
        meta: { breadcrumbName: "客户护理项目" },
      },
      {
        path: "/admin/CustomerService",
        component: AdminCustomerService,
        meta: { breadcrumbName: "客户服务" },
      },
      {
        path: "/admin/LevelProject",
        component: AdminLevelProject,
        meta: { breadcrumbName: "当前级别下的项目" },
      },
      {
        path: "/admin/Meal",
        component: AdminMeal,
        meta: { breadcrumbName: "餐食" },
      },
      {
        path: "/admin/MealCalendar",
        component: AdminMealCalendar,
        meta: { breadcrumbName: "膳食日历" },
      },
      {
        path: "/admin/Nurse",
        component: AdminNurse,
        meta: { breadcrumbName: "护工" },
      },
      {
        path: "/admin/NursingLevelLIst",
        component: AdminNursingLevelLIst,
        meta: { breadcrumbName: "护理等级" },
      },
      {
        path: "/admin/NursingProject",
        component: AdminNursingProject,
        meta: { breadcrumbName: "护理项目" },
      },
      {
        path: "/admin/NursingRecord",
        component: AdminNursingRecord,
        meta: { breadcrumbName: "护理记录" },
      },
      {
        path: "/admin/OutList",
        component: AdminOutList,
        meta: { breadcrumbName: "外出列表" },
      },
      {
        path: "/admin/User",
        component: AdminUser,
        meta: { breadcrumbName: "用户管理" },
      },
      {
        path: "/admin/NursingRecordDetail",
        component: AdminNursingRecordDetail,
        meta: { breadcrumbName: "详细用户护理记录" },
      },
      {
        path: "/admin/AdminCustomerBuyProject",
        component: AdminCustomerBuyProject,
        meta: { breadcrumbName: "为客户购买服务项目" },
      },

      {
        path: "/admin/customer-meal-config",
        component: AdminCustomerMealDetail,
        meta: { breadcrumbName: "给客户安排每日膳食" },
      },
      {
        path: "/admin/user-profile",
        component: AdminProfile,
        meta: { breadcrumbName: "个人中心" },
      },
    ],
  },
  {
    path: "/login",
    component: login,
  },
  {
    path: "/nursing",
    component: NursingIndex,
    children: [
      {
        path: "/nursing/",
        component: NursingHome,
        meta: { breadcrumbName: "首页" },
      },
      {
        path: "/nursing/request",
        component: NursingRequest,
        meta: { breadcrumbName: "申请外出/退住" },
      },
      {
        path: "/nursing/service",
        component: NursingService,
        meta: { breadcrumbName: "日常护理" },
      },
      {
        path: "/nursing/customerService",
        component: NursingCustomerService,
        meta: { breadcrumbName: "客户护理" },
      },
      {
        path: "/nursing/customerRecord",
        component: NursingCustomerRecord,
        meta: { breadcrumbName: "客户护理记录" },
      },
      {
        path: "/nursing/CustomerCheckOut",
        component: NursingCustomerCheckOut,
        meta: { breadcrumbName: "客户退住记录" },
      },
      {
        path: "/nursing/CustomerOut",
        component: NursingCustomerOut,
        meta: { breadcrumbName: "客户外出记录" },
      },
      {
        path: "/nursing/user-profile",
        component: NursingProfile,
        meta: { breadcrumbName: "个人中心" },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem("token");
  const userType = localStorage.getItem("userType"); // '0' 或 '1'

  // 放行登录页
  if (to.path === "/login") {
    return next();
  }

  // 检查 token
  if (!token) {
    return next("/login");
  }

  // 有 token 时检查用户类型权限
  if (userType === "0" && !to.path.startsWith("/admin")) {
    // 管理员试图访问非管理员路由
    next("/admin");
  } else if (userType === "1" && !to.path.startsWith("/nursing")) {
    // 护理员试图访问非护理员路由
    next("/nursing");
  } else {
    next();
  }
});

export default router;
