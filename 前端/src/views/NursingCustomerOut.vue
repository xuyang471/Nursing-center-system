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
<el-button type="success" @click="openOutingDialog" style="height: 35px; margin-bottom: 10px;margin-left: 40px;">
      <el-icon style="margin-right: 8px;"><Plus /></el-icon>申请外出
    </el-button>
  </div>
<div class="table-container">
    <el-table
      :data="tableData"
      style="width: 100%"
      :row-class-name="tableRowClassName"
    >
      <el-table-column label="序号" prop="outId" />
      <el-table-column label="客户姓名" prop="name" />
      <el-table-column label="外出事由" prop="outReason" />
      <el-table-column label="外出时间" prop="outTime" />
      <el-table-column label="预计回院时间" prop="planTime" />
<el-table-column label="实际回院时间" prop="inTime">
        <template #default="scope">
          <el-date-picker
            v-if="scope.row.status === 1 && !scope.row.inTime"
            v-model="scope.row.tempInTime"
            type="datetime"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="实际回院时间"
            :picker-options="{
              onConfirm: () => handleConfirm(scope.row)
            }"
            @change="handleConfirm(scope.row)"
            style="width: 100%"
          />
          <span v-else>
            {{ scope.row.inTime ? formatDateTime(new Date(scope.row.inTime)) : '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="陪同人" prop="people" />
      <el-table-column label="与老人关系" prop="relationship" />
      <el-table-column label="联系电话" prop="tel" />
      <el-table-column label="审批时间" prop="checkTime">
        <template #default="scope">
          {{ scope.row.checkTime ? formatDateWithTime(new Date(scope.row.checkTime)) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="审批原因" prop="checkReason" />
      <el-table-column label="审批状态" prop="status">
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
            @click="revokeOuting(scope.row)"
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

   <!-- 申请外出弹窗 -->
  <el-dialog v-model="outingDialogVisible" title="申请外出">
    <el-form :model="outingForm" :rules="outingRules" ref="outingFormRef">
      <el-form-item label="客户姓名" prop="name" :label-width="'120px'">
        <el-input v-model="outingForm.name" disabled></el-input>
      </el-form-item>
      <el-form-item label="护工姓名" prop="caregiverName" :label-width="'120px'">
        <el-input v-model="outingForm.caregiverName" disabled></el-input>
      </el-form-item>
      <el-form-item label="外出事由" prop="outReason" :label-width="'120px'">
        <el-input
          v-model="outingForm.outReason"
          type="textarea"
          :rows="3"
          maxlength="100"
          show-word-limit
          placeholder="请输入外出事由（最多100字）"
        ></el-input>
      </el-form-item>
      <el-form-item label="外出时间" prop="outTime" :label-width="'120px'">
        <el-date-picker
          v-model="outingForm.outTime"
          type="datetime"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="请选择外出时间"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="预计回院时间" prop="planTime" :label-width="'120px'">
        <el-date-picker
          v-model="outingForm.planTime"
          type="datetime"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="请选择预计回院时间"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="陪同人" prop="people" :label-width="'120px'">
        <el-input v-model="outingForm.people" placeholder="请输入陪同人姓名"></el-input>
      </el-form-item>
      <el-form-item label="与老人关系" prop="relationship" :label-width="'120px'">
        <el-select v-model="outingForm.relationship" placeholder="请选择与老人关系">
          <el-option label="儿子" :value="0"></el-option>
          <el-option label="女儿" :value="1"></el-option>
          <el-option label="其他" :value="2"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="联系电话" prop="tel" :label-width="'120px'">
        <el-input v-model="outingForm.tel" placeholder="请输入联系电话"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="outingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOutingForm">提交</el-button>
      </span>
    </template>
  </el-dialog>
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

const goBack = () => {
  router.push('/nursing/request');
};

// 获取状态文本
const getStatusText = (status) => {
  return status === 1 ? '审核通过' : status === 2 ? '审核不通过' : '未审批';
};

// 完整日期时间格式化函数
const formatDateTime = (date) => {
  if (!date) return '-';
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

const searchForm = ref({
  startDate: null
});

const searchData = () => {
  loadOutingData();
};

const resetSearch = () => {
  searchForm.value.startDate = null;
  loadOutingData();
};

// 处理确认按钮点击
const handleConfirm = (row) => {
  if (!row.tempInTime) {
    ElMessage.error('请选择实际回院时间');
    return;
  }
  axios.post(`/outrecord/updateInTime?outId=${row.outId}&inTime=${row.tempInTime}`)
    .then(response => {
      if (response.data.states === 200) {
        ElMessage.success('时间更新成功');
        row.inTime = row.tempInTime;
        row.tempInTime = null; // 清空临时时间

        // 发送消息给管理员
        const message = {
          send: localStorage.getItem('userId'), // 当前登录用户ID
          receive: 1, // 管理员ID
          content: `${row.name} 已经回院`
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
      } else {
        ElMessage.error('时间更新失败: ' + response.data.msg);
      }
    }).catch(error => {
      ElMessage.error('时间更新失败: ' + error.message);
      row.tempInTime = null; // 清空临时时间
    });
  return false; // 阻止弹窗关闭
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

// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadOutingData();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadOutingData();
};

// 加载外出数据
const loadOutingData = async () => {
  tableData.value = '';
  try {
    const response = await axios.get('/outrecord/customerpage', {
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
        outTime: formatDateWithTime(new Date(item.outTime)),
        planTime: formatDateWithTime(new Date(item.planTime)),
      }));
      tableData.value = tableData.value.reverse();

      total.value = response.data.total;
    } else {
      ElMessage.error('获取外出记录失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取外出记录失败: ' + error.message);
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

// 撤销外出申请
const revokeOuting = (row) => {
  ElMessageBox.confirm(
    '确定要撤销该外出申请吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 调用撤销接口
    axios.post(`/outrecord/delete?outId=${row.outId}`)
      .then(response => {
        if (response.data.states === 200) {
          ElMessage.success('撤销成功');
          loadOutingData(); // 刷新数据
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
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

// 申请外出相关
const outingDialogVisible = ref(false);
const outingForm = ref({
  name: '', // 客户姓名
  caregiverName: '', // 护工姓名
  outReason: '', // 外出事由
  outTime: '', // 外出时间
  planTime: '', // 预计回院时间
  people: '', // 陪同人
  relationship: '', // 与老人关系
  tel: '' // 联系电话
});
const outingRules = ref({
  outReason: [
    { required: true, message: '请输入外出事由', trigger: 'blur' }
  ],
  outTime: [
    { required: true, message: '请选择外出时间', trigger: 'change' }
  ],
  planTime: [
    { required: true, message: '请选择预计回院时间', trigger: 'change' }
  ],
  people: [
    { required: true, message: '请输入陪同人姓名', trigger: 'blur' }
  ],
  relationship: [
    { required: true, message: '请选择与老人关系', trigger: 'change' }
  ],
  tel: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
});

const openOutingDialog = async () => {
  // 获取客户姓名和护工姓名
  outingForm.value.name = await getCustomerNameById(customerId.value);
  outingForm.value.caregiverName = await getCareStaffNameById(localStorage.getItem('userId'));
  outingDialogVisible.value = true;
};

const submitOutingForm = () => {
      console.log("yujishijian"+new Date(outingForm.value.planTime).toISOString());
  axios.post('/outrecord/add', {
    customerId: customerId.value,
    userId: localStorage.getItem('userId'),
    outReason: outingForm.value.outReason,
    outTime: new Date(outingForm.value.outTime).toISOString(),
    planTime: new Date(outingForm.value.planTime).toISOString(),
    people: outingForm.value.people,
    relationship: outingForm.value.relationship,
    tel: outingForm.value.tel,
    status: 0 // 初始状态为已提交

    
  }).then(response => {
    if (response.data.states === 200) {
      // 发送消息通知管理员
      const customerName = outingForm.value.name;
      notifyAdmin(customerName);
      
      ElMessage.success('申请成功');
      outingDialogVisible.value = false;
      loadOutingData(); // 刷新数据
      
      // 重置表单内容
      outingForm.value.outReason = '';
      outingForm.value.outTime = '';
      outingForm.value.planTime = '';
      outingForm.value.people = '';
      outingForm.value.relationship = '';
      outingForm.value.tel = '';
    } else {
      ElMessage.error('申请失败: ' + response.data.msg);
    }
  }).catch(error => {
    ElMessage.error('申请失败: ' + error.message);
  });
};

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

// 向管理员发送消息通知
const notifyAdmin = async (customerName) => {
  const message = {
    send: localStorage.getItem('userId'), // 当前登录用户ID
    receive: 1, // 管理员ID
    content: `${customerName} 提出外出申请，请及时查看`
  };
  try {
    await sendMessage(message);
    ElMessage.success('消息发送成功');
  } catch (error) {
    ElMessage.error('消息发送失败: ' + error.message);
  }
};

// 页面加载时初始化数据
onMounted(() => {
  loadOutingData();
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