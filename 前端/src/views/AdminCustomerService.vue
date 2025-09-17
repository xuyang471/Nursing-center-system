<template>
  <div class="customer-level-main">
    <!-- 左侧客户卡片区 -->
    <div class="customer-list-panel">
      <div class="customer-search-bar">
        <el-input
          v-model="searchName"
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
    <!-- 右侧服务项目表格区 -->
    <div class="project-config-panel">
      <div v-if="selectedCustomer && selectedCustomer.levelId">
        <div class="header project-search-bar">
          <el-input
            v-model="searchForm.projectName"
            placeholder="按照护理项目名称查询"
            clearable
            class="search-input"
            @keyup.enter.native="handleProjectSearch"
          />
          <el-button type="primary" class="search-btn" @click="handleProjectSearch">
            <el-icon style="margin-right: 8px"><Search /></el-icon>搜索
          </el-button>
          <el-button class="reset-btn" @click="handleProjectReset">
            <el-icon style="margin-right: 8px"><RefreshRight /></el-icon>重置
          </el-button>
        </div>
        <div class="project-table-scroll">
          <el-table
            :data="projectTableData"
            style="width: 100%; margin-bottom: 16px; border-radius: 14px; overflow: hidden;"
            stripe
            highlight-current-row
            class="custom-table"
          >
            <el-table-column label="编号" prop="number">
              <template #default="scope">
                <el-icon style="color:#1976d2;margin-right:4px"><Document /></el-icon>{{ scope.row.number }}
              </template>
            </el-table-column>
            <el-table-column label="名称" prop="projectName">
              <template #default="scope">
                <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
              </template>
            </el-table-column>
            <el-table-column label="单价" prop="money">
              <template #default="scope">
                <el-icon style="color:#ff9800;margin-right:4px"><Coin /></el-icon>{{ scope.row.money }}
              </template>
            </el-table-column>
            <el-table-column label="周期" prop="cycle">
              <template #default="scope">
                <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.cycle }}
              </template>
            </el-table-column>
            <el-table-column label="周期护理次数" prop="num">
              <template #default="scope">
                <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.num }}
              </template>
            </el-table-column>
            <el-table-column label="剩余数量" prop="remaining">
              <template #default="scope">
                <el-icon style="color:#607d8b;margin-right:4px"><Box /></el-icon>{{ scope.row.remaining }}
              </template>
            </el-table-column>
            <el-table-column label="购买时间" prop="buyTime">
              <template #default="scope">
                <el-icon style="color:#3f51b5;margin-right:4px"><Calendar /></el-icon>{{ scope.row.buyTime }}
              </template>
            </el-table-column>
            <el-table-column label="项目到期时间" prop="deadline">
              <template #default="scope">
                <el-icon style="color:#009688;margin-right:4px"><Calendar /></el-icon>{{ scope.row.deadline }}
              </template>
            </el-table-column>
            <el-table-column label="状态" prop="status">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'" class="status-tag">
                  <el-icon style="margin-right:2px"><Select /></el-icon>{{ scope.row.status === 1 ? '正常' : '到期' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button size="small" type="warning" class="renew-btn" @click="handleRenew(scope.row)">
                  <el-icon style="margin-right: 5px;"><Refresh /></el-icon>购买续费
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <!-- 续费对话框 -->
        <el-dialog v-model="renewDialogVisible" title="护理项目续费" width="40%">
          <el-form :model="renewForm" ref="renewFormRef" label-width="120px">
            <el-form-item label="客户姓名">
              <el-input v-model="renewForm.name" disabled></el-input>
            </el-form-item>
            <el-form-item label="护理项目编号">
              <el-input v-model="renewForm.number" disabled></el-input>
            </el-form-item>
            <el-form-item label="护理项目名称">
              <el-input v-model="renewForm.projectName" disabled></el-input>
            </el-form-item>
            <el-form-item label="价格">
              <el-input v-model="renewForm.money" disabled></el-input>
            </el-form-item>
            <el-form-item label="周期（天数）">
              <el-input v-model="renewForm.cycle" disabled></el-input>
            </el-form-item>
            <el-form-item label="周期护理频次">
              <el-input v-model="renewForm.num" disabled></el-input>
            </el-form-item>
            <el-form-item label="剩余数量">
              <el-input v-model="renewForm.remaining" disabled></el-input>
            </el-form-item>
            <el-form-item label="继续购买套数">
              <el-input-number v-model="renewForm.addQuantity" :min="1"></el-input-number>
            </el-form-item>
            <el-form-item label="服务到期日期">
              <el-date-picker
                v-model="renewForm.deadline"
                type="date"
                placeholder="选择日期"
                format="YYYY/MM/DD"
                value-format="YYYY-MM-DD"
              ></el-date-picker>
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="renewDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitRenew">确定续费</el-button>
            </span>
          </template>
        </el-dialog>
      </div>
      <div v-else-if="selectedCustomer && !selectedCustomer.levelId" class="empty-tip yellow-tip">
        <el-alert
          title="当前客户暂未设置护理级别，请先去设置护理级别。"
          type="warning"
          show-icon
          style="margin-bottom: 18px; background: #fffbe6; color: #faad14; border: 1px solid #ffe58f; border-radius: 10px;"
        />
        <el-button type="warning" style="margin-top: 18px; color: #fff; background: #faad14; border-radius: 20px; font-weight: bold;" @click="$router.push('/admin/CustomerLevel')">去设置护理级别</el-button>
      </div>
      <div v-else class="empty-tip">请选择左侧客户进行服务项目管理</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { Search, RefreshRight, Refresh, Document, Collection, Coin, Timer, Finished, Box, Calendar, Select, Phone, Medal } from '@element-plus/icons-vue';

const baseUrl = 'http://localhost:9000';
const defaultAvatar = '';
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);
const selectedCustomer = ref(null);
const searchName = ref('');

// 右侧服务项目表格相关
const projectTableData = ref([]);
const projectCurrentPage = ref(1);
const projectPageSize = ref(4);
const projectTotal = ref(0);
const searchForm = ref({ projectName: '' });

// 续费弹窗
const renewDialogVisible = ref(false);
const renewForm = reactive({
  name: '',
  number: '',
  projectName: '',
  money: '',
  remaining: '',
  addQuantity: 1,
  deadline: '',
  cycle: '',
  num: '',
  customerId: '',
  projectId: ''
});
const renewFormRef = ref(null);

// 新增护理级别和护理项目缓存
const levelOptions = ref([]);
const projectCache = ref({});

// 获取护理级别名称
const getLevelName = (levelId) => {
  if (!levelId) return '未设置';
  const level = levelOptions.value.find(l => l.levelId === levelId);
  return level ? level.levelName : '未知';
};

// 加载护理级别选项
const loadLevelOptions = () => {
  axios.get('/nursinglevel/search', { params: { status: 1 } })
    .then(response => {
      if (response.data.states === 200) {
        levelOptions.value = response.data.data;
      }
    });
};

// 获取护理项目信息（带缓存）
const getProjectInfo = async (projectId) => {
  if (projectCache.value[projectId]) return projectCache.value[projectId];
  const res = await axios.get(`/nursingproject/name?projectId=${projectId}`);
  if (res.data.states === 200) {
    projectCache.value[projectId] = res.data.data;
    return res.data.data;
  }
  return {};
};

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
};

// 加载客户服务项目（带护理项目信息）
const loadCustomerProjects = async () => {
  if (!selectedCustomer.value) return;
  const res = await axios.get('/customerproject/projects', {
    params: {
      current: projectCurrentPage.value,
      pageSize: projectPageSize.value,
      customerId: selectedCustomer.value.customerId,
      projectName: searchForm.value.projectName
    }
  });
  if (res.data.states === 200) {
    const arr = res.data.data;
    // 并发查项目信息
    const projectInfos = await Promise.all(arr.map(row => getProjectInfo(row.projectId)));
    projectTableData.value = arr.map((row, idx) => {
      const pj = projectInfos[idx] || {};
      return {
        ...row,
        number: pj.number,
        projectName: pj.projectName,
        money: pj.money,
        cycle: pj.cycle,
        num: pj.num,
        buyTime: formatDate(row.buyTime),
        deadline: row.deadline,
        status: row.status,
        remaining: row.remaining,
        projectId: row.projectId
      };
    });
    projectTotal.value = res.data.total;
  } else {
    projectTableData.value = [];
    projectTotal.value = 0;
  }
};

// 选中客户
const selectCustomer = (item) => {
  selectedCustomer.value = item;
  projectCurrentPage.value = 1;
  searchForm.value.projectName = '';
  loadCustomerProjects();
};

// 加载客户列表
const loadCustomerData = () => {
  axios.get('/customer/type', {
    params: {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchName.value
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      tableData.value = [...response.data.data].reverse();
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

// 分页事件
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCustomerData();
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerData();
};
const handleProjectSizeChange = (val) => {
  projectPageSize.value = val;
  loadCustomerProjects();
};
const handleProjectCurrentChange = (val) => {
  projectCurrentPage.value = val;
  loadCustomerProjects();
};

// 搜索
const handleSearch = () => {
  currentPage.value = 1;
  loadCustomerData();
};
const handleProjectSearch = () => {
  projectCurrentPage.value = 1;
  loadCustomerProjects();
};
const handleProjectReset = () => {
  searchForm.value.projectName = '';
  projectCurrentPage.value = 1;
  loadCustomerProjects();
};

// 续费操作
const handleRenew = async (row) => {
  const pj = await getProjectInfo(row.projectId);
  if (!pj || pj.status === 0) {
    ElMessage.info('护理项目已被停用，无法续费');
    return;
  }
  renewForm.name = selectedCustomer.value.name;
  renewForm.number = pj.number;
  renewForm.projectName = pj.projectName;
  renewForm.money = pj.money;
  renewForm.remaining = row.remaining;
  renewForm.addQuantity = 1;
  renewForm.deadline = row.deadline;
  renewForm.customerId = selectedCustomer.value.customerId;
  renewForm.projectId = row.projectId;
  renewForm.cycle = pj.cycle;
  renewForm.num = pj.num;
  renewDialogVisible.value = true;
};

const submitRenew = async () => {
  try {
    const response = await axios.post('/customerproject/renew', null, {
      params: {
        customerId: renewForm.customerId,
        projectId: renewForm.projectId,
        originalQuantity: renewForm.remaining,
        additionalQuantity: renewForm.addQuantity *  renewForm.num,
        deadline: renewForm.deadline
      }
    });
    if (response.data.states === 200) {
      ElMessage.success('续费成功');
      renewDialogVisible.value = false;
      loadCustomerProjects();
    } else {
      ElMessage.error('续费失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('续费失败: ' + error.message);
  }
};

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
.yellow-tip {
  color: #faad14 !important;
  background: #fffbe6 !important;
  border: 1px solid #ffe58f !important;
  border-radius: 10px !important;
  padding: 32px 40px;
  margin-top: 32px;
  text-align: center;
}
:deep(.el-table th), :deep(.el-table td) {
  text-align: center !important;
  vertical-align: middle !important;
}
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
.project-search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
}
.search-input {
  border-radius: 18px;
  margin-right: 12px;
  width: 260px;
}
.search-btn, .reset-btn {
  border-radius: 18px;
  font-weight: bold;
  margin-right: 8px;
}
.search-btn {
  background: linear-gradient(90deg, #4a90e2 0%, #6bb6ff 100%);
  color: #fff;
  border: none;
}
.reset-btn {
  background: #f5f5f5;
  color: #1976d2;
  border: none;
}
.custom-table {
  border-radius: 14px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(74,144,226,0.08);
}
:deep(.el-table th) {
  background: #eaf6ff !important;
  color: #1976d2;
  font-weight: bold;
  font-size: 16px;
}
:deep(.el-table tr) {
  transition: background 0.2s;
}
:deep(.el-table__row:hover) {
  background: #f0f7ff !important;
}
.status-tag {
  border-radius: 10px !important;
  font-size: 14px;
  padding: 2px 12px;
}
.renew-btn {
  border-radius: 16px;
  background: linear-gradient(90deg, #ff9800 0%, #ffc107 100%);
  color: #fff;
  font-weight: bold;
  border: none;
}
.project-table-scroll {
  max-height: 520px;
  overflow-y: auto;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(74,144,226,0.08);
  margin-bottom: 16px;
}
</style>