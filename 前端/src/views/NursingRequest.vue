<template>
  <div class="request-flex">
    <!-- 左侧客户卡片列表 -->
    <div class="customer-list-bg">
      <div class="customer-search-bar">
        <el-input
          v-model="searchForm.name"
          placeholder="请输入客户姓名"
          clearable
          @keyup.enter="handleSearch"
          style="width: 220px; margin-bottom: 18px;"
        >
          <template #append>
            <el-button @click="handleSearch" type="primary" style="border-radius:0 20px 20px 0; padding:0 16px;">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
      <div class="customer-card"
           v-for="(item, idx) in tableData"
           :key="item.customerId"
           :class="{active: idx === selectedIdx}"
           @click="selectCustomer(idx)">
        <img class="avatar" :src="item.image ? (item.image.startsWith('http') ? item.image : baseUrl + item.image) : defaultAvatar" alt="头像" />
        <div class="info">
          <div class="name-row">
            <span class="name">{{ item.name }}</span>
            <span class="tel"><el-icon style="color:#409EFF;margin-right:2px;"><Phone /></el-icon>{{ item.tel }}</span>
          </div>
          <div class="level"> <el-icon style="color:#4a90e2;margin-right:4px"><Medal /></el-icon>{{ getLevelName(item.levelId) }} </div>
        </div>
        <!-- 客户状态徽章 -->
        <div class="customer-status-badge"
             :class="{
               'status-normal': item.status === 1,
               'status-out': item.status === 2,
               'status-other': item.status !== 1 && item.status !== 2
             }">
          <template v-if="item.status === 1">正常</template>
          <template v-else-if="item.status === 2">外出</template>
          <template v-else>未知</template>
        </div>
      </div>
    </div>
    <!-- 右侧详情区 -->
    <div class="request-detail">
      <div class="switch-row">
        <el-button-group>
          <el-button :class="['tab-btn', activeTab==='checkout' ? 'tab-btn-active' : 'tab-btn-inactive']" @click="switchTab('checkout')" style="margin-right: 20px;">
            <el-icon style="margin-right:6px"><Document /></el-icon>退住记录
          </el-button>
          <el-button :class="['tab-btn', activeTab==='out' ? 'tab-btn-active' : 'tab-btn-inactive']" @click="switchTab('out')">
            <el-icon style="margin-right:6px"><Collection /></el-icon>外出记录
          </el-button>
        </el-button-group>
      </div>
      <div class="divider"></div>
      <div class="table-container">
        <div class="table-action-row action-row-flex">
          <el-button class="back-btn left-btn" v-if="showApplyForm || showDetail" @click="handleBack">
            <el-icon style="margin-right:6px"><Back /></el-icon>返回
          </el-button>
          <div class="center-btn-wrap" v-if="!showApplyForm && !showDetail">
            <el-button class="apply-btn blue-btn" @click="showApplyForm = true">
              <el-icon style="margin-right:6px"><Plus /></el-icon>申请{{ activeTab==='checkout' ? '退住' : '外出' }}
            </el-button>
          </div>
        </div>
        <div v-if="showApplyForm">
          <div class="form-panel">
            <h3 class="form-title">{{ activeTab==='checkout' ? '退住申请' : '外出申请' }}</h3>
            <el-form :model="applyForm" :rules="applyRules" ref="applyFormRef" label-width="110px" label-position="left" class="apply-form">
              <template v-if="activeTab==='checkout'">
                <el-form-item label="客户姓名">
                  <el-input v-model="applyForm.name" disabled />
                </el-form-item>
                <el-form-item label="护工姓名">
                  <el-input v-model="applyForm.caregiverName" disabled />
                </el-form-item>
                <el-form-item label="退住类型" prop="checkoutType">
                  <el-select v-model="applyForm.checkoutType" placeholder="请选择退住类型">
                    <el-option label="正常退住" :value="0" />
                    <el-option label="死亡退住" :value="1" />
                    <el-option label="保留床位退住" :value="2" />
                  </el-select>
                </el-form-item>
                <el-form-item label="退住原因" prop="checkoutReason">
                  <el-input v-model="applyForm.checkoutReason" type="textarea" maxlength="100" show-word-limit />
                </el-form-item>
                <el-form-item label="退住时间" prop="checkoutTime">
                  <el-date-picker v-model="applyForm.checkoutTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择退住时间" />
                </el-form-item>
              </template>
              <template v-else>
                <el-form-item label="客户姓名">
                  <el-input v-model="applyForm.name" disabled />
                </el-form-item>
                <el-form-item label="护工姓名">
                  <el-input v-model="applyForm.caregiverName" disabled />
                </el-form-item>
                <el-form-item label="外出事由" prop="outReason">
                  <el-input v-model="applyForm.outReason" type="textarea" maxlength="100" show-word-limit />
                </el-form-item>
                <el-form-item label="外出时间" prop="outTime">
                  <el-date-picker v-model="applyForm.outTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择外出时间" />
                </el-form-item>
                <el-form-item label="预计回院时间" prop="planTime">
                  <el-date-picker v-model="applyForm.planTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择预计回院时间" />
                </el-form-item>
                <el-form-item label="陪同人" prop="people">
                  <el-input v-model="applyForm.people" />
                </el-form-item>
                <el-form-item label="与老人关系" prop="relationship">
                  <el-select v-model="applyForm.relationship" placeholder="请选择与老人关系">
                    <el-option label="儿子" :value="0" />
                    <el-option label="女儿" :value="1" />
                    <el-option label="其他" :value="2" />
                  </el-select>
                </el-form-item>
                <el-form-item label="联系电话" prop="tel">
                  <el-input v-model="applyForm.tel" />
                </el-form-item>
              </template>
              <div class="form-btn-row">
                <el-button type="primary" @click="submitApplyForm">提交</el-button>
                <el-button @click="resetApplyForm">重置</el-button>
              </div>
            </el-form>
          </div>
        </div>
        <template v-else-if="showDetail && detailType==='checkout'">
          <div class="detail-panel">
            <h3 class="detail-title"><el-icon style="margin-right:6px;"><Document /></el-icon>退住申请详情</h3>
            <el-descriptions :column="1" border class="detail-desc">
              <el-descriptions-item label="客户姓名">{{ detailRow.name }}</el-descriptions-item>
              <el-descriptions-item label="退住类型">{{ formatCheckoutType(detailRow.checkoutType) }}</el-descriptions-item>
              <el-descriptions-item label="退住原因">{{ detailRow.checkoutReason }}</el-descriptions-item>
              <el-descriptions-item label="退住时间">{{ formatDateWithTime(detailRow.checkoutTime) }}</el-descriptions-item>
              <el-descriptions-item label="审核时间">{{ detailRow.checkTime ? formatDateWithTime(detailRow.checkTime) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="审核结果">
                <span v-if="detailRow.status===1" style="color:#67C23A;">审核通过</span>
                <span v-else-if="detailRow.status===2" style="color:#F56C6C;">审核不通过</span>
                <span v-else>已提交</span>
              </el-descriptions-item>
              <el-descriptions-item label="审核理由">{{ detailRow.checkReason || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </template>
        <template v-else-if="showDetail && detailType==='out'">
          <div class="detail-panel">
            <h3 class="detail-title"><el-icon style="margin-right:6px;"><Document /></el-icon>外出申请详情</h3>
            <el-descriptions :column="1" border class="detail-desc">
              <el-descriptions-item label="客户姓名">{{ detailRow.name }}</el-descriptions-item>
              <el-descriptions-item label="外出事由">{{ detailRow.outReason }}</el-descriptions-item>
              <el-descriptions-item label="外出时间">{{ formatDateWithTime(detailRow.outTime) }}</el-descriptions-item>
              <el-descriptions-item label="预计回院时间">{{ formatDateWithTime(detailRow.planTime) }}</el-descriptions-item>
              <el-descriptions-item label="陪同人">{{ detailRow.people }}</el-descriptions-item>
              <el-descriptions-item label="与老人关系">{{ detailRow.relationship }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ detailRow.tel }}</el-descriptions-item>
              <el-descriptions-item label="审批时间">{{ detailRow.checkTime ? formatDateWithTime(detailRow.checkTime) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="审批原因">{{ detailRow.checkReason || '-' }}</el-descriptions-item>
              <el-descriptions-item label="审批状态">
                <span v-if="detailRow.status===1" style="color:#67C23A;">审核通过</span>
                <span v-else-if="detailRow.status===2" style="color:#F56C6C;">审核不通过</span>
                <span v-else>未审批</span>
              </el-descriptions-item>
              <el-descriptions-item label="实际回院时间">
                <template v-if="detailRow.status===1 && !detailRow.inTime">
                  <el-date-picker v-model="detailRow.tempInTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" placeholder="实际回院时间" @change="handleConfirmInTime(detailRow)" style="width: 100%" />
                </template>
                <template v-else>
                  {{ detailRow.inTime ? formatDateWithTime(detailRow.inTime) : '-' }}
                </template>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </template>
        <template v-else>
          <div v-if="activeTab==='checkout'">
            <div class="table-scroll">
              <el-table :data="checkoutList" style="width:100%" :row-class-name="tableRowClassName">
                <el-table-column label="退住类型" prop="checkoutType">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><Document /></el-icon>退住类型
                  </template>
                  <template #default="scope">
                    <el-tag :type="scope.row.checkoutType===0?'success':scope.row.checkoutType===1?'danger':'warning'" effect="plain">
                      <el-icon style="margin-right:2px"><Document /></el-icon>{{ formatCheckoutType(scope.row.checkoutType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="退住原因" prop="checkoutReason" />
                <el-table-column label="退住时间" prop="checkoutTime">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><Clock /></el-icon>退住时间
                  </template>
                  <template #default="scope">
                    <el-icon style="color:#409EFF;margin-right:2px"><Clock /></el-icon>{{ formatDateWithTime(scope.row.checkoutTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="状态" prop="status">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><Flag /></el-icon>状态
                  </template>
                  <template #default="scope">
                    <el-tag :type="scope.row.status===1?'success':scope.row.status===2?'danger':'info'" effect="plain">
                      <el-icon v-if="scope.row.status===1" style="color:#67C23A;margin-right:2px"><CircleCheck /></el-icon>
                      <el-icon v-else-if="scope.row.status===2" style="color:#F56C6C;margin-right:2px"><CircleClose /></el-icon>
                      <el-icon v-else style="color:#909399;margin-right:2px"><MoreFilled /></el-icon>
                      {{ getStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><View /></el-icon>操作
                  </template>
                  <template #default="scope">
                    <el-button size="small" type="primary" plain @click="showCheckoutDetail(scope.row)">
                      <el-icon style="margin-right:4px"><View /></el-icon>查看详情
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
          <div v-else>
            <div class="table-scroll">
              <el-table :data="outList" style="width:100%" :row-class-name="tableRowClassName">
                <el-table-column label="外出事由" prop="outReason">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><Collection /></el-icon>外出事由
                  </template>
                </el-table-column>
                <el-table-column label="外出时间" prop="outTime">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><Clock /></el-icon>外出时间
                  </template>
                  <template #default="scope">
                    <el-icon style="color:#409EFF;margin-right:2px"><Clock /></el-icon>{{ formatDateWithTime(scope.row.outTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="状态" prop="status">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><Flag /></el-icon>状态
                  </template>
                  <template #default="scope">
                    <el-tag :type="scope.row.status===1?'success':scope.row.status===2?'danger':'info'" effect="plain">
                      <el-icon v-if="scope.row.status===1" style="color:#67C23A;margin-right:2px"><CircleCheck /></el-icon>
                      <el-icon v-else-if="scope.row.status===2" style="color:#F56C6C;margin-right:2px"><CircleClose /></el-icon>
                      <el-icon v-else style="color:#909399;margin-right:2px"><MoreFilled /></el-icon>
                      {{ getStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #header>
                    <el-icon style="color:#409EFF;margin-right:4px"><View /></el-icon>操作
                  </template>
                  <template #default="scope">
                    <el-button size="small" type="primary" plain @click="showOutDetail(scope.row)">
                      <el-icon style="margin-right:4px"><View /></el-icon>查看详情
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { Search, RefreshRight, User, Document, Phone, Medal, Collection, Back, Plus, Clock, Flag, MoreFilled, View, CircleCheck, CircleClose } from '@element-plus/icons-vue';
import { sendMessage } from '@/api/message';

const searchForm = ref({ name: '' });
const tableData = ref([]); // 客户列表
const selectedIdx = ref(0);
const activeTab = ref('checkout'); // 'checkout' or 'out'
const checkoutList = ref([]); // 当前客户退住记录
const outList = ref([]); // 当前客户外出记录
const showDetail = ref(false);
const detailType = ref(''); // 'checkout' or 'out'
const detailRow = ref({});
const levelOptions = ref([]);
const baseUrl = 'http://localhost:9000';
const defaultAvatar = '';
const showApplyForm = ref(false);
const applyForm = ref({});
const applyFormRef = ref(null);
const applyRules = ref({});

// 加载护理级别选项
const getLevelName = (levelId) => {
  const level = levelOptions.value.find(l => l.levelId === levelId);
  return level ? level.levelName : '未知';
};

const loadLevelOptions = () => {
  axios.get('/nursinglevel/search', { params: { status: 1 } })
    .then(response => {
      if (response.data.states === 200) {
        levelOptions.value = response.data.data;
      }
    });
};

// 客户列表加载
const loadCustomerData = () => {
  axios.get('/customer/type', {
    params: {
      current: 1,
      pageSize: 9999, // 取全部
      name: searchForm.value.name,
      userId: localStorage.getItem('userId')
    }
  })
    .then(response => {
      if (response.data.states === 200) {
        tableData.value = response.data.data;
        if (tableData.value.length > 0) {
          selectedIdx.value = 0;
          loadAllRecords();
        } else {
          checkoutList.value = [];
          outList.value = [];
          showDetail.value = false;
        }
      }
    });
};

// 选中客户
function selectCustomer(idx) {
  selectedIdx.value = idx;
  showDetail.value = false;
  loadAllRecords();
}

// 加载当前客户的退住和外出记录
function loadAllRecords() {
  const customer = tableData.value[selectedIdx.value];
  if (!customer) return;
  // 退住
  axios.get('/checkout/customerpage', {
    params: {
      current: 1,
      pageSize: 9999,
      customerId: customer.customerId,
      userId: localStorage.getItem('userId')
    }
  }).then(res => {
    if (res.data.states === 200) {
      checkoutList.value = (res.data.data || []).map(item => ({
        ...item,
        name: customer.name
      }));
    } else {
      checkoutList.value = [];
    }
  });
  // 外出
  axios.get('/outrecord/customerpage', {
    params: {
      current: 1,
      pageSize: 9999,
      customerId: customer.customerId,
      userId: localStorage.getItem('userId')
    }
  }).then(res => {
    if (res.data.states === 200) {
      outList.value = (res.data.data || []).map(item => ({
        ...item,
        name: customer.name
      }));
    } else {
      outList.value = [];
    }
  });
}

// 退住类型格式化
function formatCheckoutType(type) {
  if (type === 0) return '正常退住';
  if (type === 1) return '死亡退住';
  if (type === 2) return '保留床位退住';
  return '-';
}

// 状态格式化
function getStatusText(status) {
  return status === 1 ? '审核通过' : status === 2 ? '审核不通过' : '已提交';
}
function getStatusClass(status) {
  if (status === 1) return 'status-approved';
  if (status === 2) return 'status-rejected';
  return 'status-pending';
}
function tableRowClassName({ row }) {
  if (row.status === 1) return 'success-row';
  if (row.status === 2) return 'error-row';
  return 'default-row';
}

// 时间格式化
function formatDateWithTime(date) {
  if (!date) return '-';
  if (!(date instanceof Date)) date = new Date(date);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

// 详情弹窗逻辑
function showCheckoutDetail(row) {
  detailRow.value = { ...row };
  detailType.value = 'checkout';
  showDetail.value = true;
}
function showOutDetail(row) {
  detailRow.value = { ...row };
  detailType.value = 'out';
  showDetail.value = true;
}
// 外出详情填写实际回院时间
function handleConfirmInTime(row) {
  if (!row.tempInTime) {
    ElMessage.error('请选择实际回院时间');
    return;
  }
  axios.post(`/outrecord/updateInTime?outId=${row.outId}&inTime=${row.tempInTime}`)
    .then(response => {
      if (response.data.states === 200) {
        ElMessage.success('时间更新成功');
        row.inTime = row.tempInTime;
        row.tempInTime = null;
        showDetail.value = false;
        loadAllRecords();
      } else {
        ElMessage.error('时间更新失败: ' + response.data.msg);
      }
    }).catch(error => {
      ElMessage.error('时间更新失败: ' + error.message);
      row.tempInTime = null;
    });
}

// 搜索和重置
function handleSearch() {
  loadCustomerData();
}
function handleReset() {
  searchForm.value.name = '';
  loadCustomerData();
}

// 申请表单初始化
async function initApplyForm() {
  const customer = tableData.value[selectedIdx.value];
  if (!customer) return;
  if (activeTab.value === 'checkout') {
    applyForm.value = {
      name: customer.name,
      caregiverName: await getCareStaffNameById(localStorage.getItem('userId')),
      checkoutType: null,
      checkoutReason: '',
      checkoutTime: ''
    };
    applyRules.value = {
      checkoutType: [{ required: true, message: '请选择退住类型', trigger: 'change' }],
      checkoutReason: [{ required: true, message: '请输入退住原因', trigger: 'blur' }],
      checkoutTime: [{ required: true, message: '请选择退住时间', trigger: 'change' }]
    };
  } else {
    applyForm.value = {
      name: customer.name,
      caregiverName: await getCareStaffNameById(localStorage.getItem('userId')),
      outReason: '',
      outTime: '',
      planTime: '',
      people: '',
      relationship: '',
      tel: ''
    };
    applyRules.value = {
      outReason: [{ required: true, message: '请输入外出事由', trigger: 'blur' }],
      outTime: [{ required: true, message: '请选择外出时间', trigger: 'change' }],
      planTime: [{ required: true, message: '请选择预计回院时间', trigger: 'change' }],
      people: [{ required: true, message: '请输入陪同人', trigger: 'blur' }],
      relationship: [{ required: true, message: '请选择与老人关系', trigger: 'change' }],
      tel: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
    };
  }
}

async function getCareStaffNameById(userId) {
  try {
    const response = await axios.get(`/user/careStaff?userId=${userId}`);
    if (response.data.states === 200) {
      return response.data.data.name || '未知护工';
    } else {
      return '未知护工';
    }
  } catch {
    return '未知护工';
  }
}

function resetApplyForm() {
  initApplyForm();
}

async function submitApplyForm() {
  await applyFormRef.value.validate(async (valid) => {
    if (!valid) return;
    if (activeTab.value === 'checkout') {
      // 退住申请
      await axios.post('/checkout/add', {
        customerId: tableData.value[selectedIdx.value].customerId,
        userId: localStorage.getItem('userId'),
        checkoutType: applyForm.value.checkoutType,
        checkoutReason: applyForm.value.checkoutReason,
        checkoutTime: applyForm.value.checkoutTime,
        status: 0
      });
      // 发送消息给管理员
      await sendMessage({
        send: localStorage.getItem('userId'),
        receive: 1,
        content: `${applyForm.value.name}提交了退住申请，请及时查看`
      });
      ElMessage.success('退住申请已提交');
    } else {
      // 外出申请
      await axios.post('/outrecord/add', {
        customerId: tableData.value[selectedIdx.value].customerId,
        userId: localStorage.getItem('userId'),
        outReason: applyForm.value.outReason,
        outTime: applyForm.value.outTime,
        planTime: applyForm.value.planTime,
        people: applyForm.value.people,
        relationship: applyForm.value.relationship,
        tel: applyForm.value.tel,
        status: 0
      });
      // 发送消息给管理员
      await sendMessage({
        send: localStorage.getItem('userId'),
        receive: 1,
        content: `${applyForm.value.name}提交了外出申请，请及时查看`
      });
      ElMessage.success('外出申请已提交');
    }
    showApplyForm.value = false;
    loadAllRecords();
  });
}

function switchTab(tab) {
  activeTab.value = tab;
  showApplyForm.value = false;
  showDetail.value = false;
}

function handleBack() {
  if (showApplyForm.value) {
    showApplyForm.value = false;
  } else if (showDetail.value) {
    showDetail.value = false;
  }
}

watch([activeTab, selectedIdx], async () => {
  showApplyForm.value = false;
  showDetail.value = false;
  loadAllRecords();
  await initApplyForm();
});

// 初始化
onMounted(() => {
  loadLevelOptions();
  loadCustomerData();
});
</script>

<style scoped>
.request-flex {
  display: flex;
  height: 82.5vh;
  background: #f7faff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.04);
  padding: 0;
  gap: 0;
}
.customer-list-bg {
  width: 320px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  padding: 24px 0 0 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  overflow-y: auto;
  max-height: 80vh;
}
.customer-search-bar {
  width: 100%;
  display: flex;
  justify-content: center;
  margin-bottom: 6px;
}
.customer-search-bar :deep(.el-input__wrapper) {
  border-radius: 20px 0 0 20px !important;
}
.customer-search-bar :deep(.el-input-group__append) {
  background: #409EFF;
  color: #fff;
  border-radius: 0 20px 20px 0 !important;
  padding: 0 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
}
.customer-search-bar :deep(.el-input-group__append .el-icon) {
  font-size: 18px;
}
.customer-card {
  width: 260px;
  background: #f8f9fa;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  padding: 16px 18px;
  cursor: pointer;
  transition: box-shadow 0.2s, background 0.2s, border 0.2s;
  border: 2px solid #e0e0e0;
  position: relative;
}
.customer-card.active {
  border: 2px solid #FFD666;
  background: #fffbe6;
}
.customer-card .avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: 16px;
  object-fit: cover;
  background: #e0e7ef;
}
.customer-card .info {
  flex: 1;
}
.customer-card .name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.customer-card .name {
  font-size: 17px;
  font-weight: bold;
  color: #333;
  text-align: left;
}
.customer-card .tel {
  font-size: 14px;
  color: #888;
  margin-left: 10px;
  text-align: right;
  flex-shrink: 0;
}
.customer-card .level {
  font-size: 14px;
  color: #4a90e2;
  margin-top: 4px;
  display: flex;
  align-items: center;
  text-align: left;
}
.request-detail {
  flex: 1;
  padding: 32px 40px;
  background: #f7faff;
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
}
.switch-row {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  margin-bottom: 18px;
}
.switch-row .el-button-group {
  gap: 18px;
  margin-right: 32px;
}
.table-scroll {
  max-height: 260px;
  overflow-y: auto;
  margin-bottom: 18px;
}
.detail-panel {
  margin-top: 18px;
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
.status-approved {
  color: #67c23a;
  font-weight: bold;
}
.status-rejected {
  color: #f56c6c;
  font-weight: bold;
}
.status-pending {
  color: #909399;
  font-weight: bold;
}
.success-row {
  background-color: #f0f9eb;
}
.error-row {
  background-color: #fef0f0;
}
.default-row {
  background-color: #f5f5f5;
}
/* 右侧tab按钮、表格、详情区样式 */
.switch-row .el-button-group {
  gap: 18px;
  margin-right: 20px;
}
.switch-row .el-button {
  font-size: 16px;
  font-weight: bold;
  border-radius: 20px;
  padding: 8px 28px;
  transition: background 0.2s, color 0.2s;
  display: flex;
  align-items: center;
}
.switch-row .el-button--primary {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
}
.switch-row .el-button--default {
  background: #fff !important;
  color: #409EFF !important;
  border: 1.5px solid #409EFF !important;
}
.table-scroll .el-table {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 0 0;
  min-height: 120px;
}
.table-scroll :deep(.el-table th),
.table-scroll :deep(.el-table td) {
  text-align: center !important;
}
.tab-btn {
  font-size: 16px;
  font-weight: bold;
  border-radius: 20px !important;
  padding: 8px 28px;
  transition: background 0.2s, color 0.2s;
  display: flex;
  align-items: center;
  border: 2px solid #40a0ff !important;

  box-shadow: none !important;
  margin-right: 20px;
}
.tab-btn:last-child {
  margin-right: 20px;
}
.tab-btn-active {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  border: 2px solid #40a0ff !important;
}
.tab-btn-inactive {
  background: #fff !important;
  color: #409EFF !important;
  border: 2px solid #40a0ff !important;
}
.tab-btn .el-icon {
  font-size: 18px;
}
.divider {
  height: 1px;
  background: #e5eaf3;
  margin: 0 0 18px 0;
}
.table-action-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}
.apply-btn {
  background: linear-gradient(90deg, #faad14 0%, #ffd666 100%) !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 15px;
  padding: 0 22px;
  box-shadow: 0 2px 8px rgba(250,173,20,0.10);
  transition: background 0.2s;
}
.apply-btn:hover {
  background: linear-gradient(90deg, #ffd666 0%, #faad14 100%) !important;
}
.form-panel {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 32px 36px 18px 36px;
  margin-bottom: 18px;
  max-width: 520px;
}
.form-title {
  font-size: 20px;
  font-weight: bold;
  color: #2563a6;
  margin-bottom: 18px;
  text-align: left;
}
.apply-form {
  margin-top: 8px;
}
.form-btn-row {
  display: flex;
  gap: 18px;
  margin-top: 18px;
  justify-content: flex-start;
}
.back-btn {
  font-size: 15px;
  border-radius: 18px;
  padding: 6px 22px;
  font-weight: bold;
  background: #fffbe6;
  color: #faad14;
  border: 1.5px solid #faad14;
  transition: background 0.2s, color 0.2s;
  margin-bottom: 18px;
}
.back-btn:hover {
  background: #faad14;
  color: #fff;
}
.action-row-flex {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  margin-bottom: 12px;
  gap: 0;
}
.left-btn {
  margin-right: 0;
  margin-left: 0;
  align-self: flex-start;
}
.center-btn-wrap {
  flex: 1;
  display: flex;
  justify-content: center;
}
.blue-btn {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 15px;
  padding: 0 22px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  transition: background 0.2s;
}
.blue-btn:hover {
  background: linear-gradient(90deg, #66b1ff 0%, #409EFF 100%) !important;
}
.table-container {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 32px 36px 18px 36px;
  margin-bottom: 18px;
  width: 1000px;
  margin-left: auto;
  margin-right: auto;
}
.customer-status-badge {
  position: absolute;
  right: 18px;
  bottom: 12px;
  padding: 2px 14px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  background: #fff;
  border: 1.5px solid #e0e0e0;
  z-index: 2;
  transition: background 0.2s, color 0.2s;
}
.status-normal {
  color: #52c41a;
  border-color: #b7eb8f;
  background: #f6ffed;
}
.status-out {
  color: #faad14;
  border-color: #ffe58f;
  background: #fffbe6;
}
.status-other {
  color: #888;
  border-color: #e0e0e0;
  background: #fafafa;
}
</style>