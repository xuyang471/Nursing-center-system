<template>
  <div class="common-layout">
    <el-container class="full-height">
      <el-header style="padding: 0; height: 60px !important;">
        <div class="header">
          <div class="logo">
            <img src="@/assets/logo.png" alt="东软颐养中心" style="height: 60px; width: auto; display: block;" />
          </div>
          <el-menu
            :default-active="activeIndex"
            class="el-menu-demo"
            mode="horizontal"
            background-color="#fff"
            text-color="#222"
            active-text-color="#409EFF"
            style="width: calc(100% - 200px); border-bottom: none; padding: 0 20px;"
          >
            <el-menu-item index="1" @click="toNuringHome">
              <el-icon><HomeFilled /></el-icon>
              首页
            </el-menu-item>
            <el-menu-item index="2" @click="toNuringService">
              <el-icon><Service /></el-icon>
              日常护理
            </el-menu-item>
            <el-menu-item index="3" @click="toRequest">
              <el-icon><Document /></el-icon>
              申请报批
            </el-menu-item>
          </el-menu>
          
          <!-- 消息铃铛区域 -->
          <div class="message-bell">
            <el-dropdown trigger="click" @command="handleMessageCommand">
              <el-badge :value="unreadCount" :max="99" class="item">
                <el-icon :size="24" class="bell-icon">
                  <BellFilled />
                </el-icon>
              </el-badge>
              <template #dropdown>
                <el-dropdown-menu class="message-list">
                  <el-dropdown-item v-for="message in recentMessages" :key="message.id" :class="{'unread-item': message.status === 0}" @click="viewMessage(message)">
                    <div class="message-item">
                      <div class="message-sender">{{ senderNames[message.send] }}</div>
                      <div class="message-content">{{ message.content }}</div>
                      <div class="message-time">{{ formatTimeAgo(message.createTime) }}</div>
                    </div>
                  </el-dropdown-item>
                  <el-dropdown-item v-if="recentMessages.length === 0">
                    <div class="empty-message">暂无新消息</div>
                  </el-dropdown-item>
                  <el-divider v-if="recentMessages.length > 0" />
                  <el-dropdown-item command="markAllRead" :disabled="unreadCount === 0">
                    <el-icon><CircleCheckFilled /></el-icon> 全部标记为已读
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          
          <!-- 用户信息区域 -->
          <div class="user-info">
            <el-dropdown>
              <span class="el-dropdown-link">
                <el-avatar :size="32" :src="userAvatar" />
                <span class="user-name">{{ userName }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="toUserProfile">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <div class="horizontal-line"></div>
      <el-main>
        <el-breadcrumb :separator-icon="ArrowRight">
          <el-breadcrumb-item v-for="(item, index) in breadcrumbItems" :key="index" :to="item.path">
            {{ item.name }}
          </el-breadcrumb-item>
        </el-breadcrumb>
        <router-view></router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ArrowRight } from '@element-plus/icons-vue';
import { BellFilled, CircleCheckFilled, HomeFilled, Service, Document } from '@element-plus/icons-vue';
import axios from 'axios';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';
import { ElMessage } from 'element-plus';
import { useWebSocket } from '@/util/websocket';

// 引入dayjs的相对时间插件
dayjs.extend(relativeTime);

const activeIndex = ref('1');
const router = useRouter();
const route = useRoute();
const breadcrumbItems = ref([]);

// 用户信息
const userAvatar = ref('');
const userName = ref('');
const userId = ref('');

// 消息相关数据
const unreadCount = ref(0);
const totalCount = ref(0);
const recentMessages = ref([]);
const currentUserId = ref(localStorage.getItem('userId'));

// WebSocket相关
const { connect, disconnect, addMessageHandler } = useWebSocket(currentUserId.value);

// 初始化时更新面包屑
onMounted(() => {
  loadUserInfo();
  if (currentUserId.value) {
    connect();
    addMessageHandler(handleIncomingMessage);
  }
});

onBeforeUnmount(() => {
  disconnect();
});

// 加载用户信息
const loadUserInfo = async () => {
  const userData = JSON.parse(localStorage.getItem('userId') || '{}');
  currentUserId.value = localStorage.getItem('userId');
  userName.value = getNuringStaffName();
  userAvatar.value = userData.avatar;

  if (currentUserId.value) {
    loadMessageCount();
    loadRecentMessages();
  }
};
// 缓存发送者姓名
const senderNames = ref({});
// 获取发送者姓名
const getSenderName = async (senderId) => {
  try {
    const response = await axios.get(`/user/admin?userId=${senderId}`);
    if (response.data.states === 200) {
      return response.data.data.name;
    } else {
      return `用户${senderId}`;
    }
  } catch (error) {
    console.error('获取发送者姓名失败:', error);
    return `用户${senderId}`;
  }
};
// 获取护工姓名
const getNuringStaffName = async () => {
  try {
    const userId = localStorage.getItem('userId');
    const response = await axios.get(`/user/careStaff?userId=${userId}`);
    if (response.data.states === 200) {
      userName.value = response.data.data.name;
    }
  } catch (error) {
    console.error('获取护工姓名失败:', error);
  }
};

// 加载消息数量
const loadMessageCount = async () => {
  try {
    const response = await axios.get(`/messages/count?receive=${currentUserId.value}`);
    if (response.data.states === 200) {
      unreadCount.value = response.data.data.unreadCount;
      totalCount.value = response.data.data.totalCount;
    }
  } catch (error) {
    console.error('获取消息数量失败:', error);
  }
};

// 加载最近消息
const loadRecentMessages = async () => {
  try {
    const response = await axios.get(`/messages/recent?receive=${currentUserId.value}&limit=5`);
    if (response.data.states === 200) {
      recentMessages.value = response.data.data;
      // 获取每个消息的发送者姓名并缓存
      for (const message of recentMessages.value) {
        senderNames.value[message.send] = await getSenderName(message.send);
      }
    }
  } catch (error) {
    console.error('获取最近消息失败:', error);
  }
};

// 处理WebSocket传入的消息
const handleIncomingMessage = async (message) => {
  const msg = JSON.parse(message);
  console.log("收到消息:", msg);
  if (msg) {
    // 更新未读消息计数
    unreadCount.value++;
    // 更新最近消息列表
    recentMessages.value.unshift(msg);
    if (recentMessages.value.length > 5) {
      recentMessages.value.pop();
    }
    // 获取发送者姓名并缓存
    senderNames.value[msg.send] = await getSenderName(msg.send);
  }
};

// 格式化时间（显示为"几分钟前"）
const formatTimeAgo = (time) => {
  return dayjs(time).fromNow();
};

// 处理消息操作
const handleMessageCommand = (command) => {
  if (command === 'markAllRead') {
    markAllMessagesRead();
  }
};

// 查看单个消息
const viewMessage = (message) => {
  // 标记为已读
  if (message.status === 0) {
    markMessageRead(message.id);
  }
  
  // 根据消息类型处理跳转
  if (message.content.includes('外出')) {
    router.push('/nursing/request');
  } else if (message.content.includes('退住')) {
    router.push('/nursing/request');
  } 
};

// 标记单条消息为已读
const markMessageRead = async (messageId) => {
  try {
    await axios.put(`/messages/read/${messageId}`);
    // 更新本地状态
    const message = recentMessages.value.find(m => m.id === messageId);
    if (message) {
      message.status = 1;
      unreadCount.value = Math.max(0, unreadCount.value - 1);
    }
  } catch (error) {
    console.error('标记消息已读失败:', error);
  }
};

// 标记所有消息为已读
const markAllMessagesRead = async () => {
  try {
    await axios.put(`/messages/mark-all-read?receive=${currentUserId.value}`);
    unreadCount.value = 0;
    // 更新最近消息的状态
    recentMessages.value.forEach(message => {
      message.status = 1;
    });
    ElMessage.success('所有消息已标记为已读');
  } catch (error) {
    ElMessage.error('标记所有消息已读失败: ' + error.message);
  }
};



// 路由跳转方法
const toNuringHome = () => { router.push("/nursing/"); };
const toNuringService = () => { router.push("/nursing/service"); };
const toRequest = () => { router.push("/nursing/request"); };

// 个人中心和退出登录
const toUserProfile = () => {
  router.push("/nursing/user-profile");
};

const logout = () => {
  localStorage.removeItem('user');
  router.push("/login");
};
</script>

<style scoped>
.common-layout {
  height: 100%;
  background: linear-gradient(135deg, #f0f7ff 0%, #e0ecff 100%);
  overflow: hidden;
}

.full-height {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  align-items: center;
  width: 100%;
  background: linear-gradient(90deg, #eaf4fb 0%, #f5f8fa 100%);
  box-sizing: border-box;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.08);
  border-radius: 0 0 12px 12px;
}

.logo {
  margin-right: 20px;
  margin-top: 6px;
  flex-shrink: 0;
  border-radius: 8px;
  background: transparent;
  padding: 0;
  box-shadow: none;
  display: flex;
  align-items: center;
}

.el-menu-demo {
  flex-grow: 1;
  background: transparent !important;
  border-bottom: none !important;
}

:deep(.el-menu--horizontal > .el-menu-item),
:deep(.el-menu--horizontal > .el-sub-menu .el-sub-menu__title) {
  background: transparent !important;
  transition: background 0.2s, color 0.2s;
}

:deep(.el-menu--horizontal > .el-menu-item:hover),
:deep(.el-menu--horizontal > .el-sub-menu__title:hover) {
  background: linear-gradient(90deg, #409EFF 60%, #66b1ff 100%) !important;
  color: #fff !important;
}

/* 顶部菜单选中美化 */
:deep(.el-menu--horizontal > .el-menu-item.is-active),
:deep(.el-menu--horizontal > .el-sub-menu.is-active .el-sub-menu__title) {
  background: #e6f0fa !important;
  color: #409EFF !important;
  border-radius: 0;
  box-shadow: none;
  font-weight: bold;
  position: relative;
}
:deep(.el-menu--horizontal > .el-menu-item.is-active)::after,
:deep(.el-menu--horizontal > .el-sub-menu.is-active .el-sub-menu__title)::after {
  content: '';
  position: absolute;
  left: 12px;
  right: 12px;
  bottom: 0;
  height: 2.5px;
  background: #409EFF;
  border-radius: 2px;
}

:deep(.el-header) {
  display: flex;
  align-items: center;
  padding: 0;
  box-sizing: border-box;
  height: 60px;
}

.horizontal-line {
  height: 1px;
  background-color: #e8e8e8;
  width: 100%;
}

:deep(.el-main) {
  overflow: hidden;
  height: 100%;
  background: linear-gradient(135deg, #f0f7ff 0%, #e0ecff 100%);
  padding: 20px;
}

.el-breadcrumb {
  margin-bottom: 20px;
}

/* 消息铃铛样式 */
.message-bell, .user-info {
  transition: background 0.2s, box-shadow 0.2s;
  border-radius: 8px;
  padding: 4px 8px;
  background: transparent;
  box-shadow: none;
  margin-right: 20px;
  cursor: pointer;
  position: relative;
}
.message-bell:hover, .user-info:hover {
  background: rgba(64,158,255,0.13);
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
}

.bell-icon {
  color: #2563a6;
  transition: color 0.3s;
}

.bell-icon:hover {
  color: #2563a6;
}

:deep(.el-badge__content) {
  top: 5px;
  right: 5px;
}

/* 用户信息样式 */
.user-info {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.user-name {
  margin-left: 8px;
  margin-right: 4px;
  font-size: 15px;
  width: 150px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #2563a6;
  font-weight: bold;
}

.el-avatar {
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
}

/* 消息下拉菜单样式 */
.message-item {
  min-width: 250px;
  padding: 8px 0;
}

.message-sender {
  font-weight: bold;
  margin-bottom: 4px;
}

.message-content {
  color: #606266;
  font-size: 13px;
  white-space: normal;
  line-height: 1.4;
  margin-bottom: 4px;
}

.message-time {
  color: #909399;
  font-size: 12px;
  text-align: right;
}

.unread-item {
  background-color: #f0f7ff;
}

.unread-item .message-sender {
  color: #1890ff;
}

.empty-message {
  color: #909399;
  text-align: center;
  padding: 10px 0;
}

/* 消息列表样式 */
.message-list {
  max-height: 300px;
  width: 300px;
  overflow-y: auto;
}
</style>