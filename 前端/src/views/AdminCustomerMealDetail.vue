<template>
  <div class="container">
    <!-- 顶部标题栏 -->
    <div class="header">
      <el-date-picker
        v-model="selectedDate"
        type="date"
        placeholder="选择日期"
        @change="fetchMealCalendar"
        style="width: 200px"
      />
      <div class="header-right">
        <el-button type="primary" @click="showAddMealDialog = true" v-if="isSelectedDateValid">添加膳食选项</el-button>
        <div class="total-price">
          总计: {{ totalPrice }} 元
        </div>
      </div>
    </div>

    <!-- 三餐内容区域 -->
    <div class="meals-container">
      <!-- 早餐部分 -->
      <el-card class="meal-section">
        <template #header>
          <div class="clearfix">
            <span>早餐</span>
          </div>
        </template>
        <div class="meal-items">
          <div class="meal-item" v-for="(meal, index) in selectedMeals.breakfast" :key="index">
            <div class="meal-info">
              {{ meal.mealName }}: {{ meal.price }}元/份 备注：{{ meal.info }}
            </div>
            <el-button type="danger" size="small" @click="removeMeal(meal)" v-if="isSelectedDateValid">删除</el-button>
          </div>
        </div>
      </el-card>

      <!-- 午餐部分 -->
      <el-card class="meal-section">
        <template #header>
          <div class="clearfix">
            <span>午餐</span>
          </div>
        </template>
        <div class="meal-items">
          <div class="meal-item" v-for="(meal, index) in selectedMeals.lunch" :key="index">
            <div class="meal-info">
              {{ meal.mealName }}: {{ meal.price }}元/份 备注：{{ meal.info }}
            </div>
<el-button type="danger" size="small" @click="removeMeal(meal)" v-if="isSelectedDateValid">删除</el-button>
          </div>
        </div>
      </el-card>

      <!-- 晚餐部分 -->
      <el-card class="meal-section">
        <template #header>
          <div class="clearfix">
            <span>晚餐</span>
          </div>
        </template>
        <div class="meal-items">
          <div class="meal-item" v-for="(meal, index) in selectedMeals.dinner" :key="index">
            <div class="meal-info">
              {{ meal.mealName }}    :    {{ meal.price }}  元/份    备注：{{ meal.info }}
            </div>
<el-button type="danger" size="small" @click="removeMeal(meal)" v-if="isSelectedDateValid">删除</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 添加膳食选项的对话框 -->
    <el-dialog v-model="showAddMealDialog" title="添加膳食选项">
      <el-form ref="mealForm" :model="newMeal" label-width="80px">
<el-form-item label="餐食类型">
  <el-select v-model="newMeal.type" placeholder="请选择餐食类型" @change="fetchMealsByType">
    <el-option label="早餐" value="breakfast" />
    <el-option label="午餐" value="lunch" />
    <el-option label="晚餐" value="dinner" />
  </el-select>
</el-form-item>
<el-form-item label="餐食名称">
  <el-select v-model="newMeal.calendarId" placeholder="请选择餐食名称">
    <el-option
      v-for="meal in availableMeals"
      :key="meal.calendarId"
      :label="meal.mealName"
      :value="meal.calendarId"
    />
  </el-select>
</el-form-item>
        <el-form-item label="价格">
          <el-input v-model="newMeal.price" placeholder="请输入价格" type="number" disabled/>
        </el-form-item>
        <el-form-item label="特殊需求">
          <el-input v-model="newMeal.info" placeholder="请输入特殊需求" type="textarea" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddMealDialog = false">取消</el-button>
          <el-button type="primary" @click="addMeal">确认添加</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import { ElMessage,ElMessageBox } from 'element-plus';
const route = useRoute();

// 格式化日期为 yyyy-MM-dd
const formatDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const selectedDate = ref(new Date());
const showAddMealDialog = ref(false);
const newMeal = reactive({
  time: '',
  customerId: '',
  info: '',
  calendarId:''
});

const selectedMeals = reactive({
  breakfast: [],
  lunch: [],
  dinner: []
});

const totalPrice = computed(() => {
  return Object.values(selectedMeals).flat().reduce((sum, meal) => sum + (meal.price || 0), 0);
});

const removeMeal = (meal) => {

    axios.delete('customermealcalendar/delete-meal', {
      params: {
        customerId: route.query.customerId,
        calendarId: meal.calendarId,
        date: formatDate(selectedDate.value)
      }
    }).then(response => {
        ElMessage.success('删除成功'); // 提示删除成功
    fetchMealCalendar()
    })
  };

const addMeal = () => {
  if (newMeal.calendarId) {
    // 调用后端添加接口
    axios.post('customermealcalendar/add-meal', {
      customerId: route.query.customerId,
      calendarId: newMeal.calendarId,
      time: formatDate(selectedDate.value),
      info: newMeal.info,
    }).then(response => {
      if (response.data.states==200) {
        ElMessage.success('添加成功'); 
        newMeal.calendarId = '';
        newMeal.info = '';
        showAddMealDialog.value = false;
        fetchMealCalendar()
      }
    });
  }
  
};

const fetchMealCalendar = () => {
    selectedMeals.breakfast=''
    selectedMeals.lunch=''
    selectedMeals.dinner=''
  // 调用后端获取接口
  axios.get('customermealcalendar/get-meals', {
    params: {
      customerId: route.query.customerId,
      time: formatDate(selectedDate.value)
    }
  }).then(response => {
    if (response.data.states==200) {
      const meals = response.data.data;
      selectedMeals.breakfast = meals.filter(meal => meal.type === 'breakfast');
      selectedMeals.lunch = meals.filter(meal => meal.type === 'lunch');
      selectedMeals.dinner = meals.filter(meal => meal.type === 'dinner');
    }
  });
  fetchMealsByType()
};

const availableMeals = ref([]);

const fetchMealsByType = () => {
  if (newMeal.type) {
    axios.get('mealcalendar/get-meals-by-type', {
      params: {
        date: formatDate(selectedDate.value),
        type: newMeal.type
      }
    }).then(response => {
      if (response.data) {
        availableMeals.value = response.data;
      }
    });
  }
};

watch(() => newMeal.mealId, (newVal) => {
  if (newVal) {
    const selectedMeal = availableMeals.value.find(meal => meal.mealId === newVal);
    if (selectedMeal) {
      newMeal.price = selectedMeal.price;
    }
  }
});

watch(() => newMeal.calendarId, (newVal) => {
  if (newVal) {
    const selectedMeal = availableMeals.value.find(meal => meal.calendarId === newVal);
    if (selectedMeal) {
      newMeal.price = selectedMeal.price;
    }
  }
});

fetchMealCalendar();

// 判断选择的日期是否大于或等于当前日期
const isSelectedDateValid = computed(() => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const selectedToday = new Date(selectedDate.value);
  selectedToday.setHours(0, 0, 0, 0);
  return selectedToday >= today;
});
</script>

<style scoped>
.container {
  max-width: 100%;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-price {
  font-size: 18px;
  font-weight: bold;
  color: #e74c3c;
}

.meals-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  overflow-y: auto; /* 水平溢出时显示滚动条 */
}

.meal-section {
  flex: 1;
  min-width: 300px;
}

.meal-items {
  margin-top: 10px;
}

.meal-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed #ddd;
}

.meal-info {
  flex: 1;
}
</style>