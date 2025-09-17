<template>
    <!-- 搜索框 -->
    <div class="search-container">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="">
          <el-input
            v-model="searchForm.projectName"
            placeholder="请输入项目名称"
            clearable
            style="width: 280px; height: 40px; font-size: 14px"
          />
        </el-form-item>
        <el-form-item>
          <el-button class="btn-blue" @click="handleSearch">
            <el-icon style="margin-right: 8px"><Search /></el-icon>搜索
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button class="btn-gray" @click="handleReset">
            <el-icon style="margin-right: 8px"><RefreshRight /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 状态筛选按钮 -->
    <div class="toggle-container">
      <el-button
        class="btn-blue toggle-btn"
        :class="{ active: status === 1 }"
        @click="updateStatus(1)"
        round
      >
        启用
      </el-button>
      <el-button
        class="btn-gray toggle-btn"
        :class="{ active: status === 0 }"
        @click="updateStatus(0)"
        round
      >
        停用
      </el-button>
      <el-button class="add-btn" @click="handleAddProject" round>
        <el-icon class="el-icon--left"><Plus /></el-icon>
        添加护理项目
      </el-button>
    </div>

    <!-- 护理项目表格 -->
    <div class="table-container">
      <el-table
        :data="tableData"
        class="beauty-table"
        style="width: 100%; border-radius: 14px; overflow: hidden;"
        :header-cell-style="{ background: '#f5f7fa', color: '#333', textAlign: 'center', fontWeight: '500', fontSize: '15px', height: '40px' }"
        :cell-style="{ textAlign: 'center', fontSize: '14px', height: '40px', color: '#444' }"
        :row-style="{ height: '40px' }"
        stripe
        highlight-current-row
      >
        <el-table-column label="序号" prop="projectId" />
        <el-table-column label="项目编号" prop="number">
          <template #default="scope">
            <el-icon style="color:#1976d2;margin-right:4px"><Document /></el-icon>{{ scope.row.number }}
          </template>
        </el-table-column>
        <el-table-column label="项目名称" prop="projectName">
          <template #default="scope">
            <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
          </template>
        </el-table-column>
        <el-table-column label="项目描述" prop="projectInfo" />
        <el-table-column label="单价">
          <template #default="scope">
            <el-icon style="color:#ff9800;margin-right:4px"><Coin /></el-icon>{{ scope.row.money }} 元/次
          </template>
        </el-table-column>
        <el-table-column label="周期（天）" prop="cycle">
          <template #default="scope">
            <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.cycle }}
          </template>
        </el-table-column>
        <el-table-column label="每周期执行次数" prop="num">
          <template #default="scope">
            <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.num }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button
              size="small"
              class="btn-green"
              @click="handleEdit(scope.row)"
              round
            >
              <el-icon style="margin-right: 5px;"><edit /></el-icon>修改
            </el-button>
            <el-button
              size="small"
              class="btn-red"
              @click="handleDelete(scope.row)"
              round
            >
              <el-icon style="margin-right: 5px;"><delete-filled /></el-icon>移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="8"
        :page-sizes="[8]"
        :background="true"
        layout="total, prev, pager, next, jumper"
        :total="total"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 添加/编辑护理项目对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="40%">
      <el-form
        :model="projectForm"
        :rules="rules"
        ref="projectFormRef"
        label-width="120px"
        class="custom-form"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input
            v-model="projectForm.projectName"
            placeholder="请输入项目名称"
            style="width: 100%;"
            clearable
            size="large"
          />
        </el-form-item>
        <el-form-item label="项目编号" prop="number">
          <el-input
            v-model="projectForm.number"
            placeholder="请输入项目编号"
            style="width: 100%;"
            clearable
            size="large"
          />
        </el-form-item>
        <el-form-item label="项目描述" prop="projectInfo">
          <el-input
            type="textarea"
            v-model="projectForm.projectInfo"
            placeholder="请输入项目描述"
            maxlength="100"
            show-word-limit
            style="width: 100%;"
            size="large"
          />
        </el-form-item>
        <el-form-item label="单价" prop="money">
          <el-input-number
            v-model="projectForm.money"
            placeholder="请输入单价"
            style="width: 100%;"
            size="large"
            :min="0"
            :controls="false"
          />
        </el-form-item>
        <el-form-item label="周期（天）" prop="cycle">
          <el-input-number
            v-model="projectForm.cycle"
            placeholder="请输入周期天数，如30"
            style="width: 100%;"
            size="large"
            :min="1"
            :controls="false"
          />
          <span class="form-tip">一个周期的天数，如30天为一个月</span>
        </el-form-item>
        <el-form-item label="每周期执行次数" prop="num">
          <el-input-number
            v-model="projectForm.num"
            placeholder="请输入每周期执行次数"
            style="width: 100%;"
            size="large"
            :min="1"
            :controls="false"
          />
          <span class="form-tip">在一个周期内要执行几次该项目</span>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="projectForm.status"
            placeholder="请选择状态"
            style="width: 100%;"
            size="large"
          >
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button class="btn-gray" @click="dialogVisible = false" round>取消</el-button>
          <el-button class="btn-blue" type="primary" @click="submitForm" round>确定</el-button>
        </span>
      </template>
    </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage ,ElMessageBox } from 'element-plus';
import { Search, RefreshRight, Plus, Document, Collection, Coin, Timer, Finished, Edit, DeleteFilled } from '@element-plus/icons-vue';

const searchForm = ref({
  projectName: '' // 项目名称搜索条件
});
const searchName = ref(''); // 可以保留，或者直接使用 searchForm.projectName

const status = ref(1);
const tableData = ref ([]); // 初始化为空数组
const currentPage = ref(1);
const pageSize = ref(7);
const total = ref(0);
const dialogVisible = ref(false);
const dialogTitle = ref('添加护理项目');
const projectForm = ref({
  projectId: null,
  projectName: '',
  number: '',
  projectInfo: '',
  money: null,
  cycle: null,
  num: null,
  status: 0
});
const projectFormRef = ref(null);

const rules = ref({
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' }
  ],
  number: [
    { required: true, message: '请输入项目编号', trigger: 'blur' }
  ],
  money: [
    { required: true, message: '请输入单价', trigger: 'blur' }
  ],
  cycle: [
    { required: true, message: '请输入周期（天数）', trigger: 'blur' }
  ],
  num: [
    { required: true, message: '请输入频次', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
});

const handleSizeChange = (val) => {
  pageSize.value = val;
  loadProjectData();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadProjectData();
};

const updateStatus = (newStatus) => {
  status.value = newStatus;
  loadProjectData();
};

const handleSearch = () => {
  currentPage.value = 1;
  loadProjectData();
};

const handleReset = () => {
  searchForm.value.projectName = '';
  currentPage.value = 1;
  loadProjectData();
};

const handleAddProject = () => {
  dialogTitle.value = '添加护理项目';
  projectForm.value = {
    projectId: null,
    projectName: '',
    number: '',
    projectInfo: '',
    money: null,
    cycle: null,
    num: null,
    status: 0
  };
  dialogVisible.value = true;
};

const handleEdit = async (row) => {
  try {
    const response = await axios.get(`/nursingproject/name?projectId=${row.projectId}`);
    if (response.data.states === 200) {
      projectForm.value = { ...response.data.data };
      dialogTitle.value = '编辑护理项目';
      dialogVisible.value = true;
    } else {
      ElMessage.error('获取项目数据失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取项目数据失败: ' + error.message);
  }
};

const handleDelete = (row) => {
  ElMessageBox.confirm(
    '确定要删除此护理项目吗？',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => {
      try {
        const response = await axios.delete(`/nursingproject/delete/${row.projectId}`);
        if (response.data.states === 200) {
          ElMessage.success('删除成功');
          loadProjectData();
        } else {
          ElMessage.error('删除失败: ' + response.data.msg);
        }
      } catch (error) {
        ElMessage.error('删除失败: ' + error.message);
      }
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

const submitForm = () => {
  projectFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response;
        if (projectForm.value.projectId) {
          // 编辑
          response = await axios.put('/nursingproject/update', projectForm.value);
        } else {
          // 添加
          response = await axios.post('/nursingproject/add', projectForm.value);
        }
        if (response.data.states === 200) {
          ElMessage.success(projectForm.value.projectId ? '编辑成功' : '添加成功');
          dialogVisible.value = false;
          loadProjectData();
        }
      } catch (error) {
        ElMessage.error(`${projectForm.value.projectId ? '编辑' : '添加'}失败: ${error.message}`);
      }
    }
  });
};

const loadProjectData = () => {
  tableData.value = "";
  let params = {
    current: currentPage.value,
    pageSize: pageSize.value,
    status: status.value
  };
  if (searchForm.value.projectName) {
    params = {
      ...params,
      projectName: searchForm.value.projectName
    };
  }
  axios
    .get("/nursingproject/page", { params })
    .then((response) => {
      if (response.data.states === 200) {
        tableData.value = response.data.data;
        total.value = response.data.total;
      } else {
        ElMessage.error("获取数据失败: " + response.data.msg);
      }
      console.log("后" + currentPage.value);
    })
    .catch((error) => {
      ElMessage.error("获取数据失败: " + error.message);
    });
};
loadProjectData()
</script>

<style scoped>
.project-management-container {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 16px 0 rgba(0,0,0,0.10);
  padding: 24px 32px 0 32px;
  min-width: 900px;
  max-width: 1400px;
  margin: 32px auto 0 auto;
  height: 90vh;
  display: flex;
  flex-direction: column;
  font-size: 14px;
}
.search-container {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 8px 8px 8px 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px 0 rgba(0,0,0,0.02);
  font-size: 14px;
}
.search-form :deep(.el-input__wrapper) {
  border-radius: 8px;
}
.search-form :deep(.el-button) {
  border-radius: 18px;
  height: 36px;
  font-size: 14px;
}
.toggle-container {
  display: flex;
  margin-bottom: 12px;
  align-items: center;
}
.toggle-btn {
  margin-right: 16px;
}
.add-btn {
  margin-left: auto;
  background: #e1f3d8;
  color: #67c23a;
  border: 1px solid #b3e19d;
  border-radius: 18px;
  font-size: 15px;
  padding: 8px 22px;
  box-shadow: 0 2px 8px 0 rgba(103,194,58,0.06);
}
.btn-blue {
  background: #ecf5ff;
  color: #409eff !important;
  border: 1px solid #b3d8ff;
}
.btn-green {
  background: #f0f9eb;
  color: #67c23a !important;
  border: 1px solid #c2e7b0;
}
.btn-red {
  background: #fef0f0;
  color: #f56c6c !important;
  border: 1px solid #fab6b6;
}
.btn-gray {
  background: #f4f4f5;
  color: #909399 !important;
  border: 1px solid #e4e7ed;
}
.el-button, .btn-blue, .btn-green, .btn-red, .btn-gray {
  border-radius: 18px !important;
  font-size: 14px !important;
  padding: 6px 18px !important;
}
.table-container {
  flex: 1 1 0;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 16px 0 rgba(0,0,0,0.10);
  padding: 12px 18px 6px 18px;
  margin-bottom: 0;
  height: 55vh;
}
.beauty-table {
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
.pagination-container {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #fff;
  border-radius: 0 0 10px 10px;
  padding: 12px 0;
  box-shadow: 0 -2px 8px 0 rgba(0,0,0,0.02);
  font-size: 12px;
  flex-shrink: 0;
  border-top: 1px solid #f0f0f0;
  margin-top: auto;
}
.custom-form .el-form-item__label {
  font-weight: bold;
  color: #333;
  font-size: 15px;
}
.custom-form .el-input__wrapper,
.custom-form .el-select .el-input__wrapper {
  border-radius: 10px !important;
  background: #fff;
}
.form-tip {
  color: #aaa;
  font-size: 13px;
  margin-left: 8px;
}
.dialog-footer {
  text-align: center;
}
</style>