<template>
  <div class="meal-management">
    <div v-if="viewDate === today" style="margin-bottom:16px;">
      <el-button type="success" @click="aiAssistantRef.value.openAndSend('【管理员功能】自动配置明天膳食')">自动配置明天膳食</el-button>
    </div>
        <!-- 统计卡片和筛选功能的外部容器 -->
<div class="stats-filter-wrapper">
      <el-row type="flex" :gutter="20">
        <el-col :span="3">
          <div class="stats-text">
            <h3>菜品总数:{{ stats.totalCount }}</h3>
          </div>
        </el-col>
        <el-col :span="3">
          <el-button type="primary" @click="openAddMealDialog">
            <el-icon style="margin-right: 8px;"><Plus /></el-icon>新增菜品
          </el-button>
        </el-col>

      </el-row>
    </div>



<!-- 餐品列表 -->
 <div class="meal-list-container">
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="3" v-for="meal in meals" :key="meal.mealId" style="margin-bottom: 10px;">
        <el-card shadow="hover" class="meal-card" @click="toggleFlip(meal.mealId)">
          <div class="card-container">
            <div v-if="!isFlipped[meal.mealId]" class="card-front">
              <img v-if="meal.image" :src="'http://localhost:9000/meal/image/' + getFileName(meal.image)" alt="食物图片" class="meal-image-square">
            </div>
            <div v-else class="card-back meal-info">
              <div class="delete-btn" @click.stop="confirmDelete(meal.mealId) ">
            <el-icon><Close /></el-icon>
            </div>
              <h3>{{ meal.mealName }}</h3>
              <h3>{{ meal.price }}元/份</h3>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    </div>

    <!-- 新增对话框 -->
    <el-dialog v-model="addMealDialogVisible" title="添加新食物" width="50%">
      <el-form ref="mealFormRef" :model="mealForm" :rules="rules" label-width="100px">
        <el-form-item label="食物名称" prop="mealName">
          <el-input v-model="mealForm.mealName" placeholder="请输入食物名称"></el-input>
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number v-model="mealForm.price" :precision="2" :step="0.1" placeholder="请输入价格"></el-input-number>
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload
            class="upload-demo"
            drag
            :auto-upload="false"
            :on-change="handleImageUpload"
            :file-list="fileList"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            <div class="el-upload__tip" slot="tip">只能上传图片文件</div>
            <img v-if="previewImage" :src="previewImage" alt="预览" class="preview-image">
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addMealDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAddMeal">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive ,nextTick } from 'vue';
import axios from 'axios';
import { ElMessage,ElMessageBox } from 'element-plus';
import { Close } from '@element-plus/icons-vue';
import { inject } from 'vue'
const aiAssistantRef = inject('aiAssistantRef')

const meals = ref([]);
// 添加表单引用
const mealFormRef = ref(null);
const stats = reactive({
  totalCount: 0,
  enabledCount: 0,
  disabledCount: 0
});

const addMealDialogVisible = ref(false);
const fileList = ref([]);
const isFlipped = reactive({});

const mealForm = reactive({
  mealName: '',
  price: 0.00,
  image: null
});

const rules = reactive({
  mealName: [
    { required: true, message: '请输入食物名称', trigger: 'blur' }
  ],

  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  image: [
    { required: true, message: '请上传图片', trigger: 'change' }
  ]
});

const fetchMeals = async () => {
  try {
    const response = await axios.get('meal');
    meals.value = response.data.data;
  } catch (error) {
    console.error('获取食物列表失败:', error);
  }
};


const fetchStats = async () => {
  try {
    const response = await axios.get('meal/count');
    stats.totalCount = response.data.data.totalCount;
    stats.enabledCount = response.data.data.enabledCount;
    stats.disabledCount = response.data.data.disabledCount;
  } catch (error) {
    console.error('获取统计信息失败:', error);
  }
};

const openAddMealDialog = () => {
  addMealDialogVisible.value = true;
  fileList.value = [];
  mealForm.mealName = '';
  mealForm.price = 0.00;
  mealForm.image = null;
  // 添加这行：重置表单验证状态
  nextTick(() => {
    if (mealFormRef.value) {
      mealFormRef.value.clearValidate();
    }
  });
};
const previewImage = ref(null);
const handleImageUpload = (file) => {
  const isImage = file.raw.type.includes('image');
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return;
  }
  fileList.value = [file];
  mealForm.image = file.raw;

  // 添加图片预览
  const reader = new FileReader();
  reader.onload = (e) => {
    previewImage.value = e.target.result;
  };
  reader.readAsDataURL(file.raw);

};

const submitAddMeal = () => {
  // 使用表单验证代替手动检查
  mealFormRef.value.validate((valid) => {
    if (valid) {
      const formData = new FormData();
      formData.append('mealName', mealForm.mealName);
      formData.append('price', mealForm.price);
      formData.append('image', mealForm.image);

      // 修复 Axios 请求配置
      axios.post('meal/add', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }).then((response) => {
        if (response.data.states === 200) {
          ElMessage.success('添加成功');
          addMealDialogVisible.value = false;
          fetchMeals();
          fetchStats();
        } else {
          ElMessage.error('添加失败，请重试');
        }
      }).catch((error) => {
        console.error('添加失败:', error);
        ElMessage.error('添加失败，请重试');
      });
    } else {
      ElMessage.error('请填写所有必填字段');
      return false;
    }
  });
};

// 切换卡片翻转状态
const toggleFlip = (mealId) => {
  isFlipped[mealId] = !isFlipped[mealId];
};

const getFileName = (path) => {
  return path.substring(path.lastIndexOf('/') + 1);
};

const today = new Date().toISOString().slice(0,10)
const viewDate = ref(today) // 假设你有viewDate变量，实际请替换为你页面的日期变量

onMounted(() => {
  fetchMeals();
  fetchStats();
});
// 添加删除确认方法
const confirmDelete = (mealId) => {
  ElMessageBox.confirm('确定要删除这个菜品吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    deleteMeal(mealId);
  }).catch(() => {
    // 用户取消删除
  });
};

// 添加删除方法
const deleteMeal = async (mealId) => {
  try {
    const response = await axios.delete(`meal/delete/${mealId}`);
    if (response.data.states === 200) {
      ElMessage.success('删除成功');
      // 刷新菜品列表
      fetchMeals();
      // 刷新统计信息
      fetchStats();
    } else {
      ElMessage.error('删除失败，请重试');
    }
  } catch (error) {
    console.error('删除菜品失败:', error);
    ElMessage.error('删除失败，请重试');
  }
};
</script>

<style scoped>
.meal-management {
  max-width: 100%;
}

/* 外部容器样式 */
.stats-filter-wrapper {
  margin-bottom: 20px;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}




/* 筛选区域样式 */
.filter-container {
  margin-top: 50px;
  margin-right: 40px;
}

/* 餐品卡片样式 */
.meal-card {
  height: 120px;
  width: 120px;
}

.card-container {
  width: 100%;
  height: 100%;
  perspective: 1000px;
}
:deep(.el-card__body){
  padding: 0;
}
.meal-info {
  font-size: 18px;
  color: #666;
}

.card-front {
  position: absolute;
  width: 120px;
  height: 120px;
  backface-visibility: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden; /* 新增 */
}

.card-front {
  transition: transform 0.6s;
}
.meal-image-square {
  width: 100%; /* 宽度填满容器 */
  height: 100%; /* 高度填满容器 */
  object-fit: cover; /* 保持比例并裁剪多余部分 */
  display: block; /* 避免图片底部间隙 */
}
/* 餐品列表容器样式 */
.meal-list-container {
  height: 500px; /* 设置最大高度 */
  width: 100%;
  overflow-y: scroll; /* 添加纵向滚动条 */
  overflow-x: hidden;
  margin-top: 20px;
}
.stats-text {
  font-size: 16px;
  color: #666;
}
:deep(.el-button){
  margin-top: 15px;
}
.preview-image {
  width: 120px;
  max-height: 120px;
  margin-top: 10px;
  border-radius: 4px;
}
/* 添加删除按钮样式 */
.delete-btn {
  position: absolute;
  top: 5px;
  right: 5px;
  cursor: pointer;
  width: 15px;
  height: 15px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 10;
  transition: background-color 0.3s;

  
}

.delete-btn:hover {
  background-color: #ff4d4f;
  color: white;
}

.delete-btn .el-icon {
  font-size: 14px;
}

</style>