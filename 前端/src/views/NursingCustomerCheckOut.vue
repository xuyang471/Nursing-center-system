<template>
  <div style="display: flex; justify-content: flex-start;">
    <el-button type="warning" @click="goBack()" style="height: 35px; margin-bottom: 10px;margin-right: 40px;">
      <el-icon style="margin-right: 8px;"><Back /></el-icon>返回
    </el-button>

    <el-date-picker
        v-model="searchForm.startDate"
        type="datetime"
        placeholder="选择开始日期时间"
        format="YYYY-MM-DD HH:mm:ss"
        value-format="YYYY-MM-DD HH:mm:ss" 
        style="width: 200px; height: 35px; margin-right: 30px;"
      ></el-date-picker>
    <el-button type="primary" @click="searchData" style="margin-right: 10px;">搜索</el-button>
    <el-button @click="resetSearch">重置</el-button>

    <!-- 申请退住按钮 -->
  <el-button type="success" @click="openCheckoutDialog" style="height: 35px; margin-bottom: 10px; margin-left: 40px;">
    <el-icon style="margin-right: 8px;"><Plus /></el-icon>申请退住
  </el-button>
  </div>

  <!-- 申请退住弹窗 -->
  <el-dialog v-model="checkoutDialogVisible" title="申请退住">
    <el-form :model="checkoutForm" :rules="checkoutRules" ref="checkoutFormRef">
      <el-form-item label="客户姓名" prop="name" :label-width="'120px'">
        <el-input v-model="checkoutForm.name" disabled></el-input>
      </el-form-item>
      <el-form-item label="护工姓名" prop="caregiverName" :label-width="'120px'">
        <el-input v-model="checkoutForm.caregiverName" disabled></el-input>
      </el-form-item>
      <el-form-item label="退住类型" prop="checkoutType" :label-width="'120px'">
        <el-select v-model="checkoutForm.checkoutType" placeholder="请选择退住类型">
          <el-option label="正常退住" :value="0"></el-option>
          <el-option label="死亡退住" :value="1"></el-option>
          <el-option label="保留床位退住" :value="2"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="退住原因" prop="checkoutReason" :label-width="'120px'">
        <el-input
          v-model="checkoutForm.checkoutReason"
          type="textarea"
          :rows="4"
          maxlength="100"
          show-word-limit
          placeholder="请输入退住原因（最多100字）"
        ></el-input>
      </el-form-item>
      <el-form-item label="退住时间" prop="checkoutTime" :label-width="'120px'">
        <el-date-picker
          v-model="checkoutForm.checkoutTime"
          type="datetime"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="请选择退住时间"
        ></el-date-picker>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="checkoutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCheckoutForm">提交</el-button>
      </span>
    </template>
  </el-dialog>
  <div class="table-container">
    <el-table
      :data="tableData"
      style="width: 100%"
      :row-class-name="tableRowClassName"
    >
      <el-table-column label="序号" prop="checkoutId" />
      <el-table-column label="客户姓名" prop="name" />
     <el-table-column label="退住类型" prop="checkoutType">
  <template #default="scope">
    {{ scope.row.checkoutType === 0 ? '正常退住' : scope.row.checkoutType === 1 ? '死亡退住' : '保留床位退住' }}
  </template>
</el-table-column>
      <el-table-column label="退住原因" prop="checkoutReason" />
      <el-table-column label="退住时间" prop="checkoutTime">
        <template #default="scope">
          {{ formatDateWithTime(scope.row.checkoutTime) }}
        </template>
      </el-table-column>
<el-table-column label="审核时间" prop="checkTime">
  <template #default="scope">
    {{ scope.row.checkTime ===null? '-':formatDateWithTime(scope.row.checkTime) }}
  </template>
</el-table-column>
      <el-table-column label="审核备注" prop="checkReason" />
      <el-table-column label="状态" prop="status">
        <template #default="scope">
          <span :class="getStatusClass(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 0"
            size="small"
            type="danger"
            @click="showRevokeConfirm(scope.row)"
          >
            <el-icon style="margin-right: 5px"><Close /></el-icon>撤销
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="pagination-container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[5, 6, 7, 8]"
      :small="small"
      :disabled="disabled"
      :background="background"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Close } from '@element-plus/icons-vue';
import { useRouter, useRoute } from 'vue-router';
import { sendMessage } from '@/api/message'; // 确保引入 sendMessage 方法
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);
const route = useRoute();
const router = useRouter();
const customerId = ref(route.query.customerId);
const userId=localStorage.getItem('userId');

const goBack = () => {
  router.push('/nursing/request');
};

// 获取状态文本
const getStatusText = (status) => {
  return status === 1 ? '审核通过' : status === 2 ? '审核不通过' : '已提交';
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

const searchForm = ref({
  startDate: null
});

const searchData = () => {
  loadCheckoutData();
};

const resetSearch = () => {
  searchForm.value.startDate = null;
  loadCheckoutData();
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

// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCheckoutData();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCheckoutData();
};

// 加载退住数据
const loadCheckoutData = async () => {
  tableData.value = [];
  try {
    const response = await axios.get('/checkout/customerpage', {
      params: {
        current: currentPage.value,
        pageSize: pageSize.value,
        customerId: customerId.value,
        userId: localStorage.getItem('userId'),
        startTime: searchForm.value.startDate
      }
    });

    if (response.data.states === 200) {
      const data = response.data.data;
      // 获取每个客户的姓名
      const customerNames = await Promise.all(
        data.map(async (item) => {
          return getCustomerNameById(item.customerId);
        })
      );

      // 更新表格数据，包含客户姓名
      tableData.value = data.map((item, index) => ({
        ...item,
        name: customerNames[index],
        checkoutTime: formatDateWithTime(new Date(item.checkoutTime)),
        
      }));
      tableData.value = tableData.value.reverse();

      total.value = response.data.total;
    }
  } catch (error) {
    console.error('获取数据时发生错误:', error);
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

// 申请退住相关
const checkoutDialogVisible = ref(false);
const checkoutForm = ref({
  name: '', // 客户姓名
  caregiverName: '', // 护工姓名
  checkoutType: null, // 退住类型
  checkoutReason: '', // 退住原因
  checkoutTime: '' // 退住时间
});
const checkoutRules = ref({
  checkoutType: [
    { required: true, message: '请选择退住类型', trigger: 'change' }
  ],
  checkoutReason: [
    { required: true, message: '请输入退住原因', trigger: 'blur' }
  ],
  checkoutTime: [
    { required: true, message: '请选择退住时间', trigger: 'change' }
  ]
});

const openCheckoutDialog = async () => {
  // 获取客户姓名和护工姓名
  checkoutForm.value.name = await getCustomerNameById(customerId.value);
  checkoutForm.value.caregiverName = await getCareStaffNameById(localStorage.getItem('userId'));
  checkoutDialogVisible.value = true;
};

const submitCheckoutForm = () => {
  axios.post('/checkout/add', {
    customerId: customerId.value,
    userId: localStorage.getItem('userId'),
    checkoutType: checkoutForm.value.checkoutType,
    checkoutReason: checkoutForm.value.checkoutReason,
    checkoutTime: new Date(checkoutForm.value.checkoutTime).toISOString(),
    status: 0 // 初始状态为已提交
  }).then(response => {
    if (response.data.states === 200) {
      // 发送消息给管理员
      const message = {
        send: localStorage.getItem('userId'), // 当前登录用户ID
        receive: 1, // 管理员ID
        content: `${checkoutForm.value.name} 提交了退住申请，请及时查看`
      };
      sendMessage(message).then(response => {
        if (response.data.states === 200) {
          console.log('消息发送成功');
        } else {
          console.error('消息发送失败:', response.data.msg);
        }
      }).catch(error => {
        console.error('消息发送失败:', error.message);
      });

      ElMessage.success('申请成功');
      checkoutDialogVisible.value = false;
      loadCheckoutData(); // 刷新数据

      // 重置表单内容
      checkoutForm.value.checkoutType = null;
      checkoutForm.value.checkoutReason = '';
      checkoutForm.value.checkoutTime = '';
    } else {
      ElMessage.error('申请失败: ' + response.data.msg);
    }
  }).catch(error => {
    ElMessage.error('申请失败: ' + error.message);
  });
};

// 显示确认撤销弹框
const showRevokeConfirm = (row) => {
  ElMessageBox.confirm(
    '确定要撤销该退住申请吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用撤销接口
    axios.post(`/checkout/delete?checkoutId=${row.checkoutId}`)
      .then(response => {
        if (response.data.states === 200) {
          ElMessage.success('撤销成功');
          loadCheckoutData(); // 刷新数据
        } else {
          ElMessage.error('撤销失败: ' + response.data.msg);
        }
      })
      .catch(error => {
        ElMessage.error('撤销失败: ' + error.message);
      });
  }).catch(() => {
    ElMessage.info('已取消撤销操作');
  });
};

// 日期时间格式化函数，包含时分秒
const formatDateWithTime = (date) => {
  if (!(date instanceof Date)) {
    // 尝试将输入转换为 Date 对象
    if (typeof date === 'string') {
      date = new Date(date);
    } else if (typeof date === 'number') {
      date = new Date(date);
    } else {
      return '-'; // 如果无法转换为 Date 对象，则返回 '-'
    }
  }
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

// 页面加载时初始化数据
onMounted(() => {
  loadCheckoutData();
});
</script>

<style scoped>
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

.table-container {
  margin-bottom: 30px;
}

:deep(.el-table th) {
  text-align: center !important;
  background-color: #f5f5f5;
}

:deep(.el-table td) {
  text-align: center !important;
  padding: 8px 0;
}

/* 表格行样式 */
:deep(.el-table .success-row) {
  background-color: #f0f9eb;
}

:deep(.el-table .error-row) {
  background-color: #fef0f0;
}

:deep(.el-table .default-row) {
  background-color: #f5f5f5;
}

/* 审核状态样式 */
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

/* 撤销按钮样式 */
:deep(.el-button--danger) {
  background-color: #f56c6c;
  border-color: #f56c6c;
}

:deep(.el-button--danger:hover) {
  background-color: #e64340;
  border-color: #e64340;
}
</style>