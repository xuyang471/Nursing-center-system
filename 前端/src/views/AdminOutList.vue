<template>
  <div>
    <div class="out-approval-flex">
      <div class="out-approval-list-bg">
        <!-- 顶部搜索栏 -->
        <div class="out-approval-search-row">
          <el-input v-model="searchName" placeholder="请输入姓名" clearable class="search-input" />
          <el-button type="primary" @click="handleSearch" class="search-btn"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="handleReset" class="reset-btn"><el-icon><RefreshRight /></el-icon>重置</el-button>
        </div>
        <!-- 顶部筛选按钮组 -->
        <div class="out-approval-filter-row">
          <el-button-group>
            <el-button :class="['status-btn', status===0 && 'active']" round @click="changeStatus(0)">
              <el-icon><Clock /></el-icon> 未审核
            </el-button>
            <el-button :class="['status-btn', status===1 && 'active']" round @click="changeStatus(1)">
              <el-icon><Check /></el-icon> 已审核
            </el-button>
          </el-button-group>
          <el-button type="warning" style="margin-left:18px;background:linear-gradient(90deg, #43e97b 0%, #38f9d7 100%);border:none;color: #000;;" @click="eventBus.emit('open-ai-assistant', { type: 'auto_waichu_approve' })">
            <el-icon><Checked /></el-icon>自动审批
          </el-button>
        </div>
        <!-- 卡片列表 -->
        <div class="out-approval-list">
          <div v-for="(item, idx) in tableData" :key="item.id" :class="['out-approval-card', selectedIdx === idx ? 'active' : '']" @click="selectCard(idx)">
            <div class="card-title">
              <el-icon style="margin-right:4px;"><User /></el-icon>{{ item.name }}
            </div>
            <div class="card-row"><el-icon style="margin-right:2px;"><Document /></el-icon>外出事由：{{ item.outReason }}</div>
            <div class="card-row"><el-icon style="margin-right:2px;"><Timer /></el-icon>外出时间：{{ formatDateWithTime(new Date(item.outTime)) }}</div>
          </div>
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          layout="total, prev, pager, next"
          :total="total"
          class="card-pagination"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
        />
      </div>
      <!-- 右侧详情区 -->
      <div class="out-approval-detail">
        <div v-if="selectedCard">
          <h3 class="detail-title"><el-icon style="margin-right:6px;"><Document /></el-icon>外出申请详情</h3>
          <el-descriptions :column="1" border class="detail-desc">
            <el-descriptions-item label="客户姓名">{{ selectedCard.name }}</el-descriptions-item>
            <el-descriptions-item label="外出事由">{{ selectedCard.outReason }}</el-descriptions-item>
            <el-descriptions-item label="外出时间">{{ selectedCard.outTime }}</el-descriptions-item>
            <el-descriptions-item label="预计回院时间">{{ formatDateWithTime(new Date(selectedCard.planTime)) }}</el-descriptions-item>
            <el-descriptions-item label="陪同人">{{ selectedCard.people }}</el-descriptions-item>
            <el-descriptions-item label="与老人关系">{{ selectedCard.relationship }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ selectedCard.tel }}</el-descriptions-item>
            <el-descriptions-item label="护工">{{ selectedCard.userName }}</el-descriptions-item>
            <el-descriptions-item v-if="status===1" label="审核结果">
              <span v-if="selectedCard.status===1" style="color:#67C23A;">通过</span>
              <span v-else-if="selectedCard.status===2" style="color:#F56C6C;">拒绝</span>
              <span v-else>未知</span>
            </el-descriptions-item>
            <el-descriptions-item v-if="status===1" label="审核理由">{{ selectedCard.checkReason || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-else class="empty-detail">请选择左侧申请查看详情</div>
        <!-- 审核区：仅未审核可见 -->
        <div class="out-approval-action" v-if="selectedCard && status === 0">
          <el-radio-group v-model="approveResult">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
          <el-input v-model="approveReason" :placeholder="approveResult===2?'请输入拒绝理由':'请输入通过理由（可选）'" class="approve-input" />
          <el-button type="primary" :disabled="approveResult===2 && !approveReason" @click="submitApprove(selectedCard, approveResult)">提交审核</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import eventBus from '@/util/eventBus'
import axios from 'axios';
import { sendMessage } from '@/api/message';
import { ElMessage } from 'element-plus';
import { Search, RefreshRight, Check, Clock, Close, User, Document, Timer, Robot } from '@element-plus/icons-vue';

const searchName = ref('');
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(4);
const total = ref(0);
const dialogVisible = ref(false);
const reviewForm = ref({
status: null,
checkReason: '',
outId: null,
customerId: '',
name: '', // 客户姓名
userId: '', // 护工ID
});
const reviewFormRef = ref(null);
const status = ref(0); // 0:未审核 1:已审核
const selectedIdx = ref(0);
const approveResult = ref(1);
const approveReason = ref('');

const selectedCard = computed(() => tableData.value[selectedIdx.value] || null);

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

const handleSizeChange = (size) => {
pageSize.value = size;
currentPage.value = 1;
selectedIdx.value = 0;
loadOutingData();
};

const handleCurrentChange = (page) => {
currentPage.value = page;
selectedIdx.value = 0;
loadOutingData();
};

const updateStatus = (newStatus) => {
status.value = newStatus;
loadOutingData();
};

const loadOutingData = async () => {
tableData.value=''
try {
  let params = {};
  if (searchName.value) {
    params = {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchName.value,
      status: status.value
    };
  } else {
    params = {
      current: currentPage.value,
      pageSize: pageSize.value,
      status: status.value
    };
  }

  let response;
  if (status.value === 1) {
    response = await axios.get('/outrecord/okpage', { params });
  } else {
    response = await axios.get('/outrecord/page', { params });
  }

  const rb = response.data;
  if (rb.states === 200) {
    // 并行获取所有护工姓名
    const transformData = async (data) => {
      const userIds = data.map(item => item.userId).filter(userId => userId); // 提取所有 userId，并过滤掉可能的 null 或 undefined 值
      const careStaffPromises = userIds.map(userId => getCareStaffNameById(userId));
      const careStaffNames = await Promise.all(careStaffPromises); // 并行获取所有护工姓名

      return data.map((item, index) => {
        const careStaffName = careStaffNames[index] || '未知护工'; // 如果没有对应的 userId，设为 '未知护工'
        return {
          ...item,
          outTime: formatDateWithTime(new Date(item.outTime)),
          userName: careStaffName // 添加护工姓名
        };
      });
    };

    tableData.value = await transformData(rb.data);
    total.value = rb.total
  }
} catch (error) {
  ElMessage.error('加载数据失败: ' + error.message);
}
};

onMounted(loadOutingData);

const handleSearch = () => {
loadOutingData();
};

const handleReset = () => {
searchName.value = '';
loadOutingData();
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

// 行内审批逻辑
function startApprove(row, type) {
row._editing = type;
row._reason = '';
}
async function submitApprove(row, status) {
  // status: 1=通过, 2=拒绝
  if (status === 2 && !approveReason.value) {
    ElMessage.warning('请填写拒绝理由');
    return;
  }
  try {
    await axios.post('/outrecord/update', {
      outId: row.outId,
      status,
      checkReason: approveReason.value,
      checkTime: Date.now()
    });
    if (status === 1) {
      // 更新客户状态为2（外出）
      await axios.put(`/customer/updatestatus?customerId=${row.customerId}&status=2`);
      // 发送消息通知
      const message = {
        send: localStorage.getItem('userId'),
        receive: row.userId, // 发送给护工
        content: `${row.name}的外出申请已通过审批`
      };
      await sendMessage(message);
    } else {
      // 拒绝时也发消息
      const message = {
        send: localStorage.getItem('userId'),
        receive: row.userId,
        content: `${row.name}的外出申请未通过审批，请查看具体原因`
      };
      await sendMessage(message);
    }
    row.status = status;
    row.checkReason = approveReason.value;
    row._editing = null;
    approveReason.value = '';
    ElMessage.success('审批成功');
    // 刷新数据
    loadOutingData();
  } catch (e) {
    ElMessage.error('审批失败');
  }
}

function selectCard(idx) {
  selectedIdx.value = idx;
  approveResult.value = 1;
  approveReason.value = '';
}

function changeStatus(s) {
  status.value = s;
  currentPage.value = 1;
  selectedIdx.value = 0;
  loadOutingData()
}

const headerCellStyle = () => ({
background: '#f8f8f8',
color: '#666',
fontWeight: 'bold',
fontSize: '14px',
borderBottom: '1.5px solid #e5e5e5'
});
const cellStyle = () => ({
color: '#333',
fontSize: '13px',
background: '#fff'
});
</script>

<style scoped>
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
.approve-input {
  width: 220px;
}
:deep(.el-descriptions__body) tr {
  min-height: 48px;
  height: 48px;
}
</style>