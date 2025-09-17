<template>
  <div class="manager-list-page">
    <div class="search-bar">
      <el-input v-model="searchForm.name" placeholder="请输入健康管家姓名" class="search-input" clearable />
      <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
    </div>
    <div class="manager-card-list">
      <el-row :gutter="24">
        <el-col :span="3.43" v-for="item in tableData" :key="item.userId" class="manager-col">
          <el-card class="manager-card" shadow="hover">
            <div class="avatar-wrapper">
              <el-avatar v-if="item.image" size="large" class="customer-avatar">
                <img class="avatar" :src="item.image ? (item.image.startsWith('http') ? item.image : baseUrl + item.image) : defaultAvatar" alt="头像" />
              </el-avatar>
              <el-avatar v-else size="large" class="avatar-default">{{ item.name ? item.name[0] : '?' }}</el-avatar>
            </div>
            <div class="manager-info">
              <div class="name">{{ item.name }}</div>
              <div class="info-row tel-row">
                <el-icon class="info-icon"><Cellphone /></el-icon>
                <span>{{ item.tel }}</span>
              </div>
              <div class="info-row email-row">
                <el-icon class="info-icon"><Message /></el-icon>
                <span>{{ item.email }}</span>
              </div>
            </div>
            <el-button size="small" type="primary" class="assign-btn" @click="openAssignDrawers(item)">
              <el-icon style="margin-right: 5px"><User /></el-icon>分配客户
            </el-button>
          </el-card>
        </el-col>
      </el-row>
    </div>
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :background="true"
        layout="total, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    <div class="drawer-wrapper" v-if="leftDrawerVisible || rightDrawerVisible">
      <transition name="slide-left">
        <div class="custom-drawer left-drawer" v-if="leftDrawerVisible">
          <div class="drawer-title">待分配客户</div>
          <el-input v-model="leftSearch" placeholder="搜索客户" class="drawer-search narrow" clearable @input="filterLeftCustomers" @keyup.enter.native="filterLeftCustomers" />
          <div
            class="drawer-card-list left-list narrow"
            :class="{dragover: dragOverTarget==='left'}"
            @dragover.prevent="onDragOver('left', $event)"
            @drop="onDropToLeft"
          >
            <div
              v-for="customer in filteredLeftCustomers"
              :key="customer.customerId"
              class="drawer-card left-card"
              :class="{ dragging: isDragging && dragFrom==='left' && dragCustomer && dragCustomer.customerId===customer.customerId }"
              draggable="true"
              @dragstart="onDragStart(customer, 'left', $event)"
              @dragend="onDragEnd"
              :style="{cursor: isDragging && dragFrom==='left' && dragCustomer && dragCustomer.customerId===customer.customerId ? 'grabbing' : 'grab'}"
            >
              <el-avatar v-if="customer.image" size="large" class="customer-avatar">
                <img :src="`http://localhost:9000${customer.image}`" style="object-fit: cover; width: 100%; height: 100%;" />
              </el-avatar>
              <el-avatar v-else size="large" class="avatar-default">{{ customer.name ? customer.name[0] : '?' }}</el-avatar>
              <div class="drawer-card-info">
                <div class="drawer-card-name">{{ customer.name }}</div>
                <div class="drawer-card-tel"><el-icon><Cellphone /></el-icon>{{ customer.tel }}</div>
              </div>
            </div>
          </div>
        </div>
      </transition>
      <transition name="slide-right">
        <div class="custom-drawer right-drawer" v-if="rightDrawerVisible">
          <div class="drawer-title">{{ assignForm.name }} 的服务客户</div>
          <el-input v-model="rightSearch" placeholder="搜索服务客户" class="drawer-search narrow" clearable @input="filterRightCustomers" @keyup.enter.native="filterRightCustomers" />
          <div
            class="drawer-card-list right-list narrow"
            :class="{dragover: dragOverTarget==='right'}"
            @dragover.prevent="onDragOver('right', $event)"
            @drop="onDropToRight"
          >
            <div
              v-for="customer in filteredRightCustomers"
              :key="customer.customerId"
              class="drawer-card right-card"
              :class="{ dragging: isDragging && dragFrom==='right' && dragCustomer && dragCustomer.customerId===customer.customerId }"
              draggable="true"
              @dragstart="onDragStart(customer, 'right', $event)"
              @dragend="onDragEnd"
              :style="{cursor: isDragging && dragFrom==='right' && dragCustomer && dragCustomer.customerId===customer.customerId ? 'grabbing' : 'grab'}"
            >
              <el-avatar v-if="customer.image" size="large" class="customer-avatar">
                <img :src="`http://localhost:9000${customer.image}`" style="object-fit: cover; width: 100%; height: 100%;" />
              </el-avatar>
              <el-avatar v-else size="large" class="avatar-default">{{ customer.name ? customer.name[0] : '?' }}</el-avatar>
              <div class="drawer-card-info">
                <div class="drawer-card-name">{{ customer.name }}</div>
                <div class="drawer-card-tel"><el-icon><Cellphone /></el-icon>{{ customer.tel }}</div>
              </div>
              <el-button type="danger" size="small" class="remove-btn" @click.stop="removeCustomer(customer.customerId)">移除</el-button>
            </div>
          </div>
        </div>
      </transition>
    </div>
  </div>
  <!-- 居中关闭按钮 -->
  <button
    v-if="leftDrawerVisible && rightDrawerVisible"
    class="close-btn spin-btn global-center-close"
    @click="closeBothDrawers"
    :class="{spin: closeBtnSpin}"
  >
    <span class="close-x">×</span>
  </button>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue';
import axios from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, RefreshRight, User, Cellphone, Message, Close } from '@element-plus/icons-vue';
import { ElAvatar } from 'element-plus';
import { sendMessage } from '@/api/message'; // 确保引入 sendMessage 方法
const searchForm = ref({
  name: ''
});
const baseUrl = 'http://localhost:9000';
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const leftDrawerVisible = ref(false);
const rightDrawerVisible = ref(false);
const leftSearch = ref('');
const rightSearch = ref('');
const leftCustomers = ref([]); // 待分配客户
const rightCustomers = ref([]); // 已服务客户
const filteredLeftCustomers = ref([]);
const filteredRightCustomers = ref([]);
let dragCustomer = null;
let dragFrom = '';
const assignForm = ref({ userId: null, name: '' });
const isDragging = ref(false);
const dragOverTarget = ref('');
const closeBtnSpin = ref(false);

// 表格行样式
const tableRowClassName = ({ row }) => {
  return 'caregiver-row';
};

// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCaregiverData();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCaregiverData();
};

// 加载护工数据
const loadCaregiverData = () => {
  tableData.value = [];
  axios.get('/user/caregiver/page', {
    params: {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchForm.value.name
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      const data = response.data.data;
      tableData.value = data;
      total.value = response.data.total;
    } else {
      ElMessage.error('加载护工数据失败: ' + response.data.msg);
    }
  })
  .catch(error => {
    ElMessage.error('加载护工数据失败: ' + error.message);
  });
};

// 搜索框功能
const handleSearch = () => {
  currentPage.value = 1;
  loadCaregiverData();
};

// 重置功能
const handleReset = () => {
  searchForm.value.name = '';
  currentPage.value = 1;
  loadCaregiverData();
};

const filterLeftCustomers = () => {
  const keyword = leftSearch.value.trim().toLowerCase();
  if (!keyword) {
    filteredLeftCustomers.value = leftCustomers.value;
  } else {
    filteredLeftCustomers.value = leftCustomers.value.filter(c =>
      (c.name && c.name.toLowerCase().includes(keyword)) ||
      (c.tel && c.tel.includes(keyword))
    );
  }
};

const filterRightCustomers = () => {
  const keyword = rightSearch.value.trim().toLowerCase();
  if (!keyword) {
    filteredRightCustomers.value = rightCustomers.value;
  } else {
    filteredRightCustomers.value = rightCustomers.value.filter(c =>
      (c.name && c.name.toLowerCase().includes(keyword)) ||
      (c.tel && c.tel.includes(keyword))
    );
  }
};

const loadLeftCustomers = () => {
  axios.get('/customer/available').then(res => {
    if (res.data.states === 200) {
      leftCustomers.value = res.data.data;
      filterLeftCustomers(); // 加载后自动过滤
    }
  });
};

const loadRightCustomers = () => {
  axios.get('/customer/userId', { params: { userId: assignForm.value.userId } }).then(res => {
    if (res.data.states === 200) {
      rightCustomers.value = res.data.data;
      filterRightCustomers(); // 加载后自动过滤
    }
  });
};

const onDragStart = (customer, from, e) => {
  dragCustomer = customer;
  dragFrom = from;
  isDragging.value = true;
  e.dataTransfer.effectAllowed = 'move';
  e.dataTransfer.dropEffect = 'move';
};

const onDragEnd = () => {
  isDragging.value = false;
  dragOverTarget.value = '';
};

const onDragOver = (target, e) => {
  e.preventDefault();
  dragOverTarget.value = target;
};

const onDropToRight = (e) => {
  e.preventDefault();
  if (dragFrom === 'left') {
    axios.post('/customer/assignManager', null, { params: { userId: assignForm.value.userId, customerId: dragCustomer.customerId } })
      .then(res => {
        if (res.data.states === 200) {
          ElMessage.success('分配成功');
          // 发送管理员userId=1消息
          const message = { send: 1, receive: assignForm.value.userId, content: '已新增分配客户,请及时查看' };
          sendMessage(message);
          loadLeftCustomers();
          loadRightCustomers();
        } else {
          ElMessage.error(res.data.msg);
        }
      });
  }
  dragCustomer = null;
  dragFrom = '';
  isDragging.value = false;
  dragOverTarget.value = '';
};

const onDropToLeft = (e) => {
  e.preventDefault();
  if (dragFrom === 'right') {
    axios.post('/customer/removeManager', null, { params: { customerId: dragCustomer.customerId } })
      .then(res => {
        if (res.data.states === 200) {
          ElMessage.success('移除成功');
          loadLeftCustomers();
          loadRightCustomers();
        } else {
          ElMessage.error(res.data.msg);
        }
      });
  }
  dragCustomer = null;
  dragFrom = '';
  isDragging.value = false;
  dragOverTarget.value = '';
};

const openAssignDrawers = (row) => {
  assignForm.value = { userId: row.userId, name: row.name };
  leftDrawerVisible.value = true;
  rightDrawerVisible.value = true;
  nextTick(() => {
    loadLeftCustomers();
    loadRightCustomers();
  });
};

const removeCustomer = (customerId) => {
  axios.post(`/customer/removeManager?customerId=${customerId}`)
    .then(response => {
      if (response.data.states === 200) {
        ElMessage.success('移除客户成功');
        loadRightCustomers();
      } else {
        ElMessage.error('移除客户失败: ' + response.data.msg);
      }
    })
    .catch(error => {
      ElMessage.error('移除客户失败: ' + error.message);
    });
};

const closeBothDrawers = () => {
  closeBtnSpin.value = true;
  setTimeout(() => {
    leftDrawerVisible.value = false;
    rightDrawerVisible.value = false;
    closeBtnSpin.value = false;
  }, 500);
};

// 页面加载时初始化数据
onMounted(() => {
  loadCaregiverData();
});
</script>

<style scoped>
.manager-list-page {
  padding: 4px 24px;
}
.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}
.search-input {
  width: 260px;
  border-radius: 18px;
  margin-right: 16px;
}
.search-btn {
  border-radius: 18px;
  background: linear-gradient(90deg, #4a90e2 0%, #6bb6ff 100%);
  color: #fff;
  font-weight: bold;
  border: none;
}
.manager-card-list {
  height: 65vh;
}
.manager-col {
  margin-bottom: 24px;
  display: flex;
  justify-content: center;
}
.manager-card {
  width: 200px;
  height: 220px;
  background: linear-gradient(135deg, #f3f0fa 0%, #f7f5fb 100%);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(142,124,195,0.08);
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 40px;
  padding: 0px 0px 0px 0px;
  transition: box-shadow 0.2s, background 0.2s;
  position: relative;
}
.manager-card:hover {
  box-shadow: 0 4px 18px rgba(142,124,195,0.16);
  background: linear-gradient(135deg, #ede7f6 0%, #f3f0fa 100%);
}
.avatar-wrapper {
  margin-bottom: 12px;
}
.avatar-default {
  background: #8e7cc3;
  color: #fff;
  font-size: 22px;
}
.manager-info {
  text-align: center;
  margin-bottom: 12px;
}
.manager-info .name {
  font-size: 18px;
  font-weight: bold;
  color: #8e7cc3;
  margin-bottom: 12px;
}
.info-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 4px;
  gap: 6px;
}
.tel-row {
  margin-bottom: 4px;
}
.email-row {
  margin-bottom: 0;
}
.info-icon {
  color: #8e7cc3;
  font-size: 18px;
  margin-right: 4px;
}
.assign-btn {
  border-radius: 16px;
  background: #ffb347;
  color: #fff;
  font-weight: bold;
  border: none;
  margin-top: 8px;
}
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
:deep(.el-card__body) {
  padding-bottom: 0px !important;
}
.drawer-wrapper {
  position: fixed;
  left: 0;
  top: 0;
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: row;
  z-index: 2010;
}
.custom-drawer {
  flex: 1 1 50%;
  top: 64px;
  position: relative;
  height: 100vh;
  background: #fafdff;
  box-shadow: 0 2px 24px rgba(74,144,226,0.12);
  display: flex;
  flex-direction: column;
  border-radius: 0 18px 18px 0;
  padding: 0;
  overflow: visible;
  transition: all 0.4s cubic-bezier(.4,0,.2,1);
}
.left-drawer { border-radius: 0 18px 18px 0; }
.right-drawer { border-radius: 18px 0 0 18px; }
.drawer-title {
  font-size: 20px;
  font-weight: bold;
  color: #1976d2;
  margin: 24px 0 12px 24px;
}
.drawer-search {
  margin: 0 24px 18px 24px;
  border-radius: 12px;
}
.drawer-search.narrow {
  max-width: 420px;
  margin: 0 auto 18px auto;
}
.drawer-card-list {
  height: 70vh;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 0 24px 24px 24px;
  border-radius: 12px;
  border: 1.5px solid #e0d7f6;
  background: #f7f5fb;
  transition: box-shadow 0.2s, border 0.2s;
}
.drawer-card-list.narrow {
  max-width: 420px;
  margin: 0 auto;
}
.left-list {
  background: #f7f5fb;
  border: 2px solid transparent;
}
.right-list {
  background: #f7f5fb;
  border: 2px solid transparent;
}
.left-list.dragover, .right-list.dragover {
  border: 2px solid #4a90e2;
  box-shadow: 0 0 12px #4a90e2aa;
}
.drawer-card {
  display: flex;
  align-items: center;
  border-radius: 14px;
  box-shadow: 0 1px 8px rgba(74,144,226,0.10);
  padding: 12px 18px;
  transition: box-shadow 0.2s, background 0.2s, transform 0.2s;
  cursor: grab;
  position: relative;
  user-select: none;
  width:300px;
  background: #f3f0fa;
}
.left-card {
  background: #f3f0fa;
}
.right-card {
  background: #f3f0fa;
}
.drawer-card:active, .drawer-card.dragging {
  transform: scale(1.06);
  box-shadow: 0 4px 18px rgba(74,144,226,0.18);
  z-index: 10;
  cursor: grabbing;
}
.drawer-card:hover {
  box-shadow: 0 4px 18px rgba(74,144,226,0.16);
  background: #f5faff;
}
.drawer-card-info {
  margin-left: 12px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.drawer-card-name {
  font-size: 16px;
  font-weight: bold;
  color: #8e7cc3;
  text-align: left;
}
.drawer-card-tel {
  font-size: 14px;
  color: #666;
  margin-top: 2px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.remove-btn {
  position: absolute;
  right: 18px;
  top: 50%;
  transform: translateY(-50%);
  border-radius: 10px;
  background: #fff0f0;
  color: #e53935;
  border: none;
  font-size: 13px;
  padding: 2px 10px;
  transition: background 0.2s;
}
.remove-btn:hover {
  background: #ffd6d6;
}
.global-center-close {
  position: fixed;
  left: 50vw;
  top: 50vh;
  transform: translate(-50%, -50%) rotate(0deg);
  z-index: 3000;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #fff;
  border: 4px solid #4a90e2;
  box-shadow: 0 2px 16px #4a90e244;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: #4a90e2;
  cursor: pointer;
  transition: transform 0.5s cubic-bezier(.4,0,.2,1);
  outline: none;
}
.global-center-close:active {
  background: #f0f6ff;
}
.spin-btn.spin {
  transform: translate(-50%, -50%) rotate(360deg);
}
.close-x {
  font-weight: bold;
  font-size: 40px;
  line-height: 1;
  display: block;
  margin-top: -2px;
}
/* 新增弹窗动画 */
.slide-left-enter-active, .slide-left-leave-active,
.slide-right-enter-active, .slide-right-leave-active {
  transition: transform 0.8s cubic-bezier(.4,0,.2,1), opacity 0.8s;
}
.slide-left-enter-from, .slide-left-leave-to {
  transform: translateX(-100%);
  opacity: 0;
}
.slide-left-enter-to, .slide-left-leave-from {
  transform: translateX(0);
  opacity: 1;
}
.slide-right-enter-from, .slide-right-leave-to {
  transform: translateX(100%);
  opacity: 0;
}
.slide-right-enter-to, .slide-right-leave-from {
  transform: translateX(0);
  opacity: 1;
}
</style>