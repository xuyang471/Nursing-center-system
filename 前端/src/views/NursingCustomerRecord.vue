<template>
  <div class="customer-record-container">
    <!-- 返回按钮和搜索框 -->
    <div class="header">
      <el-button type="warning" @click="goBack()" style="height: 35px; margin-right: 40px;">
        <el-icon style="margin-right: 8px;"><Back /></el-icon>返回
      </el-button>
      
      <div class="search-box">
        <!-- 修改后 -->
  <el-date-picker
    v-model="searchForm.startDate"
    type="datetime"
    placeholder="选择开始日期时间"
    format="YYYY-MM-DD HH:mm:ss"
    value-format="YYYY-MM-DD HH:mm:ss" 
    style="width: 200px; height: 35px; margin-right: 10px;"
  ></el-date-picker>
        <el-button type="primary" @click="handleSearch" style="height: 35px;">
          <el-icon style="margin-right: 8px"><Search /></el-icon>搜索
        </el-button>
        <el-button @click="handleReset" style="height: 35px;">
          <el-icon style="margin-right: 8px"><RefreshRight /></el-icon>重置
        </el-button>
      </div>
    </div>

    <!-- 护理记录表格 -->
    <div class="table-container">
      <el-table
        :data="tableData"
        style="width: 100%"
        :row-class-name="tableRowClassName"
      >
        <el-table-column label="序号" prop="id" />
        <el-table-column label="姓名" prop="name" />
        <el-table-column label="项目名称" prop="projectName" />
        <el-table-column label="护理内容" prop="info" />
        <el-table-column label="时间" prop="time" />
        <el-table-column label="护理次数" prop="number" />
        <el-table-column label="护工姓名" prop="careStaff" />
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
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from 'axios';
import { Search, Back, RefreshRight } from '@element-plus/icons-vue';

const currentPage = ref(1);
const pageSize = ref(4);
const total = ref(0);

// 返回按钮功能
const router = useRouter();
const goBack = () => {
  router.push('/nursing/service');
};

// 搜索
const searchForm = ref({
  startDate: null // 确保初始值是 null 或者合理的默认值
});

const route = useRoute();
const customerId = ref(route.query.customerId);
const userId = ref(route.query.userId);
// 表格数据
const tableData = ref([]);

// 表格行样式
const tableRowClassName = ({ row }) => {
  return '';
};
// 添加日期格式化函数
// 将日期时间格式化为 ISO 字符串
const formatDateToISO = (date) => {
  if (!date) return null;
  const formattedDate = new Date(date);
  return formattedDate.toISOString(); // 返回完整的 ISO 字符串
};
// 加载护理记录数据
const loadCareRecords = async () => {
  try {
    const params = {
      current: currentPage.value,
      pageSize: pageSize.value,
      customerId: customerId.value,
      userId: userId.value,
      // 直接使用格式化后的字符串值
      startTime: searchForm.value.startDate
    };
    console.log('传递给后端的参数:', params); // 调试信息
    const response = await axios.get('/nursingrecord/page', { params });
    if (response.data.states) {
      const data = response.data.data;
      // 获取每个记录的客户姓名、护理级别名称和项目信息
      const enhancedData = await Promise.all(data.map(async (item) => {
        const customerName = await getCustomerNameById(item.customerId);
        const careStaffName = await getCareStaffNameById(item.userId);
        const projectInfo = await getProjectInfoById(item.projectId);
        
        return {
          id: item.id,
          name: customerName,
          projectName: projectInfo.projectName,
          time: formatDateWithTime(new Date(item.time)),
          number: item.number,
          careStaff: careStaffName,
          projectName: projectInfo.projectName,
          money: projectInfo.money,
          cycle: projectInfo.cycle,
          num: projectInfo.num,
          info:item.info
        };
      }));
      
      tableData.value = enhancedData;
      total.value = response.data.total;
    } else {
      ElMessage.error('获取护理记录失败: ' + response.data.msg);
      tableData.value = [];
      total.value = 0;
    }
  } catch (error) {
    ElMessage.error('获取护理记录失败: ' + error.message);
    tableData.value = [];
    total.value = 0;
  }
};
loadCareRecords();
// 根据 customerId 从后端获取客户姓名
const getCustomerNameById = async (customerId) => {
  try {
    const response = await axios.get(`/customer/name?customerId=${customerId}`);
    if (response.data.states === 200) {
      return response.data.data.name || '未知客户';
    } else {
      ElMessage.error('获取客户姓名失败: ' + response.data.msg);
      return '未知客户';
    }
  } catch (error) {
    ElMessage.error('获取客户姓名失败: ' + error.message);
    return '未知客户';
  }
};


// 根据 userId 从后端获取护工姓名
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

// 根据 projectId 从后端获取项目信息
const getProjectInfoById = async (projectId) => {
  try {
    const response = await axios.get(`/nursingproject/name?projectId=${projectId}`);
    if (response.data.states === 200) {
      return {
        projectName: response.data.data.projectName || '未知项目',
        projectInfo: response.data.data.projectInfo || '无',
        money: response.data.data.money || 0,
        cycle: response.data.data.cycle || '未知周期',
        num: response.data.data.num || 0
      };
    } else {
      ElMessage.error('获取项目信息失败: ' + response.data.msg);
      return {
        projectName: '未知项目',
        projectInfo: '无',
        money: 0,
        cycle: '未知周期',
        num: 0
      };
    }
  } catch (error) {
    ElMessage.error('获取项目信息失败: ' + error.message);
    return {
      projectName: '未知项目',
      projectInfo: '无',
      money: 0,
      cycle: '未知周期',
      num: 0
    };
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
// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCareRecords();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCareRecords();
};

// 搜索框重置
const handleSearch = () => {
  currentPage.value = 1;
  loadCareRecords();
};

const handleReset = () => {
  searchForm.value.startDate = null;
  currentPage.value = 1;
  loadCareRecords();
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

.table-container {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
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
:deep(.el-table th) {
  text-align: center !important;
  background-color: #f5f5f5;
}

:deep(.el-table td) {
  text-align: center !important;
  padding: 8px 0;
}
</style>