<template>
  <div class="customer-level-main">
    <!-- 左侧客户卡片区 -->
    <div class="customer-list-panel">
      <div class="customer-search-bar">
        <el-input
          v-model="searchName"
          placeholder="搜索客户姓名"
          clearable
          @keyup.enter="handleSearch"
          style="width: 220px; margin-bottom: 18px;"
        >
          <template #append>
            <el-button icon="el-icon-search" @click="handleSearch"></el-button>
          </template>
        </el-input>
      </div>
      <div class="customer-card"
           v-for="item in tableData"
           :key="item.customerId"
           :class="{active: item.customerId === selectedCustomer?.customerId}"
           @click="selectCustomer(item)">
        <img class="avatar" :src="item.image ? (item.image.startsWith('http') ? item.image : baseUrl + item.image) : defaultAvatar" alt="头像" />
        <div class="info">
          <div class="name-row">
            <span class="name">{{ item.name }}</span>
            <span class="tel"><el-icon style="color:#409EFF;margin-right:2px;"><Phone /></el-icon>{{ item.tel }}</span>
          </div>
          <div class="level"> <el-icon style="color:#4a90e2;margin-right:4px"><Medal /></el-icon>{{ getLevelName(item.levelId) }} </div>
        </div>
      </div>
      <div class="customer-pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5]"
          :background="true"
          layout="total, prev, pager, next"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    <!-- 右侧护理项目配置区 -->
    <div class="project-config-panel">
      <div v-if="selectedCustomer">
        <template v-if="selectedCustomer.levelId">
          <el-alert
            title="已设置护理级别，如需更换请先移除当前护理级别。注意：移除后，原有项目无法使用，请谨慎操作！"
            type="warning"
            show-icon
            style="margin-bottom: 18px;"
          />
          <div class="level-info-block">
            <div class="level-title">护理级别：{{ getLevelName(selectedCustomer.levelId) }}</div>
            <el-button type="danger" @click="handleRemoveLevel(selectedCustomer)" style="margin-top: 24px;">移除护理级别</el-button>
          </div>
        </template>
        <template v-else>
          <el-card shadow="hover">
            <template #header>
              <span>护理项目配置 - {{ selectedCustomer.name }}</span>
            </template>
            <el-form :model="levelForm" ref="levelFormRef" label-width="120px" style="margin-bottom: 16px;">
              <el-form-item label="护理级别" prop="levelId">
                <el-select v-model="levelForm.levelId" placeholder="请选择护理级别" style="width: 50%;" @change="loadLevelProjects">
                  <el-option v-for="level in levelOptions" :key="level.levelId" :label="level.levelName" :value="level.levelId" />
                </el-select>
              </el-form-item>
            </el-form>
            <el-table :data="levelProjects" style="width: 80%; margin-bottom: 16px;">
              <el-table-column label="项目名称" prop="projectName">
                <template #default="scope">
                  <el-icon style="color:#4caf50;margin-right:4px"><Collection /></el-icon>{{ scope.row.projectName }}
                </template>
              </el-table-column>
              <el-table-column label="单价">
                <template #default="scope">
                  <el-icon style="color:#ff9800;margin-right:4px"><Coin /></el-icon>{{ scope.row.money }} 元/次
                </template>
              </el-table-column>
              <el-table-column label="周期（天数）" prop="cycle" >
                <template #default="scope">
                  <el-icon style="color:#00bcd4;margin-right:4px"><Timer /></el-icon>{{ scope.row.cycle }}
                </template>
              </el-table-column>
              <el-table-column label="周期护理频次" prop="num">
                <template #default="scope">
                  <el-icon style="color:#e91e63;margin-right:4px"><Finished /></el-icon>{{ scope.row.num }}
                </template>
              </el-table-column>
              <el-table-column label="购买套餐数量" width="190px" >
                <template #default="scope">
                  <el-icon style="color:#1976d2;margin-right:4px"><Box /></el-icon>
                  <el-input-number v-model="scope.row.packageCount" :min="1" @change="updateTotalPrice"style="width: 80%;" />
                </template>
              </el-table-column>
              <el-table-column label="项目到期时间" width="200px">
                <template #default="scope">
                  <el-icon style="color:#faad14;margin-right:4px"><Calendar /></el-icon>
                  <el-date-picker
                    v-model="scope.row.deadline"
                    type="date"
                    placeholder="选择项目到期时间"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                    style="width: 80%;"
                  />
                </template>
              </el-table-column>
            </el-table>
            <div class="total-price">
              总价合计：<span style="color:#1976d2;">{{ totalPrice }} 元</span>
              <el-button type="primary" class="save-btn" @click="submitLevelSetting">
                <el-icon style="margin-right:4px"><Check /></el-icon>保存配置
              </el-button>
            </div>
          </el-card>
        </template>
      </div>
      <div v-else class="empty-tip">请选择左侧客户进行护理项目配置</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue';
import axios from 'axios';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, RefreshRight, Delete, Edit, Plus, Check, Collection, Coin, Timer, Finished, Box, Calendar, Phone, Medal } from '@element-plus/icons-vue';

const baseUrl = 'http://localhost:9000';
const defaultAvatar = '';
const tableData = ref([]);
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);
const levelOptions = ref([]);
const selectedCustomer = ref(null);
const levelForm = ref({ customerId: null, levelId: null });
const levelFormRef = ref(null);
const levelProjects = ref([]);
const searchName = ref('');

// 总价合计：单价*总次数
const totalPrice = computed(() => {
  return levelProjects.value.reduce((sum, project) => {
    return sum + (project.money * (project.packageCount || 1) * (project.num || 1));
  }, 0);
});

const getLevelName = (levelId) => {
  if (!levelId) return '未设置';
  const level = levelOptions.value.find(l => l.levelId === levelId);
  return level ? level.levelName : '未知';
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  loadCustomerData();
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
  loadCustomerData();
};

const handleSearch = () => {
  currentPage.value = 1;
  loadCustomerData();
};

const loadCustomerData = () => {
  axios.get('/customer/type', {
    params: {
      current: currentPage.value,
      pageSize: pageSize.value,
      name: searchName.value
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      tableData.value = [...response.data.data].reverse();
      total.value = response.data.total;
      // 自动选中第一个客户
      
        selectCustomer(tableData.value[0]);
      
    } else {
      ElMessage.error('加载数据失败: ' + response.data.msg);
    }
  })
  .catch(error => {
    ElMessage.error('加载数据失败: ' + error.message);
  });
};

const loadLevelOptions = () => {
  axios.get('/nursinglevel/search', { params: { status: 1 } })
    .then(response => {
      if (response.data.states === 200) {
        levelOptions.value = response.data.data;
      } else {
        ElMessage.error('加载护理级别失败: ' + response.data.msg);
      }
    })
    .catch(error => {
      ElMessage.error('加载护理级别失败: ' + error.message);
    });
};

const selectCustomer = (item) => {
  selectedCustomer.value = item;
  levelForm.value = { customerId: item.customerId, levelId: null };
  levelProjects.value = [];
};

const loadLevelProjects = (levelId) => {
  axios.get('/levelproject/page', {
    params: {
      current: 1,
      pageSize: 100,
      levelId: levelId
    }
  })
  .then(response => {
    if (response.data.states === 200) {
      const today = new Date();
      const expiryDate = new Date(today);
      expiryDate.setMonth(today.getMonth() + 3);
      levelProjects.value = response.data.data.data.map(project => ({
        ...project,
        packageCount: 1,
        buyTime: formatDateWithTime(today),
        deadline: formatDate(expiryDate),
      }));
    } else {
      ElMessage.error('加载护理级别项目失败: ' + response.data.msg);
    }
  })
  .catch(error => {
    ElMessage.error('加载护理级别项目失败: ' + error.message);
  });
};

const formatDateWithTime = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};
const formatDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const updateTotalPrice = () => {
  // 触发computed自动更新
};

const handleRemoveLevel = (row) => {
  ElMessageBox.confirm(
    `确定要移除客户 ${row.name} 的护理级别吗？该操作将会删掉客户的所有购买情况，请谨慎操作`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      axios.put('/customer/removeLevel', { customerId: row.customerId })
        .then(() => {
          axios.post(`/customerproject/remove?customerId=${row.customerId}`)
            .then(response => {
              if (response.data.states === 200) {
                ElMessage.success('移除护理级别成功');
                loadCustomerData();
              } else {
                ElMessage.error('移除护理级别失败: ' + response.data.msg);
              }
            })
            .catch(error => {
              ElMessage.error('移除护理级别失败: ' + error.message);
            });
        });
    })
    .catch(() => {
      ElMessage.info('已取消移除');
    });
};

const submitLevelSetting = () => {
  levelFormRef.value.validate((valid) => {
    if (valid) {
      const customerProjects = levelProjects.value.map(project => {
        const buyTime = project.buyTime ? new Date(project.buyTime) : new Date();
        const deadline = project.deadline ? new Date(project.deadline) : new Date();
        if (!project.deadline) deadline.setMonth(deadline.getMonth() + 3);
        return {
          customerId: levelForm.value.customerId,
          projectId: project.projectId,
          remaining: project.packageCount * project.num, // 总次数=购买套数*周期护理频次
          buyTime: buyTime.toISOString(),
          deadline: deadline.toISOString(),
          status: 1,
          levelId: levelForm.value.levelId
        };
      });
      axios.post('/customer/setLevel', levelForm.value)
        .then(response => {
          if (response.data.states === 200) {
            axios.post('/customerproject/add', customerProjects)
              .then(response => {
                if (response.data.states === 200) {
                  ElMessage.success('设置护理级别和购买项目成功');
                  loadCustomerData();
                } else {
                  ElMessage.error('提交购买项目失败: ' + response.data.msg);
                }
              })
              .catch(error => {
                ElMessage.error('提交购买项目失败: ' + error.message);
              });
          } else {
            ElMessage.error('设置护理级别失败: ' + response.data.msg);
          }
        })
        .catch(error => {
          ElMessage.error('设置护理级别失败: ' + error.message);
        });
    }
  });
};

onMounted(() => {
  loadCustomerData();
  loadLevelOptions();
});
</script>

<style scoped>
.customer-level-main {
  display: flex;
  height: 82.5vh;
  background: #f7faff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.04);

}
.customer-list-panel {
  width: 320px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  padding: 24px 0 0 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.customer-search-bar {
  width: 100%;
  display: flex;
  justify-content: center;
  margin-bottom: 6px;
}
.customer-search-bar :deep(.el-input__wrapper) {
  border-radius: 20px 0 0 20px !important;
}
.customer-search-bar :deep(.el-input-group__append) {
  background: #409EFF;
  color: #fff;
  border-radius: 0 20px 20px 0 !important;
  padding: 0 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
}
.customer-search-bar :deep(.el-input-group__append .el-icon) {
  font-size: 18px;
}
.customer-card {
  width: 260px;
  background: #f8f9fa;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  padding: 16px 18px;
  cursor: pointer;
  transition: box-shadow 0.2s, background 0.2s, border 0.2s;
  border: 2px solid #e0e0e0;
}
.customer-card.active {
  border: 2px solid #FFD666;
  background: #fffbe6;
}
.customer-card .avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: 16px;
  object-fit: cover;
  background: #e0e7ef;
}

  .customer-card .info {
  flex: 1;
}
.customer-card .name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.customer-card .name {
  font-size: 17px;
  font-weight: bold;
  color: #333;
  text-align: left;
}
.customer-card .tel {
  font-size: 14px;
  color: #888;
  margin-left: 10px;
  text-align: right;
  flex-shrink: 0;
}
.customer-card .level {
  font-size: 14px;
  color: #4a90e2;
  margin-top: 4px;
  display: flex;
  align-items: center;
  text-align: left;
}
.customer-pagination {
  margin-top: auto;
  padding-bottom: 24px;
}
.project-config-panel {
  padding: 10px 10px;
  width: 1200px;
  overflow-y: auto;
  overflow-x: hidden;
  background: #f7faff;
}
.empty-tip {
  color: #aaa;
  font-size: 18px;
  text-align: center;
  margin-top: 120px;
}
.level-info-block {
  background: #fffbe6;
  border: 1px solid #ffe58f;
  border-radius: 10px;
  padding: 32px 40px;
  margin-top: 32px;
  text-align: center;
}
.level-title {
  font-size: 18px;
  font-weight: bold;
  color: #faad14;
  margin-bottom: 18px;
}
:deep(.el-card) {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  width: 1200px;
}
:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
  font-size: 16px;
  width: 100%;
  min-width: 0;
}
:deep(.el-table th) {
  background: #eaf6ff !important;
  color: #1976d2 !important;
  font-weight: bold;
  font-size: 16px;
  border-bottom: 1.5px solid #eaf6ff !important;
  padding: 14px 0 14px 12px;
  text-align: center !important;
}
:deep(.el-table thead th:first-child) {
  border-top-left-radius: 12px;
}
:deep(.el-table thead th:last-child) {
  border-top-right-radius: 12px;
}
:deep(.el-table td) {
  background: #fff !important;
  font-size: 15px;
  border-bottom: 1px solid #f4f8ff !important;
  padding: 14px 0 14px 12px;
  text-align: center !important;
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
.total-price {
  margin-top: 12px;
  text-align: left;
  margin-bottom: 10px;
  font-size: 18px;
  font-weight: bold;
  color: #1976d2;
  border-top: 1px solid #f0f0f0;
  padding-top: 8px;
  margin-right: 8px;
}
:deep(.el-button.save-btn) {
  background: #409EFF !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 16px;
  padding: 0 22px;
  margin-left: 16px;
  transition: background 0.2s;
}
:deep(.el-button.save-btn:hover) {
  background: #66b1ff !important;
}
</style>