<template>
  <div class="nursing-service-main">
    <!-- 左侧客户卡片区 -->
    <div class="customer-list-panel">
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
           v-for="item in tableData"
           :key="item.customerId"
           :class="{active: item.customerId === selectedCustomer?.customerId}"
           @click="selectCustomer(item)">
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
    <div class="detail-panel">
      <div class="tab-btn-group">
        <el-button :type="activeTab==='project' ? 'primary' : 'default'" @click="activeTab='project'" class="tab-btn">
          <el-icon style="margin-right:6px"><Collection /></el-icon>护理项目
        </el-button>
        <el-button :type="activeTab==='record' ? 'primary' : 'default'" @click="activeTab='record'" class="tab-btn">
          <el-icon style="margin-right:6px"><Document /></el-icon>护理记录
        </el-button>
      </div>
      <div class="tab-content">
        <template v-if="activeTab==='project'">
          <template v-if="!showCareForm">
            <!-- 护理项目表格 -->
            <el-table :data="projectTableData" style="width: 100%; margin-bottom: 16px;">
              <el-table-column label="项目名称" align="center">
                <template #default="scope">
                  <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
                </template>
              </el-table-column>
              <el-table-column label="周期" align="center">
                <template #default="scope">
                  <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.cycle }} 天
                </template>
              </el-table-column>
              <el-table-column label="周期内频次" align="center">
                <template #default="scope">
                  <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.num }}
                </template>
              </el-table-column>
              <el-table-column label="剩余数量" align="center">
                <template #default="scope">
                  <el-icon style="color:#1976d2;margin-right:4px"><Box /></el-icon>{{ scope.row.remaining }}
                </template>
              </el-table-column>
              <el-table-column label="到期时间" align="center">
                <template #default="scope">
                  <el-icon style="color:#faad14;margin-right:4px"><Calendar /></el-icon>{{ scope.row.deadline }}
                </template>
              </el-table-column>
              <el-table-column label="状态" align="center">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
                    {{ scope.row.status === 1 ? '正常' : '到期' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" align="center">
<template #default="scope">
  <el-button
    size="small"
                    class="go-care-btn"
                    @click="openCareForm(scope.row)"
                    :disabled="scope.row.remaining <= 0"
  >
    <el-icon style="margin-right: 5px"><Edit /></el-icon>去护理
  </el-button>
</template>
        </el-table-column>
            </el-table>
          </template>
          <template v-else>
            <!-- 护理单表单 -->
            <div class="care-form-header">
              <el-button type="warning" @click="closeCareForm" class="back-btn">
                <el-icon style="margin-right: 8px;"><Back /></el-icon>返回
              </el-button>
            </div>
            <el-form :model="careForm" ref="careFormRef" label-width="120px" class="care-form-custom">
              <el-form-item label="客户姓名">
                <el-input v-model="careForm.name" disabled prefix-icon="User" />
              </el-form-item>
              <el-form-item label="护理项目编号">
                <el-input v-model="careForm.number" disabled prefix-icon="Document" />
              </el-form-item>
              <el-form-item label="护理项目名称">
                <el-input v-model="careForm.projectName" disabled prefix-icon="Collection" />
              </el-form-item>
              <el-form-item label="护理日期">
                <el-date-picker
                  v-model="careForm.time"
                  type="datetime"
                  placeholder="选择日期和时间"
                  format="YYYY/MM/DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%;"
                  prefix-icon="Calendar"
                />
              </el-form-item>
              <el-form-item label="护理内容">
                <el-input type="textarea" v-model="careForm.info" :rows="3" prefix-icon="Edit" />
              </el-form-item>
              <el-form-item label="护理人员">
                <el-input v-model="careForm.careStaff" disabled prefix-icon="UserFilled" />
              </el-form-item>
              <div class="care-form-btns">
                <el-button type="primary" @click="submitCareForm" class="submit-btn">
                  <el-icon style="margin-right: 6px"><Check /></el-icon>提交
                </el-button>
                <el-button @click="resetCareForm" class="reset-btn">
                  <el-icon style="margin-right: 6px"><RefreshRight /></el-icon>重置
                </el-button>
              </div>
            </el-form>
          </template>
        </template>
        <template v-else>
          <div style="display: flex; justify-content: flex-end; align-items: center; margin-bottom: 10px;">
            <span style="margin-right: 10px; color: #2563a6; font-weight: bold; font-size: 15px;">请选择开始时间</span>
            <el-date-picker
              v-model="recordTime"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="handleRecordTimeChange"
              style="width: 180px;"
            />
          </div>
          <el-table :data="recordTableData" style="width: 100%; margin-bottom: 16px; max-height: 400px; overflow-y: auto;">
            <el-table-column label="项目名称" align="center">
              <template #default="scope">
                <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
              </template>
            </el-table-column>
            <el-table-column label="护理内容" align="center">
              <template #default="scope">
                <el-icon style="color:#1976d2;margin-right:4px"><Edit /></el-icon>{{ scope.row.info }}
              </template>
            </el-table-column>
            <el-table-column label="时间" align="center" width="200">
              <template #default="scope">
                <el-icon style="color:#faad14;margin-right:4px"><Calendar /></el-icon>
                {{ formatDateTime(scope.row.time) }}
          </template>
        </el-table-column>
            <el-table-column label="护理次数" align="center">
          <template #default="scope">
                <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.number }}
          </template>
        </el-table-column>
      </el-table>

        </template>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { Search, Medal, Collection, Document, Timer, Finished, Box, Calendar, Edit, Back, User, UserFilled, Check, RefreshRight, Phone } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import dayjs from 'dayjs';

const baseUrl = 'http://localhost:9000';
const defaultAvatar = '';
const tableData = ref([]);
const searchForm = ref({ name: '' });
const selectedCustomer = ref(null);
const levelOptions = ref([]);
const activeTab = ref('project');

// 分页相关
const currentPage = ref(1);
const pageSize = ref(99999); // 传递一个很大的数
const total = ref(0);

const getLevelName = (levelId) => {
  if (!levelId) return '未设置';
  const level = levelOptions.value.find(l => l.levelId === levelId);
  return level ? level.levelName : '未知';
};

const handleSearch = () => {
  currentPage.value = 1;
  loadCustomerData();
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCustomerData();
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerData();
};

const selectCustomer = (item) => {
  selectedCustomer.value = item;
};

const loadCustomerData = () => {
  axios.get('/customer/type', {
    params: {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchForm.value.name,
      userId: localStorage.getItem('userId')
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      tableData.value = response.data.data;
      total.value = response.data.total;
      // 自动选中第一个客户
      if (!selectedCustomer.value && tableData.value.length > 0) {
        selectCustomer(tableData.value[0]);
      }
    } else {
      ElMessage.error('加载数据失败: ' + response.data.msg);
    }
  })
  .catch(error => {
    ElMessage.error('加载数据失败: ' + error.message);
  });
};

const loadLevelOptions = () => {
  axios.get('/nursinglevel/search', { params: { status: 1 } })
  .then(response => {
    if (response.data.states === 200) {
      levelOptions.value = response.data.data;
    } else {
      ElMessage.error('加载护理级别失败: ' + response.data.msg);
    }
  })
  .catch(error => {
    ElMessage.error('加载护理级别失败: ' + error.message);
  });
};

// 护理项目表格相关
const projectTableData = ref([]);
const projectCurrentPage = ref(1);
const projectPageSize = ref(99999); // 传递一个很大的数
const projectTotal = ref(0);

// 护理记录表格相关
const recordTableData = ref([]);
const recordCurrentPage = ref(1);
const recordPageSize = ref(99999); // 传递一个很大的数
const recordTotal = ref(0);
const recordTime = ref(null); // 时间筛选

// 表单相关
const showCareForm = ref(false);
const careForm = ref({
  name: '',
  number: '',
  projectName: '',
  time: '',
  info: '',
  careStaff: ''
});
const careFormRef = ref(null);
let careProjectRow = null;

const openCareForm = async (row) => {
  showCareForm.value = true;
  careProjectRow = row;
  careForm.value.name = selectedCustomer.value.name;
  careForm.value.number = row.number;
  careForm.value.projectName = row.projectName;
  careForm.value.time = new Date();
  careForm.value.info = '';
  // 获取护理人员姓名
  const userId = localStorage.getItem('userId');
  if (userId) {
    try {
      const response = await axios.get(`/user/careStaff?userId=${userId}`);
      if (response.data.states === 200) {
        careForm.value.careStaff = response.data.data.name;
      } else {
        careForm.value.careStaff = '';
      }
    } catch {
      careForm.value.careStaff = '';
    }
  }
};
const closeCareForm = () => {
  showCareForm.value = false;
};
const resetCareForm = () => {
  if (careProjectRow) openCareForm(careProjectRow);
};
const submitCareForm = () => {
  careFormRef.value.validate(async (valid) => {
    if (valid) {
      const time = careForm.value.time
        ? dayjs(careForm.value.time).toISOString()
        : dayjs().toISOString();

      const NursingRecord = {
        customerId: selectedCustomer.value.customerId,
        projectId: careProjectRow.projectId,
        time: time,
        info: careForm.value.info,
        userId: localStorage.getItem('userId')
      };

      try {
        const response = await axios.post('/nursingrecord/add', NursingRecord);
        if (response.data.states === 200) {
          ElMessage.success('护理单提交成功');
          showCareForm.value = false;
          loadProjectTable();
        } else {
          ElMessage.error('护理单提交失败: ' + response.data.msg);
        }
      } catch (error) {
        ElMessage.error('护理单提交失败: ' + error.message);
      }
    }
  });
};

// 监听客户切换，自动加载数据
watch(selectedCustomer, (val) => {
  if (val) {
    loadProjectTable();
    loadRecordTable();
  }
});

// 加载护理项目表格数据
const loadProjectTable = async () => {
  if (!selectedCustomer.value) return;
  try {
    const params = {
      current: 1,
      pageSize: projectPageSize.value,
      customerId: selectedCustomer.value.customerId
    };
    const response = await axios.get('/customerproject/projects', { params });
    if (response.data.states === 200) {
      const projects = response.data.data;
      // 整合项目信息和剩余数量、到期时间、状态等
      const mergedProjects = [];
      for (const project of projects) {
        const projectInfo = await getProjectNameById(project.projectId);
        mergedProjects.push({
          ...projectInfo, // 项目基础信息（projectName, cycle, num, money, projectInfo, number...）
          remaining: project.remaining,
          deadline: project.deadline,
          status: project.status
        });
      }
      projectTableData.value = mergedProjects;
      projectTotal.value = response.data.total;
    } else {
      projectTableData.value = [];
      projectTotal.value = 0;
    }
  } catch (error) {
    projectTableData.value = [];
    projectTotal.value = 0;
  }
};

const handleProjectSizeChange = (val) => {
  projectPageSize.value = val;
  loadProjectTable();
};
const handleProjectCurrentChange = (val) => {
  projectCurrentPage.value = val;
  loadProjectTable();
};

// 加载护理记录表格数据
const loadRecordTable = async () => {
  if (!selectedCustomer.value) return;
  try {
    const params = {
      current: 1,
      pageSize: recordPageSize.value,
      customerId: selectedCustomer.value.customerId,
      userId: localStorage.getItem('userId'),
      startTime: recordTime.value ? dayjs(recordTime.value).format('YYYY-MM-DD') : undefined
    };
    const response = await axios.get('/nursingrecord/page', { params });
    if (response.data.states) {
      const data = response.data.data;
      const enhancedData = await Promise.all(data.map(async (item) => {
        const projectName = await getProjectNameById(item.projectId);
        return {
          ...item,
          projectName: projectName.projectName,
        };
      }));
      recordTableData.value = enhancedData;
      recordTotal.value = response.data.total;
    } else {
      recordTableData.value = [];
      recordTotal.value = 0;
    }
  } catch (error) {
    recordTableData.value = [];
    recordTotal.value = 0;
  }
};
const handleRecordSizeChange = (val) => {
  recordPageSize.value = val;
  loadRecordTable();
};
const handleRecordCurrentChange = (val) => {
  recordCurrentPage.value = val;
  loadRecordTable();
};

// 获取项目名称
const getProjectNameById = async (projectId) => {
  try {
    const response = await axios.get(`/nursingproject/name?projectId=${projectId}`);
    if (response.data.states === 200) {
      return response.data.data;
    } else {
      return '未知项目';
    }
  } catch {
    return '未知项目';
  }
};

// 去护理
const goCare = (row) => {
  router.push({
    path: '/nursing/customerService',
    query: {
      customerId: selectedCustomer.value.customerId
    }
  });
};

// 时间筛选
const handleRecordTimeChange = () => {
  loadRecordTable();
};

const formatDateTime = (val) => val ? dayjs(val).format('YYYY-MM-DD HH:mm:ss') : '';

onMounted(() => {
  loadCustomerData();
  loadLevelOptions();
});
</script>

<style scoped>
.nursing-service-main {
  display: flex;
  height: 82.5vh;
  background: #f7faff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.04);
}
.customer-list-panel {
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
.detail-panel {
  flex: 1;
  padding: 32px 40px;
  background: #f7faff;
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
}
.tab-btn-group {
  display: flex;
  gap: 18px;
  margin-bottom: 18px;
}
.tab-btn {
  font-size: 16px;
  font-weight: bold;
  border-radius: 20px;
  padding: 8px 28px;
  transition: background 0.2s, color 0.2s;
  display: flex;
  align-items: center;
}
.tab-btn.el-button--primary {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
}
.tab-btn.el-button--default {
  background: #fff !important;
  color: #409EFF !important;
  border: 1.5px solid #409EFF !important;
}
.tab-content {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 24px 32px;
  min-height: 400px;
  overflow-y: auto;
  max-height: 70vh;
}
/* 美化去护理按钮 */
.el-button.go-care-btn {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 15px;
  padding: 0 22px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  transition: background 0.2s;
}
.el-button.go-care-btn:hover {
  background: linear-gradient(90deg, #66b1ff 0%, #409EFF 100%) !important;
}
.care-form-header {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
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
}
.back-btn:hover {
  background: #faad14;
  color: #fff;
}
.care-form-custom {
  max-width: 520px;
  background: #f8f9fa;
  border-radius: 16px;
  padding: 32px 36px 18px 36px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  margin: 0 auto 0 0;
}
.care-form-custom :deep(.el-form-item__label) {
  font-weight: bold;
  color: #2563a6;
  font-size: 15px;
  text-align: left;
}
.care-form-custom :deep(.el-input),
.care-form-custom :deep(.el-textarea) {
  border-radius: 8px;
  font-size: 15px;
}
.care-form-btns {
  display: flex;
  gap: 18px;
  margin-top: 18px;
  justify-content: flex-start;
}
.submit-btn {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 15px;
  padding: 0 22px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  transition: background 0.2s;
}
.submit-btn:hover {
  background: linear-gradient(90deg, #66b1ff 0%, #409EFF 100%) !important;
}
.reset-btn {
  background: #fff !important;
  color: #409EFF !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 15px;
  padding: 0 22px;
  border: 1.5px solid #409EFF !important;
  transition: background 0.2s, color 0.2s;
}
.reset-btn:hover {
  background: #409EFF !important;
  color: #fff !important;
}
:deep(.el-table th),
:deep(.el-table td) {
  text-align: center !important;
}
</style>