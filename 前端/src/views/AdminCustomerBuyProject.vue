<template>
  <div class="nursing-project-container">
    <!-- 返回按钮和搜索框 -->
    <div class="header">
      <el-button  type="warning" @click="goBack()" style="height: 35px; margin-right: 40px;">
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
        <el-table-column label="周期护理频次" prop="num" />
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
            <el-button size="small" type="warning" @click="handleRenew(scope.row)">
              <el-icon style="margin-right: 5px;"><refresh /></el-icon>购买续费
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
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import axios from 'axios';
import { Search, Plus, Back, DeleteFilled, Refresh } from '@element-plus/icons-vue';

const currentPage = ref(1);
const pageSize = ref(4);
const total = ref(0);
const nursing=ref([]);

// 返回按钮功能
const router = useRouter();
const goBack = () => {
  router.push('/admin/CustomerService');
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
  if (row.status === 1) {
    return 'enabled-row';
  } else if (row.status === 0) {
    return 'disabled-row';
  }
  return '';
};

// 续费对话框
const renewDialogVisible = ref(false);
const renewForm = reactive({
  name: '',
  projectNumber: '',
  projectName: '',
  money: '',
  remaining: '',
  addQuantity: 1,
  deadline: '',
  cycle:'',
  num:'',
  projectId:''
});

const renewFormRef = ref(null);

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
        project.projectName=nursing.value.projectName
        project.projectInfo=nursing.value.projectInfo
        project.money=nursing.value.money
        project.cycle=nursing.value.cycle
        project.number=nursing.value.number
        project.num=nursing.value.num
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
loadCustomerProjects()

// 分页事件处理
const handleSizeChange = (val) => {

  pageSize.value = val;
  loadCustomerProjects();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerProjects();
};

// 搜索匹配制
const handleSearch = () => {
  currentPage.value = 1;cu
loadCustomerProjects();
};

const handleReset = () => {
  searchForm.value.projectName = '';
  currentPage.value = 1;
loadCustomerProjects();
};

// 续费操作
const handleRenew = async(row) => {
    await getNursingById(row.projectId);
     console.log(nursing.value)

    if (nursing.value.status === 0) {
      ElMessage.info('护理项目已被停用，无法续费');
      return;
    }
  renewForm.name = row.name;
  renewForm.number = row.number;
  renewForm.projectName = row.projectName;
  renewForm.money = row.money + '元/次';
  renewForm.remaining = row.remaining;
  renewForm.addQuantity = 1;
  renewForm.deadline = row.deadline;
  renewForm.customerId = row.customerId; // 确保这一行正确获取 customerId
  renewForm.projectId = row.projectId;  // 确保这一行正确获取 projectId
  renewForm.cycle=row.cycle,
  renewForm.num=row.num
  renewDialogVisible.value = true;
};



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

const getNursingById = async (projectId) => {
  try {
    const response = await axios.get(`/nursingproject/name?projectId=${projectId}`);
    if (response.data.states === 200) {
       nursing.value = response.data.data;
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

const submitRenew = async () => {
  try {
    const response = await axios.post('/customerproject/renew', null, {
      params: {
        customerId: renewForm.customerId,
        projectId: renewForm.projectId,
        originalQuantity: renewForm.remaining,
        additionalQuantity: renewForm.addQuantity*renewForm.cycle*renewForm.num,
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