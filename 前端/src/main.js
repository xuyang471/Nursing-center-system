import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";

import axios from "axios";
//完成全局组件注册
// 配置vue实例
const app = createApp(App);
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";
import zhCn from "element-plus/dist/locale/zh-cn.mjs";
import * as ElementPlusIconsVue from "@element-plus/icons-vue";
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 全局后端访问地址配置
axios.defaults.baseURL = "http://localhost:9000";
// 把配置好的axios对象设为vue实例的全局属性

//请求拦截器
axios.interceptors.request.use(
  function (config) {
    console.log("在发送请求之前做些什么");
    // 利用前端session获取令牌信息
    let token = localStorage.getItem("token");
    if (token) {
      console.log("令牌：" + token);
      // 把令牌加入请求的头部报文中
      // 给请求对象的头部报文中增加一个键，名为token
      config.headers["token"] = token;
    }
    return config;
  },
  function (error) {
    console.log("对请求错误做些什么");
    return Promise.reject(error);
  }
);

//响应拦截器
axios.interceptors.response.use(
  function (response) {
    console.log("在响应之前做些什么");
    return response;
  },
  function (error) {
    console.log("对响应错误做点什么");
    return Promise.reject(error);
  }
);

app.config.globalProperties.$axios = axios;

app
  .use(ElementPlus, {
    locale: zhCn,
  })
  .use(router)
  .mount("#app");
