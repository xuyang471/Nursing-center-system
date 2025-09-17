<template>
  <div>
    <div class="out-approval-flex">
      <div class="out-approval-list-bg">
        <!-- 顶部搜索栏 -->
        <div class="out-approval-search-row">
          <el-input v-model="searchName" placeholder="请输入客户姓名" clearable class="search-input" />
          <el-button type="primary" @click="updateStatus(status)" class="search-btn"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="handleReset" class="reset-btn"><el-icon><RefreshRight /></el-icon>重置</el-button>
        </div>
        <!-- 顶部筛选按钮组 -->
        <div class="out-approval-filter-row">
          <el-button-group>
            <el-button :class="['status-btn', status===0 && 'active']" round @click="updateStatus(0)">
              <el-icon><Clock /></el-icon> 未审核
            </el-button>
            <el-button :class="['status-btn', status===1 && 'active']" round @click="updateStatus(1)">
              <el-icon><Check /></el-icon> 已审核
            </el-button>
          </el-button-group>
          <el-button
    type="primary"
    style="margin-left:18px;background:linear-gradient(90deg, #43e97b 0%, #38f9d7 100%);border:none;color: #000;;"
    @click="eventBus.emit('open-ai-assistant', { type: 'auto_tuizhu_approve' })"
  >
    <el-icon><Checked /></el-icon>自动审批
  </el-button>
        </div>
        <!-- 卡片列表 -->
        <div class="out-approval-list">
          <div v-for="(item, idx) in tableData" :key="item.checkoutId" :class="['out-approval-card', selectedIdx === idx ? 'active' : '']" @click="selectCard(idx)">
            <div class="card-title">
              <el-icon style="margin-right:4px;"><User /></el-icon>{{ item.name }}
            </div>
            <div class="card-row"><el-icon style="margin-right:2px;"><Document /></el-icon>退住类型：{{ item.checkoutType === 0 ? '正常退住' : '死亡退住' }}</div>
            <div class="card-row"><el-icon style="margin-right:2px;"><Timer /></el-icon>退住时间：{{ item.checkoutTime }}</div>
          </div>
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          layout="total, prev, pager, next"
          :total="total"
          class="card-pagination"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
      <!-- 右侧详情区 -->
      <div class="out-approval-detail">
        <div v-if="tableData[selectedIdx]">
          <h3 class="detail-title"><el-icon style="margin-right:6px;"><Document /></el-icon>退住申请详情</h3>
          <el-descriptions :column="1" border class="detail-desc">
            <el-descriptions-item label="客户姓名">{{ tableData[selectedIdx].name }}</el-descriptions-item>
            <el-descriptions-item label="退住类型">{{ tableData[selectedIdx].checkoutType === 0 ? '正常退住' : '死亡退住' }}</el-descriptions-item>
            <el-descriptions-item label="退住原因">{{ tableData[selectedIdx].checkoutReason }}</el-descriptions-item>
            <el-descriptions-item label="退住时间">{{ tableData[selectedIdx].checkoutTime }}</el-descriptions-item>
            <el-descriptions-item label="审核时间">{{ tableData[selectedIdx].checkTime ? formatDateWithTime(new Date(tableData[selectedIdx].checkTime)) : '-' }}</el-descriptions-item>
            <el-descriptions-item v-if="status===1" label="审核结果">
              <span v-if="tableData[selectedIdx].status===1" style="color:#67C23A;">审核通过</span>
              <span v-else-if="tableData[selectedIdx].status===2" style="color:#F56C6C;">审核不通过</span>
              <span v-else>未知</span>
            </el-descriptions-item>
            <el-descriptions-item v-if="status===1" label="审核理由">{{ tableData[selectedIdx].checkReason || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-else class="empty-detail">请选择左侧申请查看详情</div>
        <!-- 审核区：仅未审核可见 -->
        <div class="out-approval-action" v-if="tableData[selectedIdx] && status === 0">
          <el-radio-group v-model="approveResult">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
          <el-input v-model="approveReason" :placeholder="approveResult===2?'请输入拒绝理由':'请输入通过理由（可选）'" class="approve-input" />
          <el-button type="primary" :disabled="approveResult===2 && !approveReason" @click="submitApprove(tableData[selectedIdx], approveResult)">提交审核</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import eventBus from '@/util/eventBus'
import axios from 'axios';
import { sendMessage } from '@/api/message';
import { ElMessage } from 'element-plus';
import { Search, RefreshRight, Check, Clock, User, Document, Timer, Robot } from '@element-plus/icons-vue';

const searchName = ref('');
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);
const dialogVisible = ref(false);
const reviewForm = ref({
  status: null,
  checkReason: '',
  checkoutId: null,
  customerId: '',
  name: '', // 客户姓名
  userId: '', // 护工ID
});
const reviewFormRef = ref(null);
const status = ref(0); // 默认状态为 0: 已提交
const selectedIdx = ref(null);
const approveResult = ref(1);
const approveReason = ref('');

// 获取护工姓名
const getCareStaffNameById = async (userId) => {
  try {
    const response = await axios.get(`/user/careStaff?userId=${userId}`);
    if (response.data.states === 200) {
      return response.data.data.name || '未知护工';
    } else {
      ElMessage.error('获取护工姓名失败: ' + response.data.msg);
      return '未知护工';
    }
  } catch (error) {
    ElMessage.error('获取护工姓名失败: ' + error.message);
    return '未知护工';
  }
};

// 表格行样式
const tableRowClassName = ({ row }) => {
  if (row.status === 1) {
    return 'success-row';
  } else if (row.status === 2) {
    return 'error-row';
  } else {
    return 'default-row';
  }
};

// 审核状态样式
const getStatusClass = (status) => {
  if (status === 1) {
    return 'status-approved';
  } else if (status === 2) {
    return 'status-rejected';
  } else {
    return 'status-pending';
  }
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  updateStatus(status.value);
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  updateStatus(status.value);
};

const updateStatus = (newStatus) => {
  status.value = newStatus;
  loadCheckoutData();
};

const loadCheckoutData = () => {
  const params = {
    current: currentPage.value,
    pageSize: pageSize.value,
    name: searchName.value || null,
    status: status.value === 1 ? null : status.value,
  };

  let axiosConfig = {
    params: params
  };

  if (status.value === 1) {
    if (searchName.value) {
      axiosConfig.params = {
        ...axiosConfig.params,
        name: searchName.value
      };
    }
    axios.get('/checkout/okpage', axiosConfig)
      .then(response => {
        tableData.value = '';
        const rb = response.data;
        if (rb.states === 200) {
          tableData.value = rb.data.map(item => ({
            ...item,
            checkoutTime: formatDateWithTime(new Date(item.checkoutTime)),
          }));
          total.value = rb.total;
        }
      })
      .catch(error => {
        ElMessage.error('加载数据失败: ' + error.message);
      });
  } else {
    axios.get('/checkout/page', axiosConfig)
      .then(response => {
        tableData.value = '';
        const rb = response.data;
        if (rb.states === 200) {
          tableData.value = rb.data.map(item => ({
            ...item,
            checkoutTime: formatDateWithTime(new Date(item.checkoutTime)),
          }));
          total.value = rb.total;
        }
      })
      .catch(error => {
        ElMessage.error('加载数据失败: ' + error.message);
      });
  }
};

onMounted(loadCheckoutData);

const handleSearch = () => {
  loadCheckoutData();
};

const handleReset = () => {
  searchName.value = '';
  loadCheckoutData();
};

// 日期时间格式化函数，包含时分秒
const formatDateWithTime = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

async function submitApprove(row, status) {
  // status: 1=通过, 2=拒绝
  if (status === 2 && !approveReason.value) {
    ElMessage.warning('请填写拒绝理由');
    return;
  }
  try {
    await axios.post('/checkout/update', {
      checkoutId: row.checkoutId,
      status,
      checkReason: approveReason.value,
      checkTime: new Date()
    });
    if (status === 1) {
      // 更新客户状态为3（退住）
      await axios.put(`/customer/updatestatus?customerId=${row.customerId}&status=3`);
      // 退住后解绑健康管家
      await axios.post('/customer/assignManager', null, {
        params: { customerId: row.customerId, userId: '' }
      });
      // 发送消息通知
      const message = {
        send: localStorage.getItem('userId'),
        receive: row.userId, // 发送给护工
        content: `${row.name}的退住审核已通过`
      };
      await sendMessage(message);
    } else {
      // 拒绝时也发消息
      const message = {
        send: localStorage.getItem('userId'),
        receive: row.userId,
        content: `${row.name}的退住审核未通过，请查看详细审核原因`
      };
      await sendMessage(message);
    }
    row.status = status;
    row.checkReason = approveReason.value;
    approveReason.value = '';
    ElMessage.success('审批成功');
    // 刷新数据
    loadCheckoutData();
  } catch (e) {
    ElMessage.error('审批失败');
  }
}

function selectCard(idx) {
  selectedIdx.value = idx;
  approveResult.value = 1;
  approveReason.value = '';
}
</script>

<style scoped>
/* 复用外出申请的样式 */
.out-approval-flex {
  display: flex;
  height: 650px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 16px rgba(64,158,255,0.06);
  padding: 10px 0 0 0;
  gap: 32px;
}
.out-approval-list-bg {
  width: 340px;
  background: #f7f7f9;
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  padding: 0 0 0 0;
}
.out-approval-search-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 18px 0 18px;
  background: transparent;
}
.search-input {
  width: 180px;
}
.search-btn, .reset-btn {
  border-radius: 20px;
  font-size: 14px;
  height: 26px;
  padding: 0 10px;
  margin-left:5px ;
}
.out-approval-filter-row {
  padding: 18px 18px 8px 18px;
  background: transparent;
  display: flex;
  justify-content: flex-start;
}
.status-btn {
  border-radius: 20px;
  font-weight: bold;
  height: 36px;
  font-size: 14px;
  padding: 0 18px;
  background: #f5f5f5;
  color: #888;
  border: none;
  margin-right: 8px;
}
.status-btn.active {
  background: #67C23A;
  color: #fff;
}
.status-btn:last-child.active {
  background: #409EFF;
  color: #fff;
}
.out-approval-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 18px 0 18px;
}
.out-approval-card {
  background: #fff;
  border-radius: 10px;
  margin-bottom: 16px;
  padding: 16px 18px;
  cursor: pointer;
  transition: box-shadow 0.2s;
  border: 2px solid transparent;
  box-shadow: 0 2px 8px rgba(64,158,255,0.04);
}
.out-approval-card.active {
  border: 2px solid #409EFF;
  box-shadow: 0 2px 8px rgba(64,158,255,0.12);
}
.card-title {
  font-weight: bold;
  font-size: 16px;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}
.card-row {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
}
.card-pagination {
  margin-top: auto;
  margin-bottom: 18px;
  align-self: center;
}
.out-approval-detail {
  flex: 1;
  padding: 0 32px;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
}
.detail-title {
  text-align: center;
  width: 100%;
}
.detail-desc {
  max-width: 800px;
  min-width: 340px;
  margin-bottom: 18px;
  font-size: 16px;
}
.empty-detail {
  color: #bbb;
  text-align: center;
  margin-top: 120px;
}
.out-approval-action {
  margin-top: 32px;
  display: flex;
  align-items: center;
  gap: 16px;
  justify-content: center;
}
:deep(.el-descriptions__body) tr {
  min-height: 48px;
  height: 48px;
}
.approve-input {
  width: 220px;
}
</style>