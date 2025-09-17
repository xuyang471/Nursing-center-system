<template>
  <div class="customer-management-container">
    <!-- 搜索文章导航栏 -->
    <div style="margin-top: 20px;"></div>
    <!-- 搜索建议功能 -->
    <div class="search-container">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入客户姓名"
            clearable
            style="width: 280px; height: 40px; font-size: 14px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon style="margin-right: 8px"><Search /></el-icon>搜索
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button @click="handleReset">
            <el-icon style="margin-right: 8px"><RefreshRight /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 客户表格 -->
    <div class="table-container">
      <el-table
        :data="tableData"
        style="width: 100%"
      >
        <el-table-column label="序号" prop="customerId" />
        <el-table-column label="姓名" prop="name" />
        <el-table-column label="年龄" prop="age" />
        <el-table-column label="性别">
          <!-- 使用自定义模板来转换性别显示 -->
          <template #default="scope">
            {{ formatGender(scope.row.gender) }}
          </template>
        </el-table-column>
        <el-table-column label="楼栋号" prop="building" />
        <el-table-column label="联系电话" prop="tel" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
              size="small"
              type="primary"
              @click="configureMeals(scope.row)"
            >
              <el-icon style="margin-right: 5px"><Setting /></el-icon>配置膳食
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { Search, RefreshRight, Setting } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';

const router = useRouter();

const searchForm = ref({
  name: ''
});
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);


const formatGender = (gender) => {
  return gender === 'M' ? '男性' : gender === 'F' ? '女性' : '未知';
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCustomerData();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerData();
};

const loadCustomerData = () => {
  tableData.value = '';
  axios.get('/customer/search', {
    params: {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchForm.value.name,
      status:1
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      const data = response.data.data;
      tableData.value = data;
      total.value = response.data.total;
    } else {
      ElMessage.error('加载数据失败: ' + response.data.msg);
    }
  })
  .catch(error => {
    ElMessage.error('加载数据失败: ' + error.message);
  });
};

const handleSearch = () => {
  currentPage.value = 1;
  loadCustomerData();
};

const handleReset = () => {
  searchForm.value.name = '';
  currentPage.value = 1;
  loadCustomerData();
};

const configureMeals = (row) => {
  router.push({
    path: '/admin/customer-meal-config',
    query: {
      customerId: row.customerId
    }
  });
};

onMounted(() => {
  loadCustomerData();
});
</script>

<style scoped>
.search-form {
  display: flex;
  align-items: center;
}

:deep(.el-form-item) {
  margin-right: 10px;
}

.table-container {
  margin-bottom: 20px;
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

:deep(.el-table th) {
  text-align: center !important;
  background-color: #f5f5f5;
}

:deep(.el-table td) {
  text-align: center !important;
  padding: 8px 0;
}
</style>