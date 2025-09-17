<template>
  <div class="customer-level-main">
    <!-- 左侧客户卡片区 -->
    <div class="customer-list-panel">
      <div class="customer-search-bar">
        <el-input
          v-model="searchForm.name"
          placeholder="搜索客户姓名"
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
      </div>
      <div class="customer-pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5]"
          :background="true"
          layout="total, prev, pager, next"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    <!-- 右侧护理记录表格区 -->
    <div class="project-config-panel">
      <div v-if="selectedCustomer">
        <el-card shadow="hover">
          <template #header>
            <span>护理记录 - {{ selectedCustomer.name }}</span>
          </template>
          <div class="record-search-bar">
            <el-date-picker
              v-model="searchTime"
              type="datetime"
              placeholder="按日期搜索"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 220px; height: 38px;"
              @change="handleTimeSearch"
              clearable
            />
            <el-button type="primary" @click="handleTimeSearch" class="search-btn">搜索</el-button>
            <el-button @click="resetTimeSearch" class="reset-btn">重置</el-button>
          </div>
          <el-table :data="nursingRecords" style="width: 100%; min-width: 1000px; margin-bottom: 16px;">
            <el-table-column label="序号" type="index" width="80">
              <template #default="scope">
                <el-icon style="color:#1976d2;margin-right:4px"><Document /></el-icon>{{ scope.$index + 1 }}
              </template>
            </el-table-column>
            <el-table-column label="姓名" prop="name">
              <template #default="scope">
                <el-icon style="color:#409EFF;margin-right:4px"><User /></el-icon>{{ scope.row.name }}
              </template>
            </el-table-column>
            <el-table-column label="项目名称" prop="projectName">
              <template #default="scope">
                <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
              </template>
            </el-table-column>
            <el-table-column label="护理内容" prop="info">
              <template #default="scope">
                <el-icon style="color:#faad14;margin-right:4px"><Edit /></el-icon>{{ scope.row.info }}
              </template>
            </el-table-column>
            <el-table-column label="时间" prop="time">
              <template #default="scope">
                <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.time }}
              </template>
            </el-table-column>
            <el-table-column label="护理次数" prop="number">
              <template #default="scope">
                <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.number }}
              </template>
            </el-table-column>
            <el-table-column label="护工姓名" prop="careStaff">
              <template #default="scope">
                <el-icon style="color:#1976d2;margin-right:4px"><UserFilled /></el-icon>{{ scope.row.careStaff }}
              </template>
            </el-table-column>
            <template #empty>
              <div style="color:#aaa;">暂无护理记录</div>
            </template>
          </el-table>
        </el-card>
      </div>
      <div v-else class="empty-tip">请选择左侧客户查看护理记录</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { Phone, Medal } from '@element-plus/icons-vue';

const baseUrl = 'http://localhost:9000';
const defaultAvatar = '';
const searchForm = ref({ name: '' });
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);
const levelOptions = ref([]);
const selectedCustomer = ref(null);
const nursingRecords = ref([]);
const searchTime = ref(null);

const getLevelName = (levelId) => {
  const level = levelOptions.value.find(l => l.levelId === levelId);
  return level ? level.levelName : '未设置';
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCustomerData();
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerData();
};
const handleSearch = () => {
  currentPage.value = 1;
  loadCustomerData();
};

const selectCustomer = (item) => {
  selectedCustomer.value = item;
  loadNursingRecords(item.customerId);
};

const loadCustomerData = () => {
  axios.get('/customer/type', {
    params: {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchForm.value.name
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      tableData.value = [...response.data.data].reverse();
      total.value = response.data.total;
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

const loadNursingRecords = async (customerId) => {
  try {
    const params = {
      current: 1,
      pageSize: 100,
      customerId: customerId,
      startTime: searchTime.value
    };
    const response = await axios.get('/nursingrecord/page', { params });
    if (response.data.states === 200 && response.data.data && response.data.data.length > 0) {
      const data = response.data.data;
      // 并发补全项目名称和护工姓名
      const enhancedData = await Promise.all(data.map(async (item) => {
        const projectName = await getProjectNameById(item.projectId);
        const careStaffName = await getCareStaffNameById(item.userId);
        return {
          ...item,
          name: selectedCustomer.value.name,
          projectName: projectName,
          info: item.info || '',
          time: formatDateWithTime(item.time),
          number: item.number,
          careStaff: careStaffName
        };
      }));
      nursingRecords.value = enhancedData;
    } else {
      nursingRecords.value = [];
    }
  } catch (error) {
    nursingRecords.value = [];
    ElMessage.error('加载护理记录失败: ' + error.message);
  }
};

const getProjectNameById = async (projectId) => {
  try {
    const response = await axios.get(`/nursingproject/name?projectId=${projectId}`);
    if (response.data.states === 200) {
      return response.data.data.projectName || '未知项目';
    } else {
      return '未知项目';
    }
  } catch (error) {
    return '未知项目';
  }
};
const getCareStaffNameById = async (userId) => {
  try {
    const response = await axios.get(`/user/careStaff?userId=${userId}`);
    if (response.data.states === 200) {
      return response.data.data.name || '未知护工';
    } else {
      return '未知护工';
    }
  } catch (error) {
    return '未知护工';
  }
};

const handleTimeSearch = () => {
  if (selectedCustomer.value) {
    loadNursingRecords(selectedCustomer.value.customerId);
  }
};
const resetTimeSearch = () => {
  searchTime.value = null;
  if (selectedCustomer.value) {
    loadNursingRecords(selectedCustomer.value.customerId);
  }
};

function formatDateWithTime(date) {
  if (!date) return '';
  const d = new Date(date);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const minutes = String(d.getMinutes()).padStart(2, '0');
  const seconds = String(d.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

onMounted(() => {
  loadCustomerData();
  loadLevelOptions();
});
</script>

<style scoped>
.customer-level-main {
  display: flex;
  height: 82.5vh;
  background: #f7faff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.04);
  overflow: hidden;
}
.customer-list-panel {
  width: 320px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  padding: 24px 0 0 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.customer-search-bar {
  width: 100%;
  display: flex;
  justify-content: center;
  margin-bottom: 6px;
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
.customer-pagination {
  margin-top: auto;
  padding-bottom: 24px;
}
.project-config-panel {
  flex: 1;
  padding: 10px 10px;
  overflow-y: auto;
  overflow-x: auto;
  background: #f7faff;
}
.empty-tip {
  color: #aaa;
  font-size: 18px;
  text-align: center;
  margin-top: 120px;
}
.record-search-bar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-bottom: 10px;
  gap: 10px;
}
.record-search-bar .el-date-picker,
.record-search-bar .el-input,
.record-search-bar .search-btn,
.record-search-bar .reset-btn {
  height: 38px !important;
  border-radius: 20px !important;
  font-size: 15px;
}
.record-search-bar .search-btn {
  background: #1976d2;
  color: #fff;
  border: none;
}
.record-search-bar .search-btn:hover {
  background: #409eff;
}
.record-search-bar .reset-btn {
  background: #f5f5f5;
  color: #333;
  border: none;
}
:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
  font-size: 16px;
  width: 100%;
  min-width: 0;
}
:deep(.el-table th) {
  background: #eaf6ff !important;
  color: #1976d2 !important;
  font-weight: bold;
  font-size: 16px;
  border-bottom: 1.5px solid #eaf6ff !important;
  padding: 14px 0 14px 12px;
  text-align: left !important;
}
:deep(.el-table thead th:first-child) {
  border-top-left-radius: 12px;
}
:deep(.el-table thead th:last-child) {
  border-top-right-radius: 12px;
}
:deep(.el-table td) {
  background: #fff !important;
  font-size: 15px;
  border-bottom: 1px solid #f4f8ff !important;
  padding: 14px 0 14px 12px;
  text-align: left !important;
}
:deep(.el-table__body tr:nth-child(2n)) td {
  background: #f8fafc !important;
}
:deep(.el-table__body tr:last-child td) {
  border-bottom: none !important;
}
:deep(.el-table__body tr) {
  transition: background 0.2s;
}
:deep(.el-table__body tr:hover td) {
  background: #eaf6ff !important;
}
</style>
