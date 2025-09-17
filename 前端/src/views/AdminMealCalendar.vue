<template>
  <div class="meal-calendar-outer">
    <div class="meal-calendar-main">
      <!-- 左侧：所有膳食管理 -->
      <div class="meal-list-panel">
        <div class="meal-stats-bar">
          <el-icon style="color: #1976d2; font-size: 22px; margin-right: 8px;"><Plus /></el-icon>
          <span class="meal-stats-text">菜品总数：</span>
          <span class="meal-stats-num">{{ stats.totalCount }}</span>
        </div>
        <div class="meal-action-bar">
          <el-input
            v-model="searchMealName"
            placeholder="搜索菜品名称"
            clearable
            @keyup.enter="onSearch"
            class="meal-search-input"
          />
          <el-button class="meal-search-btn" @click="onSearch">搜索</el-button>
          <el-button class="meal-add-btn" @click="triggerAddMealCard">
            <el-icon style="margin-right: 6px;"><Plus /></el-icon>新增菜品
          </el-button>
        </div>
        <div class="meal-list-scroll">
          <!-- 新增菜品编辑卡片 -->
          <div v-if="addMealCardVisible" class="meal-card-row">
            <div class="meal-card-wrap">
              <el-card class="add-meal-card">
                <div class="add-meal-upload-row">
                  <el-upload
                    :on-change="handleImageUpload"
                    :file-list="fileList"
                  >
                    <img v-if="previewImage" :src="previewImage" alt="预览" class="add-meal-preview-image">
                    <div v-else class="add-meal-image-placeholder">上传图片</div>
                  </el-upload>
                </div>
                <el-input v-model="mealForm.mealName" placeholder="菜品名称" class="add-meal-input" />
                <el-input-number v-model="mealForm.price" :precision="2" :step="0.1" placeholder="价格" class="add-meal-input" />
                <div class="add-meal-btns">
                  <el-button type="primary" size="small" @click="submitAddMeal">保存</el-button>
                  <el-button size="small" @click="cancelAddMeal">取消</el-button>
                </div>
              </el-card>
            </div>
          </div>
          <div class="meal-card-row" v-for="row in filteredMealRows" :key="row[0]?.mealId">
            <div
              v-for="meal in row"
              :key="meal.mealId"
              class="meal-card-wrap"
              draggable="true"
              @dragstart="onDragStart(meal)"
            >
              <el-card shadow="hover" class="meal-card">
                <div class="card-container">
                  <img v-if="meal.image" :src="'http://localhost:9000/upload/' + meal.image" alt="食物图片" class="meal-image-square">
                  <div class="meal-name">{{ meal.mealName }}</div>
                  <div class="meal-price">{{ meal.price }}元/份</div>
                  <div class="delete-btn" @click.stop="confirmDeleteFromList(meal.mealId)"><el-icon><Close /></el-icon></div>
                </div>
              </el-card>
            </div>
          </div>
        </div>
      </div>
      <!-- 右侧：膳食日历 -->
      <div class="calendar-panel">
        <div class="calendar-header">
          <h3>日期选择</h3>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            @change="loadMeals"
            style="margin-left: 20px; width: 180px;"
          />
          <el-button class="export-btn" @click="exportToImage" style="margin-left: 20px;">
            <el-icon style="margin-right: 5px"><Download /></el-icon>
            导出膳食日历图
          </el-button>
          <el-button v-if="formatDate(selectedDate) === new Date().toISOString().slice(0,10)" type="primary" style="margin-left: 18px;background:#00b894;border:none;color: #000;;" @click="eventBus.emit('open-ai-assistant', { type: 'auto_meal_plan' })">
            <el-icon><Pointer /></el-icon>AI配置明天膳食
          </el-button>
        </div>
        <div ref="calendarContainer" class="calendar-meal-container">
          <div class="calendar-meal-section" v-for="(mealList, type) in mealSections" :key="type" @dragover.prevent @drop="onDrop(type)">
            <div class="calendar-meal-title">{{ mealSectionTitle[type] }}</div>
            <div class="calendar-meal-list">
              <div
                v-for="meal in mealList"
                :key="meal.mealId"
                class="calendar-meal-card-wrap"
              >
                <el-card shadow="hover" class="calendar-meal-card">
                  <img v-if="meal.image" :src="'http://localhost:9000/upload/' + meal.image" alt="食物图片" class="meal-image-square">
                  <div class="meal-price" style="margin-bottom: 5px;">{{ meal.mealName }}</div>
                  <div class="meal-price">{{ meal.price }}元/份</div>
                  <el-button v-if="isSelectedDateValid" circle class="calendar-delete-btn" @click.stop="confirmDeleteFromCalendar(meal.mealId, type)"><el-icon><Close /></el-icon></el-button>
                </el-card>
              </div>
              <div v-if="canAddMeal(type) && isSelectedDateValid" class="calendar-add-card" @click="showAddMeal(type)">+</div>
              <div v-if="!isSelectedDateValid" class="calendar-add-disabled">仅可分配未来膳食</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive, nextTick } from 'vue';
import eventBus from '@/util/eventBus'
import axios from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Close, Plus, Download, Robot } from '@element-plus/icons-vue';
import html2canvas from 'html2canvas';

// 左侧所有膳食管理
const meals = ref([]);
const stats = reactive({ totalCount: 0 });
const searchMealName = ref('');
const fileList = ref([]);
const previewImage = ref(null);
const addMealCardVisible = ref(false);
const mealForm = reactive({ mealName: '', price: 0.00, image: null });
const allMeals = ref([]);

const fetchMeals = async (name) => {
  try {
    const response = await axios.get('meal', { params: name ? { mealName: name } : {} });
    allMeals.value = response.data.data;
    meals.value = response.data.data;
  } catch (error) {
    console.error('获取食物列表失败:', error);
  }
};
const fetchStats = async () => {
  try {
    const response = await axios.get('meal/count');
    stats.totalCount = response.data.data.totalCount;
  } catch (error) {
    console.error('获取统计信息失败:', error);
  }
};
const triggerAddMealCard = () => {
  addMealCardVisible.value = true;
  fileList.value = [];
  mealForm.mealName = '';
  mealForm.price = 0.00;
  mealForm.image = null;
  previewImage.value = null;
};
const handleImageUpload = (file) => {
  const isImage = file.raw.type.includes('image');
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return;
  }
  fileList.value = [file];
  mealForm.image = file.raw;
  const reader = new FileReader();
  reader.onload = (e) => { previewImage.value = e.target.result; };
  reader.readAsDataURL(file.raw);
};
const submitAddMeal = () => {
  if (!mealForm.mealName || !mealForm.price || !mealForm.image) {
    ElMessage.error('请填写完整信息');
    return;
  }
  const formData = new FormData();
  formData.append('mealName', mealForm.mealName);
  formData.append('price', mealForm.price);
  formData.append('image', mealForm.image);
  axios.post('meal/add', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    .then((response) => {
      if (response.data.states === 200) {
        ElMessage.success('添加成功');
        addMealCardVisible.value = false;
        fetchMeals();
        fetchStats();
      } else {
        ElMessage.error('添加失败，请重试');
      }
    }).catch((error) => {
      console.error('添加失败:', error);
      ElMessage.error('添加失败，请重试');
    });
};
const cancelAddMeal = () => {
  addMealCardVisible.value = false;
  fileList.value = [];
  previewImage.value = null;
};
const confirmDelete = (mealId) => {
  ElMessageBox.confirm('确定要删除这个菜品吗？', '删除确认', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning',
  }).then(() => { deleteMeal(mealId); });
};
const deleteMeal = async (mealId) => {
  try {
    const response = await axios.delete(`meal/delete/${mealId}`);
    if (response.data.states === 200) {
      ElMessage.success('删除成功');
      fetchMeals(); fetchStats();
    } else {
      ElMessage.error('删除失败，请重试');
    }
  } catch (error) {
    console.error('删除菜品失败:', error);
    ElMessage.error('删除失败，请重试');
  }
};

// 右侧膳食日历相关
const selectedDate = ref(new Date());
const breakfastMeals = ref([]);
const lunchMeals = ref([]);
const dinnerMeals = ref([]);
const addMealToCalendarDialogVisible = ref(false);
const selectedMealId = ref(null);
const addMealType = ref('');
const availableMeals = ref([]);
const deleteConfirmDialogVisible = ref(false);
const mealToDeleteId = ref(null);
const mealToDeleteType = ref('');
const calendarContainer = ref(null);
const canAddBreakfast = computed(() => breakfastMeals.value.length < 12);
const canAddLunch = computed(() => lunchMeals.value.length < 12);
const canAddDinner = computed(() => dinnerMeals.value.length < 12);
const isSelectedDateValid = computed(() => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const selectedDay = new Date(selectedDate.value);
  selectedDay.setHours(0, 0, 0, 0);
  // 只能分配到今天及以前
  return selectedDay > today;
});

const showAddMeal = async (type) => {
  if (!isSelectedDateValid.value) {
    ElMessage.warning('仅可分配到今天及以前');
    return;
  }
  if ((type === 'breakfast' && breakfastMeals.value.length >= 12) ||
      (type === 'lunch' && lunchMeals.value.length >= 12) ||
      (type === 'dinner' && dinnerMeals.value.length >= 12)) {
    ElMessage.warning('每餐最多只能添加12个菜品');
    return;
  }
  addMealType.value = type;
  try {
    const response = await axios.get('mealcalendar/available-meals', {
      params: {
        date: formatDate(selectedDate.value),
        type: type
      },
    });
    availableMeals.value = response.data.data;
    addMealToCalendarDialogVisible.value = true;
  } catch (error) {
    console.error('获取可用菜品失败:', error);
  }
};
const addMealToCalendar = async () => {
  if (!selectedMealId.value) return;
  try {
    const type = addMealType.value;
    if ((type === 'breakfast' && breakfastMeals.value.length >= 12) ||
        (type === 'lunch' && lunchMeals.value.length >= 12) ||
        (type === 'dinner' && dinnerMeals.value.length >= 12)) {
      ElMessage.warning('每餐最多只能添加12个菜品');
      return;
    }
    const response = await axios.post('mealcalendar/add', null, {
      params: {
        mealId: selectedMealId.value,
        date: formatDate(selectedDate.value),
        type: addMealType.value,
      },
    });
    if (response.data.states === 200) {
      addMealToCalendarDialogVisible.value = false;
      selectedMealId.value = null;
      await loadMeals();
    } else {
      ElMessage.error(response.data.message || '添加失败');
    }
  } catch (error) {
    console.error('添加菜品失败:', error);
    ElMessage.error('添加菜品失败');
  }
};
const loadMeals = async () => {
  try {
    const formattedDate = formatDate(selectedDate.value);
    // 获取早餐数据
    const breakfastResponse = await axios.get('mealcalendar/by-date-type', {
      params: { date: formattedDate, type: 'breakfast' },
    });
    breakfastMeals.value = breakfastResponse.data.data;
    // 获取午餐数据
    const lunchResponse = await axios.get('mealcalendar/by-date-type', {
      params: { date: formattedDate, type: 'lunch' },
    });
    lunchMeals.value = lunchResponse.data.data;
    // 获取晚餐数据
    const dinnerResponse = await axios.get('mealcalendar/by-date-type', {
      params: { date: formattedDate, type: 'dinner' },
    });
    dinnerMeals.value = dinnerResponse.data.data;
    // 获取所有菜品的详细信息
    const allMealIds = [
      ...new Set([
        ...breakfastMeals.value.map((meal) => meal.mealId),
        ...lunchMeals.value.map((meal) => meal.mealId),
        ...dinnerMeals.value.map((meal) => meal.mealId),
      ]),
    ];
    const detailsPromises = allMealIds.map((mealId) => getMealDetails(mealId));
    const details = await Promise.all(detailsPromises);
    const detailsMap = new Map();
    details.forEach((detail) => {
      if (detail) detailsMap.set(detail.mealId, detail);
    });
    breakfastMeals.value = breakfastMeals.value.map((meal) => {
      const detail = detailsMap.get(meal.mealId);
      return { ...meal, mealName: detail ? detail.mealName : undefined, price: detail ? detail.price : undefined, image: detail ? detail.image : undefined };
    });
    lunchMeals.value = lunchMeals.value.map((meal) => {
      const detail = detailsMap.get(meal.mealId);
      return { ...meal, mealName: detail ? detail.mealName : undefined, price: detail ? detail.price : undefined, image: detail ? detail.image : undefined };
    });
    dinnerMeals.value = dinnerMeals.value.map((meal) => {
      const detail = detailsMap.get(meal.mealId);
      return { ...meal, mealName: detail ? detail.mealName : undefined, price: detail ? detail.price : undefined, image: detail ? detail.image : undefined };
    });
  } catch (error) {
    console.error('加载膳食数据失败:', error);
  }
};
const getMealDetails = async (mealId) => {
  try {
    const response = await axios.get(`/meal/${mealId}`);
    return response.data.data;
  } catch (error) {
    console.error('获取菜品详细信息失败:', error);
    return null;
  }
};
const onDragStart = (meal) => {
  event.dataTransfer.setData('mealId', meal.mealId);
};
const onDrop = async (type) => {
  if (!isSelectedDateValid.value) {
    ElMessage.warning('仅可分配未来膳食');
    return;
  }
  let mealList = type === 'breakfast' ? breakfastMeals.value : type === 'lunch' ? lunchMeals.value : dinnerMeals.value;
  if (mealList.length >= 12) {
    ElMessage.warning('每餐最多只能添加12个菜品');
    return;
  }
  const mealId = event.dataTransfer.getData('mealId');
  if (!mealId) return;
  if (mealList.some(m => m.mealId == mealId)) {
    ElMessage.warning('该餐已存在此菜品');
    return;
  }
  try {
    const response = await axios.post('mealcalendar/add', null, {
      params: {
        mealId: mealId,
        date: formatDate(selectedDate.value),
        type: type,
      },
    });
    if (response.data.states === 200) {
      await loadMeals();
    } else {
      ElMessage.error(response.data.message || '添加失败');
    }
  } catch (error) {
    ElMessage.error('添加菜品失败');
  }
};
const formatDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};
const exportToImage = async () => {
  if (!calendarContainer.value) return;
  try {
    const canvas = await html2canvas(calendarContainer.value, { scale: 2, backgroundColor: '#ffffff', logging: false, useCORS: true });
    const imageUrl = canvas.toDataURL('image/png');
    const dateStr = formatDate(selectedDate.value).replace(/-/g, '');
    const fileName = `${dateStr}_膳食安排.png`;
    const link = document.createElement('a');
    link.href = imageUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出图片失败:', error);
    ElMessage.error('导出失败: ' + error.message);
  }
};

// 计算菜品卡片两两一行
const filteredMealRows = computed(() => {
  const rows = [];
  let arr = [...meals.value];
  if (addMealCardVisible.value) arr = [{ temp: true }, ...arr];
  for (let i = 0; i < arr.length; i += 2) {
    rows.push(arr.slice(i, i + 2));
  }
  return rows;
});
// 右侧三餐分区映射
const mealSections = computed(() => ({
  breakfast: breakfastMeals.value,
  lunch: lunchMeals.value,
  dinner: dinnerMeals.value
}));
const mealSectionTitle = {
  breakfast: '早餐',
  lunch: '午餐',
  dinner: '晚餐'
};
const canAddMeal = (type) => {
  if (type === 'breakfast') return breakfastMeals.value.length < 12;
  if (type === 'lunch') return lunchMeals.value.length < 12;
  if (type === 'dinner') return dinnerMeals.value.length < 12;
  return false;
};

const onSearch = () => {
  fetchMeals(searchMealName.value.trim());
};

// 左侧菜品管理删除
const deleteMealFromList = async (mealId) => {
  try {
    const response = await axios.delete(`meal/delete/${mealId}`);
    if (response.data.states === 200) {
      ElMessage.success('删除成功');
      fetchMeals();
      fetchStats();
    } else {
      ElMessage.error('删除失败，请重试');
    }
  } catch (error) {
    console.error('删除菜品失败:', error);
    ElMessage.error('删除失败，请重试');
  }
};

const confirmDeleteFromList = (mealId) => {
  ElMessageBox.confirm('确定要删除这个菜品吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    deleteMealFromList(mealId);
  });
};

// 右侧日历删除
const deleteMealFromCalendar = async (mealId, type) => {
  try {
    const formattedDate = formatDate(selectedDate.value);
    const response = await axios.post(`mealcalendar/delete?mealId=${mealId}&date=${formattedDate}&type=${type}`);
    if (response.data.states === 200) {
      ElMessage.success('菜品删除成功');
      await loadMeals();
    } else {
      ElMessage.error('删除菜品失败');
    }
  } catch (error) {
    console.error('删除菜品失败:', error);
    ElMessage.error('删除菜品失败');
  }
};

const confirmDeleteFromCalendar = (mealId, type) => {
  ElMessageBox.confirm('确定要删除这个菜品吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    deleteMealFromCalendar(mealId, type);
  });
};

onMounted(() => {
  fetchMeals();
  fetchStats();
  loadMeals();
});
</script>

<style scoped>
.meal-calendar-outer {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f7faff;
  height: 82.5vh;
}
.meal-calendar-main {
  display: flex;
  height: 80vh;
  width: 92vw;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.06);
  overflow: hidden;
}
.meal-list-panel {
  width: 370px;
  background: #fafdff;
  border-right: 1px solid #e0e7ef;
  padding: 24px 0 0 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.meal-stats-bar {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  font-size: 20px;
  font-weight: bold;
  color: #1976d2;
  padding: 0 0px 8px 24px;
  margin-bottom: 6px;
}
.meal-stats-text {
  font-size: 18px;
  color: #1976d2;
}
.meal-stats-num {
  font-size: 22px;
  color: #409eff;
  margin-left: 6px;
}
.meal-action-bar {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  padding: 0 24px 0 24px;
  margin-bottom: 10px;
}
.meal-search-input {
  width: 140px;
  border-radius: 18px;
  background: #f0f7ff;
  border: 1px solid #e0e7ef;
  margin-right: 10px;
}
.meal-search-btn {
  background: #e3eaf3 !important;
  color: #333 !important;
  border-radius: 18px !important;
  font-weight: bold !important;
  border: none !important;
  box-shadow: none !important;
}
.meal-add-btn {
  background: #d2f5e3 !important;
  color: #333 !important;
  border-radius: 18px !important;
  font-weight: bold !important;
  border: none !important;
  box-shadow: none !important;
}
.export-btn {
  background: #e3eaf3 !important;
  color: #333 !important;
  border-radius: 18px !important;
  font-weight: bold !important;
  border: none !important;
  box-shadow: none !important;
}
.el-button--primary {
  background: linear-gradient(90deg, #43c59e 0%, #6be6b4 100%) !important;
  border: none !important;
  color: #fff !important;
}
.meal-list-scroll {
  height: 60vh;
  width: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  margin-top: 10px;
  padding: 0 18px;
}
.meal-card-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 18px;
}
.meal-card-wrap {
  width: 48%;
  min-width: 160px;
  max-width: 210px;
  display: flex;
  justify-content: center;
}
.meal-card {
  position: relative;
  height: 150px;
  width: 100%;
  background: linear-gradient(135deg, #f5f5f5 0%, #fafafa 100%);
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(74,144,226,0.06);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: box-shadow 0.2s, background 0.2s;
  border: 2px solid transparent;
}
.meal-card.editing {
  border: 2px dashed #409eff;
  background: #fafafa;
  box-shadow: none;
  cursor: default;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  height: 200px;
  min-width: 220px;
  max-width: 220px;
  padding: 16px 12px 10px 12px;
  position: relative;
}
.edit-upload-row {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 10px;
}
.meal-image-placeholder {
  width: 60px;
  height: 60px;
  background: #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #b0c4de;
  font-size: 15px;
  text-align: center;
  margin-bottom: 4px;
}
.preview-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 4px;
}
.edit-input {
  width: 100%;
  margin-bottom: 10px;
}
.edit-btns {
  display: flex;
  gap: 8px;
  justify-content: center;
  margin-top: 8px;
}
.card-front {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.meal-image-square {
  width: 60px;
  height: 60px;
  object-fit: cover;
  display: block;
  border-radius: 8px;
}
.meal-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 2px;
}
.meal-price {
  font-size: 14px;
  color: #1976d2;
}
.delete-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  cursor: pointer;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2;
  transition: background-color 0.3s;
}
.delete-btn:hover {
  background-color: #ff4d4f;
  color: white;
}
.delete-btn .el-icon {
  font-size: 14px;
}
.calendar-panel {
  flex: 1;
  padding: 10px 40px;
  overflow-y: auto;
  background: #f7faff;
  display: flex;
  flex-direction: column;
}
.calendar-header {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
}
.calendar-meal-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
  width: 100%;
}
.calendar-meal-section {
  background: linear-gradient(90deg, #fafafa 0%, #f5f5f5 100%);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(74,144,226,0.04);
  padding: 18px 24px 18px 24px;
  margin-bottom: 10px;
}
.calendar-meal-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}
.calendar-meal-list {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
}
.calendar-meal-card-wrap {
  width: 140px;
  display: flex;
  justify-content: center;
}
.calendar-meal-card {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #f5f5f5 0%, #fafafa 100%);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(74,144,226,0.06);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}
.calendar-delete-btn {
  position: absolute;
  top: 5px;
  right: 5px;
  width: 18px;
  height: 18px;
  background: #fff;
  color: #ff4d4f;
  border: none;
  box-shadow: 0 2px 8px rgba(255,77,79,0.08);
  z-index: 10;
}
.calendar-add-card {
  width: 120px;
  height: 120px;
  text-align: center;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  color: #409eff;
  border: 1px dashed #409eff;
  font-size: 32px;
  font-weight: bold;
  background: #fafafa;
  border-radius: 12px;
}
.calendar-add-disabled {
  color: #bbb;
  font-size: 14px;
  margin-left: 18px;
  align-self: center;
  margin-top: 10px;
}
.add-meal-card {
  border: 2px dashed #409eff;
  background: #fafafa;
  box-shadow: none;
  cursor: default;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  height: 220px;
  min-width: 240px;
  max-width: 240px;
  margin-left:200px;
  position: relative;
}
.add-meal-upload-row {
  width: 70px;
  height: 70px;
  margin-bottom: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;

}
.add-meal-image-placeholder {
  width: 70px;
  height: 70px;
  background: #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #b0c4de;
  font-size: 15px;
  text-align: center;
  margin-bottom: 4px;
  margin-left: 120px;
}
.add-meal-preview-image {
  width: 70px;
  height: 70px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 4px;
  margin-left: 120px;
}
.add-meal-input {
  width: 100%;
  margin-bottom: 10px;
}
.add-meal-btns {
  display: flex;
  gap: 8px;
  justify-content: center;
  margin-top: 8px;
}
</style>