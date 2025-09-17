<template>
  <div class="nursing-project-container">
    <!-- 返回按钮和搜索框 -->
    <div class="header">
      <el-button type="warning" @click="goBack()" style="height: 35px; margin-right: 40px;">
        <el-icon style="margin-right: 8px;"><Back /></el-icon>返回
      </el-button>
      
      <div class="search-box">
        <el-input
          v-model="searchForm.projectName"
          placeholder="按照护理项目名称查询"
          clearable
          style="width: 280px; height: 35px; font-size: 14px; margin-right: 20px;"
        />
        <el-button type="primary" @click="handleSearch" style="height: 35px;">
          <el-icon style="margin-right: 8px"><Search /></el-icon>搜索
        </el-button>
        <el-button @click="handleReset" style="height: 35px;">
          <el-icon style="margin-right: 8px"><RefreshRight /></el-icon>重置
        </el-button>
      </div>
    </div>

<!-- 护理项目表格 -->
<div class="table-container">
  <el-table
    :data="tableData"
    style="width: 100%"
    :row-class-name="tableRowClassName"
  >
    <el-table-column label="序号" prop="id" />
    <el-table-column label="客户姓名" prop="name" />
    <el-table-column label="护理级别" prop="levelName"/>
    <el-table-column label="编号" prop="number" />
    <el-table-column label="名称" prop="projectName" />
    <el-table-column label="项目描述" prop="projectInfo" />
    <el-table-column label="单价" prop="money" />
    <el-table-column label="周期（天数）" prop="cycle" />
    <el-table-column label="频次" prop="num" />
    <el-table-column label="剩余数量" prop="remaining" />
    <el-table-column label="购买时间" prop="buyTime" />
    <el-table-column label="项目到期时间" prop="deadline" />
    <el-table-column label="状态" prop="status">
      <template #default="scope">
        <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
          {{ scope.row.status === 1 ? '正常' : '到期' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="150">
      <template #default="scope">
        <el-button
          size="small"
          type="primary"
          @click="fillCareForm(scope.row)"
          :disabled="scope.row.remaining <= 0"
          :type="scope.row.remaining > 0 ? 'primary' : 'info'"
        >
          <el-icon style="margin-right: 5px;"><Plus /></el-icon>填写护理单
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[4, 5, 6, 7]"
        :small="small"
        :disabled="disabled"
        :background="background"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 填写护理单对话框 -->
    <el-dialog v-model="careDialogVisible" title="填写护理单" width="40%">
      <el-form :model="careForm" ref="careFormRef" label-width="120px">
        <el-form-item label="客户姓名">
          <el-input v-model="careForm.name" disabled></el-input>
        </el-form-item>
        <el-form-item label="护理项目编号">
          <el-input v-model="careForm.number" disabled></el-input>
        </el-form-item>
        <el-form-item label="护理项目名称">
          <el-input v-model="careForm.projectName" disabled></el-input>
        </el-form-item>
        <el-form-item label="护理日期">
          <el-date-picker
            v-model="careForm.time"
            type="datetime"
            placeholder="选择日期和时间"
            format="YYYY/MM/DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="护理内容">
          <el-input type="textarea" v-model="careForm.info" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="护理人员">
          <el-input v-model="careForm.careStaff" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="careDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCareForm">提交护理单</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from 'axios';
import { Search, Plus, Back, RefreshRight } from '@element-plus/icons-vue';

const currentPage = ref(1);
const pageSize = ref(4);
const total = ref(0);

// 返回按钮功能
const router = useRouter();
const goBack = () => {
  router.push('/nursing/service');
};

// 搜索框功能
const searchForm = ref({
  projectName: ''
});

const route = useRoute();
const customerId = ref(route.query.customerId);

// 表格数据
const tableData = ref([]);

// 表格行样式
const tableRowClassName = ({ row }) => {
  if (row.remaining > 0) {
    return 'enabled-row';
  } else if (row.remaining <= 0) {
    return 'disabled-row';
  }
  return '';
};

// 填写护理单对话框
const careDialogVisible = ref(false);
const careForm = reactive({
  name: '',
  number: '',
  projectName: '',
  time: '',
  info: '',
  careStaff: ''
});

const careFormRef = ref(null);

// 加载客户购买项目数据
const loadCustomerProjects = async () => {
  try {
    const params = {
      current: currentPage.value,
      pageSize: pageSize.value,
      customerId: customerId.value,
      projectName: searchForm.value.projectName
    };
    const response = await axios.get('/customerproject/projects', { params });
    if (response.data.states === 200) {
      const projects = response.data.data;
      // 获取每个项目的客户姓名和护理级别名称
      for (const project of projects) {
        project.name = await getCustomerNameById(project.customerId);
        project.levelName = await getLevelNameById(project.levelId);
        await getNursingById(project.projectId);
        project.projectName = nursing.value.projectName;
        project.projectInfo = nursing.value.projectInfo;
        project.money = nursing.value.money;
        project.cycle = nursing.value.cycle;
        project.number = nursing.value.number;
        project.num = nursing.value.num;
        // 格式化日期时间
        project.buyTime = formatDateWithTime(new Date(project.buyTime));
      }
      tableData.value = projects;
      total.value = response.data.total;
    } else {
      ElMessage.error('获取数据失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取数据失败: ' + error.message);
  }
};
loadCustomerProjects();

// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCustomerProjects();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerProjects();
};

// 搜索框重置
const handleSearch = () => {
  currentPage.value = 1;
  loadCustomerProjects();
};

const handleReset = () => {
  searchForm.value.projectName = '';
  currentPage.value = 1;
  loadCustomerProjects();
};

const nursing = ref([]);

// 根据 customerId 从后端获取客户姓名
const getCustomerNameById = async (customerId) => {
  try {
    const response = await axios.get(`/customer/name?customerId=${customerId}`);
    if (response.data.states === 200) {
      return response.data.data.name;
    } else {
      ElMessage.error('获取客户姓名失败: ' + response.data.msg);
      return '未知客户';
    }
  } catch (error) {
    ElMessage.error('获取客户姓名失败: ' + error.message);
    return '未知客户';
  }
};

// 根据 levelId 从后端获取护理级别名称
const getLevelNameById = async (levelId) => {
  try {
    const response = await axios.get(`/nursinglevel/name?levelId=${levelId}`);
    if (response.data.states === 200) {
      return response.data.data.levelName;
    } else {
      ElMessage.error('获取护理级别名称失败: ' + response.data.msg);
      return '未知级别';
    }
  } catch (error) {
    ElMessage.error('获取护理级别名称失败: ' + error.message);
    return '未知级别';
  }
};

const getNursingById = async (projectId) => {
  try {
    const response = await axios.get(`/nursingproject/name?projectId=${projectId}`);
    if (response.data.states === 200) {
      nursing.value = response.data.data;
    } else {
      ElMessage.error('获取护理项目信息失败: ' + response.data.msg);
      return '未知项目';
    }
  } catch (error) {
    ElMessage.error('获取护理项目信息失败: ' + error.message);
    return '未知项目';
  }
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

// 填写护理单
const fillCareForm = async (row) => {
  careForm.name = row.name;
  careForm.number = row.number;
  careForm.projectName = row.projectName;
  careForm.careDate = formatDateWithTime(new Date());
  careForm.careContent = '';
  
  // 从 localStorage 获取 userId 并调用后端接口获取护工姓名
  const userId = localStorage.getItem('userId');
  if (userId) {
    try {
      const response = await axios.get(`/user/careStaff?userId=${userId}`);
      if (response.data.states === 200) {
        careForm.careStaff = response.data.data.name;
      } else {
        ElMessage.error('获取护工姓名失败: ' + response.data.msg);
        careForm.careStaff = '';
      }
    } catch (error) {
      ElMessage.error('获取护工姓名失败: ' + error.message);
      careForm.careStaff = '';
    }
  } else {
    ElMessage.error('未找到用户 ID');
    careForm.careStaff = '';
  }

  careDialogVisible.value = true;
};

// 提交护理单
const submitCareForm = () => {
  careFormRef.value.validate((valid) => {
    if (valid) {
      // 新增数据对象，用于封装护理记录
      const time = careForm.time ? new Date(careForm.time) : new Date();
      const NursingRecord = {
        customerId: tableData.value.find(item => item.name === careForm.name)?.customerId,
        projectId: tableData.value.find(item => item.number === careForm.number)?.projectId,
        time: time,
        info: careForm.info,
        userId: localStorage.getItem('userId') // 假设 userId 存储在 localStorage 中
      };
      axios.post('/nursingrecord/add', NursingRecord)
        .then(response => {
          if (response.data.states === 200) {
            ElMessage.success('护理单提交成功');
            careDialogVisible.value = false;
            loadCustomerProjects();
          } else {
            ElMessage.error('护理单提交失败: ' + response.data.msg);
          }
        })
        .catch(error => {
          ElMessage.error('护理单提交失败: ' + error.message);
        });
    }
  });
};
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.search-box {
  flex: 1;
  display: flex;
}

/* 表格行样式 */
:deep(.enabled-row) {
  background-color: #f0f9eb; /* 正常状态的背景颜色 */
}

:deep(.disabled-row) {
  background-color: #ffadad; /* 到期状态的背景颜色 */
}

.table-container {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

/* 表格行样式 */
:deep(.el-table th) {
  text-align: center !important;
  background-color: #f5f5f5;
}

:deep(.el-table td) {
  text-align: center !important;
  padding: 8px 0;
}

.pagination-container {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px 0;
  z-index: 100;
  display: flex;
  justify-content: center;
  background-color: #fff;
  border-top: 1px solid #ebeef5;
}
</style>