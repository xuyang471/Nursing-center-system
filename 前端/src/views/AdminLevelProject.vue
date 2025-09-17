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
        <el-button type="success" @click="handleAddProject" style="height: 35px;margin-left: 100px;">
        <el-icon class="el-icon--left"><Plus /></el-icon>
        添加护理项目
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
        <el-table-column label="序号" prop="projectId" />
        <el-table-column label="护理级别" prop="currentLevelName">
    <!-- 自定义表格列，显示护理级别名称 -->
    <template #default="scope">
      {{ currentLevelName }}
    </template>
  </el-table-column>
        
        <el-table-column label="编号" prop="number" />
        <el-table-column label="名称" prop="projectName" />
        <el-table-column label="价格" prop="money" />
        <el-table-column label="执行周期" prop="cycle" />
        <el-table-column label="执行次数" prop="num" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">
                <el-icon style="margin-right: 5px;"><delete-filled /></el-icon>移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

<!-- 添加护理项目对话框 -->
<el-dialog v-model="dialogVisible" title="添加护理项目" width="40%">
  <el-form :model="projectForm" :rules="rules" ref="projectFormRef" label-width="120px">
    <!-- 显示当前护理级别的文本框 -->
    <el-form-item label="当前护理级别">
      <el-input v-model="currentLevelName" disabled placeholder="当前护理级别" style="width: 100%;"></el-input>
    </el-form-item>
    <!-- 支持搜索的护理项目选择框 -->
    <el-form-item label="护理项目" prop="selectedProject">
      <el-select
        v-model="projectForm.selectedProjectId"
        filterable
        remote
        :remote-method="searchProjects"
        :loading="loading"
        placeholder="请输入或选择护理项目"
        style="width: 100%;"
      >
        <!-- 这里是关键：遍历 projects 并显示选项 -->
        <el-option
          v-for="item in projects"
          :key="item.projectId"
          :label="item.projectName"
          :value="item.projectId"
        >
      </el-option>
      </el-select>
    </el-form-item>
  </el-form>
  <template #footer>
    <span class="dialog-footer">
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitForm">确定</el-button>
    </span>
  </template>
</el-dialog>
  </div>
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
</template>

<script setup>
import { ref ,reactive} from 'vue';
import { useRouter } from 'vue-router';
import { useRoute } from 'vue-router';
import { ElMessage,ElMessageBox } from 'element-plus';
import axios from 'axios';
import { Search, Plus, Back } from '@element-plus/icons-vue';
const currentPage = ref(1);
const pageSize = ref(4);
const total = ref(0);
// 返回按钮功能
const router=useRouter();

const goBack = () => {
  router.push('/admin/NursingLevelList');
};

// 搜索框功能
const searchForm = ref({
  projectName: ''
});


const dialogVisible = ref(false);

// 获取路由实例
const route = useRoute();

// 创建响应式变量存储 levelId
const levelId = ref(route.query.levelId);
const currentLevelName=ref(route.query.levelName)

const projectForm = reactive({
  selectedProjectId: null, // 存储项目ID
});
const projects = ref([]); // 护理项目列表

const rules = ref({
  selectedProjectId: [
    { required: true, message: '请选择护理项目', trigger: 'change' }
  ],
});

const projectFormRef = ref(null);

// 搜索按钮点击事件
const handleAddProject = () => {
  dialogVisible.value = true;
  // 获取当前护理级别下的可用护理项目
};

// 表格数据
const tableData = ref([]);

const loadLevelProjects = async () => {
  try {
    const params = {
      current: currentPage.value,
      pageSize: pageSize.value,
      levelId: levelId.value,
      projectName: searchForm.value.projectName
    };
    const response = await axios.get('/levelproject/page', { params });
    if (response.data.states === 200) {
      tableData.value = response.data.data.data;
      total.value = response.data.data.total;
    } else {
      ElMessage.error('获取数据失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取数据失败: ' + error.message);
  }
};

loadLevelProjects();


// 修改分页事件处理方法
const handleSizeChange = (val) => {
  pageSize.value = val;
  loadLevelProjects();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadLevelProjects();
};

// 修改搜索按钮点击事件
const handleSearch = () => {
  currentPage.value = 1;
  loadLevelProjects();
};

// 修改重置按钮点击事件
const handleReset = () => {
  searchForm.value.projectName = '';
  currentPage.value = 1;
  loadLevelProjects();
};



const searchProjects = async (query) => {
  try {
    const response = await axios.get('/nursingproject/notInLevel', {
      params: {
        levelId: levelId.value,
        projectName: query
      }
    });
    if (response.data.states === 200) {
      projects.value = response.data.data; // 将查到的护理项目存储在 projects 数组中
    }
  } catch (error) {
    ElMessage.error('搜索护理项目失败: ' + error.message);
  }
};

// 提交表单
const submitForm = () => {
      projectFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            // 获取参数
            const levelIdValue = levelId.value;
            const projectId =  projectForm.selectedProjectId;
          
            // 调用 API
            const response = await axios.post('/levelproject/add', {
              levelId: levelIdValue,
              projectId: projectId
            });

            if (response.data.states === 200) {
              ElMessage.success('添加护理项目成功');
              dialogVisible.value = false;
              // 重新获取数据以反映最新更改
              loadLevelProjects();
            } else {
              ElMessage.error('添加护理项目失败: ' + response.data.msg);
            }
          } catch (error) {
            ElMessage.error('添加护理项目失败: ' + error.message);
          }
        } else {
          ElMessage.error('表单验证失败，请检查输入');
          return false;
        }
      });
    };


// 删除护理项目
const handleDelete = (row) => {
  // 确认删除操作
  ElMessageBox.confirm(
    `确定要移除护理项目: ${row.projectName} 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => {
      try {
        // 构建 LevelProject 对象
            const levelIdValue = levelId.value;
            const projectId =  row.projectId;
            console.log(levelIdValue+projectId)

            const response = await axios.post('/levelproject/remove', {
              levelId: levelIdValue,
              projectId: projectId
            });

        if (response.data.states === 200) {
          ElMessage.success('移除护理项目成功');
          // 重新加载数据以反映最新更改
          loadLevelProjects();
        } else {
          ElMessage.error('移除护理项目失败: ' + response.data.msg);
        }
      } catch (error) {
        ElMessage.error('移除护理项目失败: ' + error.message);
      }
    })
    .catch(() => {
      ElMessage.info('已取消移除');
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
  margin-left: 20px;
}

.add-project {
  margin-bottom: 20px;
}

.table-container {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

/* 表格行样式 */
:deep(.el-table .enabled-row) {
  background-color: #f0f9eb;
}

:deep(.el-table .disabled-row) {
  background-color: #fef0f0;
}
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