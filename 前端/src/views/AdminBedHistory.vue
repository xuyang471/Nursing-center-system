<template>
  <div class="search-container">
    <el-tabs v-model="activeTab" @tab-click="handleTabChange" class="custom-tabs">
      <el-tab-pane label="当前" name="1"></el-tab-pane>
      <el-tab-pane label="历史" name="0"></el-tab-pane>
    </el-tabs>
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="客户姓名">
        <el-input style="width: 200px;" v-model="searchForm.customerName" placeholder="请输入客户姓名" clearable />
      </el-form-item>
      <el-form-item label="入住日期">
        <el-date-picker v-model="searchForm.beginTime" type="date" placeholder="选择日期" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    <div class="table-container">
      <el-table :data="tableData" style="width: 92%" stripe>
        <el-table-column prop="useId" label="记录ID">
          <template #default="scope">
            <el-icon style="color:#1976d2;margin-right:4px"><Document /></el-icon>{{ scope.row.useId }}
          </template>
        </el-table-column>
        <el-table-column prop="customerName" label="客户姓名">
          <template #default="scope">
            <el-icon style="color:#409EFF;margin-right:4px"><User /></el-icon>{{ scope.row.customerName }}
          </template>
        </el-table-column>
        <el-table-column prop="number" label="床位号">
          <template #default="scope">
            <el-icon style="color:#67C23A;margin-right:4px"><HomeFilled /></el-icon>{{ scope.row.number }}
          </template>
        </el-table-column>
        <el-table-column prop="beginTime" label="开始时间">
          <template #default="scope">
            <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.beginTime }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间">
          <template #default="scope">
            <el-icon style="color:#e6a23c;margin-right:4px"><Timer /></el-icon>{{ scope.row.endTime }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #header>
            <el-icon><Setting /></el-icon> 操作
          </template>
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)" v-if="scope.row.status === 1">
              <el-icon><Edit /></el-icon> 修改
            </el-button>
            <el-button size="small" type="warning" @click="handleSwap(scope.row)" v-if="scope.row.status === 1">
              <el-icon><RefreshRight /></el-icon> 调换
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" v-if="scope.row.status === 0">
              <el-icon><DeleteFilled /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-container custom-pagination">
      <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize"
        layout="total, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
        @current-change="handleCurrentChange" />
    </div>

    <el-dialog v-model="dialogFormVisible" :title="editMode ? '修改床位使用记录' : '登记床位使用记录'" width="50%">
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="120px" class="demo-ruleForm"
        :size="formSize" status-icon>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户" prop="customerId" :disabled="true">
              <el-select v-model="ruleForm.customerId" filterable placeholder="请选择客户" :disabled="true">
                <el-option v-for="customer in customerList" :key="customer.customerId" :label="customer.name"
                  :value="customer.customerId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="床位" prop="bedId" :disabled="true">
              <el-select v-model="ruleForm.bedId" filterable placeholder="请选择床位" :disabled="true">
                <el-option v-for="bed in bedList" :key="bed.bedId" :label="bed.number" :value="bed.bedId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="beginTime" :disabled="true">
              <el-date-picker v-model="ruleForm.beginTime" type="datetime" placeholder="选择开始时间" style="width: 100%" :disabled="true" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="ruleForm.endTime" type="date" placeholder="选择结束时间" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status" :disabled="true">
              <el-select v-model="ruleForm.status" placeholder="请选择状态" :disabled="true">
                <el-option label="历史" :value="0" />
                <el-option label="当前" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 调换床位弹窗 -->
    <el-dialog v-model="swapDialogVisible" title="床位调换" width="50%">
      <el-form :model="swapForm" label-width="120px">
        <el-form-item label="记录编号">
          <el-input v-model="swapForm.useId" disabled></el-input>
        </el-form-item>
        <el-form-item label="客户姓名">
          <el-input v-model="swapForm.customerName" disabled></el-input>
        </el-form-item>
        <el-form-item label="原床位编号">
          <el-input v-model="swapForm.oldBedNumber" disabled></el-input>
        </el-form-item>
        <el-form-item label="新楼层" prop="floor">
          <el-select v-model="swapForm.floor" placeholder="请选择楼层" @change="getRoomsByFloor">
            <el-option v-for="floor in floors" :key="floor" :label="floor" :value="floor"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="新房间号" prop="room">
          <el-select v-model="swapForm.room" placeholder="请选择房间号" @change="getBedsByRoom">
            <el-option v-for="room in rooms" :key="room" :label="room" :value="room"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="新床位编号" prop="number">
          <el-select v-model="swapForm.number" placeholder="请选择床位号">
            <el-option v-for="bed in beds" :key="bed.bedId" :label="bed.number" :value="bed.number"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="swapForm.endTime" type="date" placeholder="选择结束时间"></el-date-picker>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="swapDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitSwap">确认调换</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>


<script setup>
import { ref, reactive, computed, onMounted, nextTick, useId } from 'vue';
import { ElMessage ,ElMessageBox} from 'element-plus';
import axios from 'axios';
import { use } from 'echarts';

const currentPage = ref(1);
const pageSize = ref(9);
const total = ref(0);
const searchName = ref('');
const customerList = ref([]);
const tableData = ref([]);
const bedList = ref([]);
const activeTab = ref('1'); // 默认显示"当前"标签页
const searchForm = reactive({
  customerName: '',
  beginTime: '',
});
const dialogFormVisible = ref(false);
const editMode = ref(false);
const ruleFormRef = ref(null);
const ruleForm = reactive({
  useId: '',
  customerId: '',
  bedId: '',
  beginTime: '',
  endTime: '',
  status: 1,
});
const formSize = ref('default');

const rules = reactive({
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  bedId: [{ required: true, message: '请选择床位', trigger: 'change' }],
  beginTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
});

const swapDialogVisible = ref(false);
const swapForm = reactive({
  useId: '',
  customerName: '',
  oldBedNumber: '',
  floor: '',
  room: '',
  number: '',
  endTime: '',
  customerId:''
});
const floors = ref([]);
const rooms = ref([]);
const beds = ref([]);

// 获取楼层列表
const getFloors = () => {
  axios.get('/bedinfo/floors').then(response => {
    if (response.data.states === 200) {
      floors.value = response.data.data;
    }
  }).catch(error => {
    console.error('获取楼层列表失败', error);
  });
};

// 根据楼层获取房间号
const getRoomsByFloor = (floor) => {
  axios.get(`/bedinfo/rooms/${floor}`).then(response => {
    if (response.data.states === 200) {
      rooms.value = response.data.data;
      if (rooms.value.length > 0) {
        swapForm.room = rooms.value[0]; // 默认选中第一个房间号
        getBedsByRoom(swapForm.room); // 根据房间号获取床位信息
      }
    }
  }).catch(error => {
    console.error('获取房间号失败', error);
  });
};

// 根据房间号获取床位号
const getBedsByRoom = (room) => {
  axios.get(`/bedinfo/${room}/bed`).then(response => {
    if (response.data.states === 200) {
      beds.value = response.data.data.filter(bed => bed.status === 0); // 只显示空闲床位
      if (beds.value.length > 0) {
        swapForm.number = beds.value[0].number; // 默认选中第一个空闲床位
      }
    }
  }).catch(error => {
    console.error('获取床位信息失败', error);
  });
};

// 打开调换弹窗
const handleSwap = (row) => {
  swapForm.useId = row.useId;
  swapForm.customerName = row.customerName;
  swapForm.oldBedNumber = row.number;
  swapForm.floor = ''; // 初始化楼层
  swapForm.room = ''; // 初始化房间号
  swapForm.number = ''; // 初始化床位号
  swapForm.endTime = new Date(); // 默认结束时间为当前时间
  swapForm.customerId=row.customerId

  getFloors(); // 获取楼层列表
  swapDialogVisible.value = true;
};

// 提交调换
const submitSwap = async () => {
  const { useId, floor, room, number, endTime,customerId } = swapForm;
  try {
    // 调用后端接口进行床位调换
    await axios.post('/beduse/swap', {
      useId,
      newFloor: floor,
      newRoom: room,
      number: number,
      endTime:formatDate(new Date(endTime)),
      customerId
    });
    ElMessage.success('床位调换成功');
    swapDialogVisible.value = false;
    // 刷新表格数据
    fetchTableData();
  } catch (error) {
    console.error('调换失败:', error);
    ElMessage.error('床位调换失败');
  }
};

const formatDateTime = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

const formatDate = (dateObj) => {
  if (!dateObj) return '';
  const date = new Date(dateObj);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};


const fetchTableData = async () => {
  const status = Number(activeTab.value);
  const customerName = searchForm.customerName && searchForm.customerName.trim() !== '' ? searchForm.customerName : null;
  const beginTime = searchForm.beginTime ? formatDate(searchForm.beginTime) : null;
  
  try {
    const res = await axios.get('/beduse/page', { 
      params: { 
        current: currentPage.value, 
        pageSize: pageSize.value, 
        status,
        customerName,
        beginTime
      } 
    });

    if (res && res.data && res.data.data) {
      tableData.value = res.data.data.map(item => ({
        ...item,
        customerName: item.customerName || item.customerId,
        number: item.number || item.bedId,
        beginTime: formatDateTime(item.beginTime),
        endTime: formatDate(item.endTime),
      }));
      total.value = res.data.total;
    }
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

const handleTabChange = async () => {
  await nextTick();
  fetchTableData();
};

const handleSearch = () => {
  fetchTableData();
};

const handleReset = () => {
  searchForm.customerName = '';
  searchForm.beginTime = '';
  fetchTableData();
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 重置到第一页
  fetchTableData(); // 重新获取数据
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchTableData(); // 重新获取数据
};

const handleEdit = (row) => {
  editMode.value = true;
  Object.assign(ruleForm, row);
  dialogFormVisible.value = true;
};

const handleDelete = async (row) => {
  ElMessageBox.confirm(
    `确定要删除床位使用记录: ${row.useId} 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await axios.post(`/beduse/delete?useId=${row.useId}`);
      ElMessage.success('删除成功');
      fetchTableData(); // 刷新表格数据
    } catch (error) {
      console.error('删除失败:', error);
      ElMessage.error('删除失败');
    }
  }).catch(() => {
    ElMessage.info('已取消删除');
  });
};

const handleCancel = () => {
  dialogFormVisible.value = false;
  editMode.value = false;
  if (ruleFormRef.value) ruleFormRef.value.resetFields();
};

const handleSubmit = async () => {
  if (!ruleFormRef.value) return;
  await ruleFormRef.value.validate();
  if (editMode.value) {
    await axios.put(`beduse/record/endTime?id=${ruleForm.useId}&endTime=${new Date(ruleForm.endTime).toDateString()}`);
    ElMessage.success('修改成功');
  }
  dialogFormVisible.value = false;
  editMode.value = false;
  fetchTableData();
};

onMounted(() => {
  fetchTableData();
});
</script>

<style scoped>
/* 自理行样式 */
/* 自理行样式 */
:deep(.el-table .self-care-row) {
  --el-table-tr-bg-color: #e1f5e1;
  /* 浅绿色 */
}

/* 护理行样式 */
:deep(.el-table .nursing-row) {
  --el-table-tr-bg-color: #fffde7;
  /* 浅黄色 */
}

.custom-tabs {
  border-radius: 16px 16px 0 0;
  padding: 12px 32px 0 32px;
  margin-bottom: 0;
  box-shadow: 0 2px 8px rgba(64,158,255,0.06);
}
:deep(.el-tabs__nav) {
  border-radius: 16px;
  background: #f0f4fa;
  padding: 2px 8px;
}
:deep(.el-tabs__item) {
  border-radius: 12px 12px 0 0 !important;
  font-size: 16px;
  padding: 8px 32px !important;
  margin-right: 8px;
  transition: background 0.2s, color 0.2s;
  background: #f4f8ff;
  color: #888;
  position: relative;
}
:deep(.el-tabs__item.is-active) {
  background: #eaf6ff !important;
  color: #409EFF !important;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(64,158,255,0.08);
  border-bottom: 3px solid #409EFF !important;
}
:deep(.el-tabs__active-bar) {
  height: 3px;
  background: #409EFF;
  border-radius: 2px;
}
.search-form {
  display: flex;
  width: 100%;
  margin-left: 40px;
}
.table-container {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.08);
  padding: 0 0 8px 0;
  display: flex;
  justify-content: center;
}
:deep(.el-table) {
  border-radius: 16px 16px 16px 16px;
  overflow: hidden;
  box-shadow: none;
  border: none;
}
:deep(.el-table th) {
  background: #f4f8ff !important;
  color: #409EFF !important;
  font-weight: bold;
  font-size: 16px;
  border-bottom: 1.5px solid #eaf6ff !important;
  padding: 12px 0;
  text-align: left !important;
}
:deep(.el-table thead th:first-child) {
  border-top-left-radius: 16px;
}
:deep(.el-table thead th:last-child) {
  border-top-right-radius: 16px;
}
:deep(.el-table td) {
  background: #fff !important;
  font-size: 15px;
  border-bottom: 1px solid #f4f8ff !important;
  padding: 12px 0;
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
:deep(.el-table .el-button) {
  border-radius: 18px !important;
  font-size: 14px;
  padding: 0 16px;
  margin: 0 4px;
  font-weight: bold;
}
:deep(.el-button--primary) {
  background-color: #67C23A !important;
  color: #fff !important;
  border: none;
}
:deep(.el-button--warning) {
  background-color: #E6A23C !important;
  color: #fff !important;
  border: none;
}
:deep(.el-button--danger) {
  background-color: #F56C6C !important;
  color: #fff !important;
  border: none;
}
:deep(.el-button .el-icon) {
  margin-right: 6px;
}
.custom-pagination {
  background: #fff;
  border-radius: 22px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.08);
  position: fixed;
  left: 0;
  right: 0;
  bottom: 32px;
  margin: auto;
  width: fit-content;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10px 32px;
  z-index: 100;
}

.search-container {
  border-radius: 4px;
  width: 100%;
  height: 82.5vh;


}

.search-form {
  display: flex;
  width: 100%;
}

:deep(.el-form-item) {
  margin-right: 10px;
}

/* :deep(.el-input__inner) {
  height: 20px;
  width: 60px;
  line-height: 60px;
  font-size: 14px;
  border-radius: 4px;
} */

:deep(.el-button) {
  margin-left: 10px;
  border-radius: 4px;
  font-size: 14px;
}

:deep(.el-button--primary) {
  background-color: #409EFF;
  color: white;
  border: none;
}

:deep(.el-button--primary:hover) {
  background-color: #66b1ff;
}

:deep(.el-button:hover) {
  opacity: 0.8;
}

:deep(.el-form-item__content) {
  display: flex;
  align-items: center;
}

/* 增加图标和文字的间距 */
:deep(.el-button .el-icon) {
  margin-right: 10px;
}

/* 让登记按钮的颜色更显著 */
.register-button {
  background-color: #3a8ee6 !important;
  margin-right: 100px;
  font-weight: bold;
}

.register-button:hover {
  background-color: #1e68c8 !important;
}

/* 表头和内容文字居中 */
:deep(.el-table th) {
  text-align: center !important;
}

:deep(.el-table td) {
  text-align: center !important;
}
</style>