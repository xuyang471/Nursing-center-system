<template>
  <div class="nursing-level-main-flex"  :class="{ 'drag-over': isDragOver }" 
  @dragover.prevent="onTableDragOver"
        @dragleave.prevent="onTableDragLeave"
        @drop.prevent="onTableDrop"
        @mousedown.self="addingLevel && (addingLevel = false)"
  >
    <!-- 左侧：护理级别卡片列表 -->
    <div class="level-list-card" @click.self="addingLevel && (addingLevel = false)">
      <div class="level-list-header">
        <el-button type="success" size="medium" round @click="handleAddLevel" style="flex:1;">+ 添加护理级别</el-button>
      </div>
      <div class="level-list-header2">
        <div class="status-btns-center">
          <el-button :type="status === 1 ? 'primary' : 'default'" size="medium" round @click="updateStatus(1)">启用</el-button>
          <el-button :type="status === 0 ? 'primary' : 'default'" size="medium" round @click="updateStatus(0)">停用</el-button>
        </div>
      </div>
      <div class="level-card-scroll" @click.self="addingLevel && (addingLevel = false)">
        <!-- 新建卡片编辑态 -->
        <el-card v-if="addingLevel" class="level-card editing-card">
          <el-input
            v-model="newLevelName"
            placeholder="请输入级别名称"
            size="large"
            autofocus
            @keyup.enter="submitNewLevel"
            @blur="submitNewLevel"
            style="width: 80%;"
          />
          <el-tag type="success" size="small" style="margin-left:10px;">启用</el-tag>
        </el-card>
        <!-- 现有卡片 -->
        <el-card
          v-for="level in tableData"
          :key="level.levelId"
          :class="['level-card', { active: currentLevel && currentLevel.levelId === level.levelId }]"
          @click="handleLevelSelect(level)"
        >
          <div class="level-card-title">{{ level.levelName }}</div>
          <el-tag :type="level.status === 1 ? 'success' : 'info'" size="small" style="margin-bottom:4px;">{{ level.status === 1 ? '启用' : '停用' }}</el-tag>
          <el-button type="warning" size="small" circle class="level-card-btn" @click.stop="handleToggleStatus(level)">
            <el-icon><Switch /></el-icon>
          </el-button>
        </el-card>
      </div>
    </div>

    <!-- 中间：当前级别下护理项目表格 -->
    <div class="level-project-list-table"
    @mousedown.self="addingLevel && (addingLevel = false)">
      <div class="level-project-header"
      @mousedown.self="addingLevel && (addingLevel = false)">
        <div class="level-project-title"@mousedown.self="addingLevel && (addingLevel = false)">{{ currentLevel ? currentLevel.levelName : '请选择护理级别' }}</div>
        <div class="level-project-header-actions"@mousedown.self="addingLevel && (addingLevel = false)">
          <el-input v-model="searchForm.projectName" placeholder="搜索护理项目" size="large" style="width:220px;margin-right:18px;" @keyup.enter="handleSearch" />
          <el-button type="primary"  round @click="handleSearch" style="margin-right:10px;">搜索</el-button>
          <el-button  round @click="handleReset" style="margin-right:10px;">重置</el-button>
          <el-button type="success"  round @click="openDrawer" :disabled="!currentLevel">
            <el-icon><Plus /></el-icon>添加护理项目
          </el-button>
        </div>
      </div>
      
      <!-- 表格内容区域，拖拽事件绑定在这里 -->
      <div class="table-content-area"
@mousedown.self="addingLevel && (addingLevel = false)"
      >
        <el-table
          :data="projectTableData"
          class="beauty-table"
          style="width: 100%; background: #f8f9fa; border-radius: 14px; overflow: hidden;"
          v-if="currentLevel"
          :header-cell-style="{ background: '#f8f9fa', color: '#333', textAlign: 'center', fontWeight: 'bold', fontSize: '15px', height: '44px' }"
          :cell-style="{ textAlign: 'center', fontSize: '14px', height: '40px', background: '#f8f9fa' }"
          :row-style="{ height: '44px' }"
          stripe
          highlight-current-row
          @mousedown.self="addingLevel && (addingLevel = false)"
        >
          <el-table-column label="序号" prop="projectId" align="center" header-align="center" />
          <el-table-column label="编号" prop="number" align="center" header-align="center">
            <template #default="scope">
              <el-icon style="color:#1976d2;margin-right:4px"><Document /></el-icon>{{ scope.row.number }}
            </template>
          </el-table-column>
          <el-table-column label="名称" prop="projectName" align="center" header-align="center">
            <template #default="scope">
              <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
            </template>
          </el-table-column>
          <el-table-column label="价格" prop="money" align="center" header-align="center">
            <template #default="scope">
              <el-icon style="color:#ff9800;margin-right:4px"><Coin /></el-icon>{{ scope.row.money }}
            </template>
          </el-table-column>
          <el-table-column label="执行周期" prop="cycle" align="center" header-align="center">
            <template #default="scope">
              <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.cycle }}
            </template>
          </el-table-column>
          <el-table-column label="执行次数" prop="num" align="center" header-align="center">
            <template #default="scope">
              <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.num }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center" header-align="center">
            <template #default="scope">
              <el-button size="small" type="danger" round :icon="DeleteFilled" @click="handleDelete(scope.row)">
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-else style="margin:40px 0;text-align:center;color:#bbb;font-size:18px;">
          请选择左侧护理级别以查看和管理护理项目
        </div>
        <div v-if="currentLevel && projectTableData.length === 0" style="margin:40px 0;text-align:center;color:#bbb;font-size:18px;">
          当前护理级别下暂无护理项目，请点击右上角"添加护理项目"
        </div>
        <div v-if="isDragOver" class="drag-tip">松开鼠标可添加护理项目</div>
      </div>
      
      <!-- 分页组件 - 固定在底部 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="10"
          :page-sizes="[10]"
          :background="true"
          layout="total, prev, pager, next, jumper"
          :total="total"
          @current-change="handleCurrentChange"
          small
        />
      </div>
    </div>

    <!-- 右侧抽屉：添加护理项目（卡片+拖拽） -->
    <el-drawer v-model="drawerVisible" title="添加护理项目" size="420px" direction="rtl" @open="loadAllProjects">
      <el-input v-model="drawerSearch" placeholder="搜索护理项目" size="large" style="margin-bottom:18px;" @input="searchProjects(drawerSearch)" />
      <div class="drawer-project-card-scroll">
        <el-card 
          v-for="project in projects" 
          :key="project.projectId" 
          class="drawer-project-card beauty-gradient-card" 
          draggable="true"
          @dragstart="onCardDragStart($event, project)"
          @dragend="onCardDragEnd"
        >
          <div class="drawer-card-row">
            <div class="drawer-card-name">{{ project.projectName }}</div>
            <div class="drawer-card-number">{{ project.number }}</div>
          </div>
        </el-card>
      </div>
      <div class="drawer-tip">可拖拽护理项目卡片到主区域表格区域来分配</div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="drawerVisible = false">取消</el-button>
        </span>
      </template>
    </el-drawer>

    <!-- 添加护理级别对话框 -->
    <el-dialog v-model="dialogVisible" title="添加护理级别" width="30%">
      <el-form :model="form" :rules="levelRules" ref="formRef" label-width="100px">
        <el-form-item label="级别名称" prop="levelName">
          <el-input v-model="form.levelName" placeholder="请输入级别名称"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="启用" :value="1"></el-option>
            <el-option label="停用" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitLevelForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, RefreshRight, Plus, Switch, DeleteFilled, Document, Collection, Coin, Timer, Finished } from '@element-plus/icons-vue';

// 拖拽相关
const isDragOver = ref(false);

const onCardDragStart = (event, project) => {
  if (event && event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'copy';
    event.dataTransfer.setData('application/json', JSON.stringify(project));
    console.log('拖拽开始', project);
  }
};

const onCardDragEnd = (event) => {
  console.log('拖拽结束');
};

const onTableDragOver = (e) => {
  e.preventDefault();
  isDragOver.value = true;
};

const onTableDragLeave = (e) => {
  e.preventDefault();
  isDragOver.value = false;
};

const onTableDrop = async (e) => {
  e.preventDefault();
  isDragOver.value = false;
  let project = null;
  try {
    const data = e.dataTransfer.getData('application/json');
    if (data) {
      project = JSON.parse(data);
      console.log('拖拽到表格，数据：', project);
    }
  } catch (err) {
    console.warn('拖拽数据解析失败', err);
  }
  if (project && currentLevel.value) {
    try {
      const response = await axios.post('/levelproject/add', {
        levelId: currentLevel.value.levelId,
        projectId: project.projectId
      });
      if (response.data.states === 200) {
        ElMessage.success('添加护理项目成功');
        loadLevelProjects();
        loadAllProjects();
      } else {
        ElMessage.error('添加护理项目失败: ' + response.data.msg);
      }
    } catch (error) {
      ElMessage.error('添加护理项目失败: ' + error.message);
    }
  }
};

// 右侧抽屉一打开就加载所有可添加项目
const openDrawer = () => {
  drawerVisible.value = true;
  loadAllProjects();
};
const loadAllProjects = async () => {
  if (!currentLevel.value) return;
  try {
    const response = await axios.get('/nursingproject/notInLevel', {
      params: { levelId: currentLevel.value.levelId }
    });
    if (response.data.states === 200) {
      projects.value = response.data.data;
    }
  } catch (error) {}
};

// 护理级别相关
const status = ref(1);
const tableData = ref([]);
const currentLevel = ref(null);
const dialogVisible = ref(false);
const form = ref({ levelName: '', status: null });
const formRef = ref(null);
const levelRules = ref({
  levelName: [ { required: true, message: '请输入级别名称', trigger: 'blur' } ],
  status: [ { required: true, message: '请选择状态', trigger: 'change' } ]
});

const updateStatus = (newStatus) => {
  status.value = newStatus;
  initTableData();
};

const handleLevelSelect = (level) => {
  currentLevel.value = level;
  resetProjectTable();
};

// 拓展：左侧直接添加护理级别
const addingLevel = ref(false);
const newLevelName = ref('');

const handleAddLevel = () => {
  addingLevel.value = true;
  newLevelName.value = '';
  setTimeout(() => {
    // 自动聚焦
    const input = document.querySelector('.editing-card input');
    if (input) input.focus();
  }, 0);
};

const submitNewLevel = async () => {
  const name = newLevelName.value.trim();
  if (!name) {
    ElMessage.warning('请输入级别名称');
    return;
  }
  try {
    const response = await axios.post('/nursinglevel/add', {
      levelName: name,
      status: 1 // 默认启用
    });
    if (response.data.states === 200) {
      ElMessage.success('添加成功');
      addingLevel.value = false;
      initTableData();
    } else {
      ElMessage.error('添加失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('添加失败: ' + error.message);
  }
};

const handleToggleStatus = async (row) => {
  try {
    const response = await axios.post('/nursinglevel/status', null, {
      params: { levelId: row.levelId, status: row.status === 1 ? 0 : 1 }
    });
    if (response.data.states === 200) {
      ElMessage.success('状态切换成功');
      initTableData();
    } else {
      ElMessage.error('状态切换失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('状态切换失败: ' + error.message);
  }
};

const submitLevelForm = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await axios.post('/nursinglevel/add', {
          levelName: form.value.levelName,
          status: form.value.status
        });
        if (response.data.states === 200) {
          ElMessage.success('添加成功');
          dialogVisible.value = false;
          initTableData();
        } else {
          ElMessage.error('添加失败: ' + response.data.msg);
        }
      } catch (error) {
        ElMessage.error('添加失败: ' + error.message);
      }
    }
  });
};

const initTableData = async () => {
  tableData.value = [];
  try {
    const response = await axios.get('/nursinglevel/search', { params: { status: status.value } });
    if (response.data.states === 200) {
      tableData.value = response.data.data;
      // 默认选中第一个
      if (!currentLevel.value || !tableData.value.some(l => l.levelId === currentLevel.value.levelId)) {
        currentLevel.value = tableData.value[0] || null;
      }
      resetProjectTable();
    } else {
      ElMessage.error('获取数据失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取数据失败: ' + error.message);
  }
};

// -----------------护理项目相关-----------------
const searchForm = ref({ projectName: '' });
const projectTableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const resetProjectTable = () => {
  currentPage.value = 1;
  searchForm.value.projectName = '';
  loadLevelProjects();
};

const loadLevelProjects = async () => {
  if (!currentLevel.value) {
    projectTableData.value = [];
    total.value = 0;
    return;
  }
  try {
    const params = {
      current: currentPage.value,
      pageSize: pageSize.value,
      levelId: currentLevel.value.levelId,
      projectName: searchForm.value.projectName
    };
    const response = await axios.get('/levelproject/page', { params });
    if (response.data.states === 200) {
      projectTableData.value = response.data.data.data;
      total.value = response.data.data.total;
    } else {
      ElMessage.error('获取数据失败: ' + response.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取数据失败: ' + error.message);
  }
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadLevelProjects();
};
const handleSearch = () => {
  currentPage.value = 1;
  loadLevelProjects();
};
const handleReset = () => {
  searchForm.value.projectName = '';
  currentPage.value = 1;
  loadLevelProjects();
};

const handleDelete = (row) => {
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
        const response = await axios.post('/levelproject/remove', {
          levelId: currentLevel.value.levelId,
          projectId: row.projectId
        });
        if (response.data.states === 200) {
          ElMessage.success('移除护理项目成功');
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

// 右侧抽屉相关
const drawerVisible = ref(false);
const drawerSearch = ref('');
const projectForm = reactive({ selectedProjectId: null });
const projectFormRef = ref(null);
const rules = ref({
  selectedProjectId: [ { required: true, message: '请选择护理项目', trigger: 'change' } ]
});
const projects = ref([]);
const loading = ref(false);

const searchProjects = async (query) => {
  loading.value = true;
  try {
    const response = await axios.get('/nursingproject/notInLevel', {
      params: {
        levelId: currentLevel.value.levelId,
        projectName: query
      }
    });
    if (response.data.states === 200) {
      projects.value = response.data.data;
    }
  } catch (error) {
    ElMessage.error('搜索护理项目失败: ' + error.message);
  } finally {
    loading.value = false;
  }
  // 如果没有输入，默认显示全部
  if (!query) {
    loadAllProjects();
  }
};

onMounted(() => {
  initTableData();
});
</script>

<style scoped>
.nursing-level-main-flex {
  display: flex;
  height: 82.5vh;
  background: #f6faff;
  box-sizing: border-box;
}
.level-list-card {
  width: 260px;
  margin-right: 32px;
  background: linear-gradient(135deg, #f8f9fa 0%, #f8f9fa 100%);
  border-radius: 16px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.06);
  padding: 0;
  display: flex;
  flex-direction: column;
  min-width: 200px;
  max-height: 100%;
}
.level-list-header {
  display: flex;
  align-items: center;
  padding: 18px 20px 8px 20px;
  background: #f8f9fa;
  border-radius: 16px 16px 0 0;
  gap: 12px;
}
.level-list-header2 {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px 10px 20px;
  background: #f8f9fa;
  gap: 12px;

}
.status-btns-center {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
}
.level-card-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px 12px 12px;
}
.level-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #f8f9fa 100%);
  border-radius: 10px;
  margin-bottom: 12px;
  box-shadow: 0 1px 6px 0 rgba(0,0,0,0.04);
  padding: 12px 10px 10px 10px;
  cursor: pointer;
  transition: box-shadow 0.2s, border 0.2s;
  border: 2px solid transparent;
  position: relative;
  min-height: 70px;
}
.level-card.active {
  border: 2px solid #409eff;
  box-shadow: 0 2px 16px 0 rgba(64,158,255,0.10);
}
.level-card-title {
  font-weight: bold;
  font-size: 15px;
  margin-bottom: 4px;
  color: #333;
}
.level-card-btn {
  position: absolute;
  right: 10px;
  bottom: 10px;
  background: #fff7e6;
  color: #e6a23c;
  border: none;
  box-shadow: 0 1px 4px 0 rgba(230,162,60,0.08);
}
.level-project-list-table {
  flex: 1 1 0%;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 16px 0 rgba(0,0,0,0.10);
  padding: 0;
  display: flex;
  flex-direction: column;
  min-width: 700px;
  max-width: 1100px;
  margin-right: 24px;
  position: relative;
  height: 100%;
}
.level-project-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 36px 12px 36px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0;
}
.level-project-title {
  font-weight: bold;
  font-size: 20px;
  color: #222;
  display: flex;
  align-items: center;
}
.level-project-header-actions {
  display: flex;
  align-items: center;
}
.table-content-area {
  flex: 1;
  overflow-y: auto;
  position: relative;
  min-height: 200px;
}
.beauty-table {
  border-radius: 14px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(74,144,226,0.08);
}
.pagination-container {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #fff;
  border-radius: 0 0 14px 14px;
  padding: 16px 0;
  box-shadow: 0 -2px 8px 0 rgba(0,0,0,0.03);
  font-size: 13px;
  flex-shrink: 0;
  border-top: 1px solid #f0f0f0;
}
.drag-over {
  box-shadow: 0 0 0 3px #ffe58f inset !important;
  background: linear-gradient(135deg, #fffbe6 0%, #fff7e6 100%) !important;
  cursor: copy !important;
}
.drag-tip {
  position: absolute;
  left: 0; 
  right: 0; 
  top: 50%;
  transform: translateY(-50%);
  text-align: center;
  color: #faad14;
  font-size: 18px;
  font-weight: bold;
  background: #fffbe6;
  border: 2px solid #ffe58f;
  border-radius: 12px;
  padding: 16px 0;
  z-index: 10;
  box-shadow: 0 4px 16px 0 rgba(250,173,20,0.15);
  pointer-events: none;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% { transform: translateY(-50%) scale(1); }
  50% { transform: translateY(-50%) scale(1.02); }
  100% { transform: translateY(-50%) scale(1); }
}
.drawer-project-card-scroll {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 8px;
}
.drawer-project-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #f8f9fa 100%);
  border-radius: 10px;
  margin-bottom: 14px;
  box-shadow: 0 1px 6px 0 rgba(0,0,0,0.04);
  padding: 12px 18px 10px 18px;
  cursor: grab;
  transition: all 0.2s ease;
  border: 2px solid transparent;
  min-height: 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  user-select: none;
}
.drawer-project-card:hover {
  box-shadow: 0 4px 12px 0 rgba(0,0,0,0.08);
  transform: translateY(-1px);
}
.drawer-project-card:active {
  cursor: grabbing;
  transform: scale(0.98);
}
.drawer-card-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
  color: #333;
  margin-bottom: 2px;
}
.drawer-card-name {
  flex: 1;
  text-align: left;
}
.drawer-card-number {
  flex: 0 0 90px;
  text-align: right;
  color: #888;
  font-size: 15px;
}
.drawer-project-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 2px;
  margin-left: 2px;
}
.drawer-tip {
  color: #aaa;
  font-size: 13px;
  margin-top: 8px;
  text-align: center;
}
.editing-card {
  border: 2px dashed #67c23a;
  background: #f6ffed;
  display: flex;
  align-items: center;
  padding: 16px 10px;
  margin-bottom: 12px;
}
.editing-card .el-input__wrapper {
  border-radius: 8px;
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
</style>