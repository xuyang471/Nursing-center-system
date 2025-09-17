<template>
  <div class="bed-management-container">
    <div style="display: flex; flex-direction: row; height: 100%;">
      <!-- 左侧统计信息和图表 -->
      <div style="width: 50%; padding: 10px; box-sizing: border-box; display: flex; flex-direction: column; gap: 20px;">
        <!-- 统计信息卡片 -->
        <div class="stats-row">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card class="stats-card" style="height: 120px;">
                <div class="stats-content">
                  <div class="stats-number-wrap">
                    <span class="stats-number">{{ totalBeds }}</span>
                    <span class="stats-icon stats-icon-total"><el-icon><i class="el-icon-s-home"></i></el-icon></span>
                  </div>
                  <div class="stats-label">总床位</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card free" style="height: 120px;">
                <div class="stats-content">
                  <div class="stats-number-wrap">
                    <span class="stats-number">{{ freeBeds }}</span>
                    <span class="stats-icon stats-icon-free"><el-icon><i class="el-icon-user"></i></el-icon></span>
                  </div>
                  <div class="stats-label">空闲床位</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card busy" style="height: 120px;">
                <div class="stats-content">
                  <div class="stats-number-wrap">
                    <span class="stats-number">{{ busyBeds }}</span>
                    <span class="stats-icon stats-icon-busy"><el-icon><i class="el-icon-user-solid"></i></el-icon></span>
                  </div>
                  <div class="stats-label">占用床位</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card out" style="height: 120px;">
                <div class="stats-content">
                  <div class="stats-number-wrap">
                    <span class="stats-number">{{ outBeds }}</span>
                    <span class="stats-icon stats-icon-out"><el-icon><i class="el-icon-truck"></i></el-icon></span>
                  </div>
                  <div class="stats-label">外出床位</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
        <!-- 床位统计图 -->
        <div class="chart-card">
          <div ref="chartRef" class="chart-box"></div>
          <div ref="chartRef2" class="chart-box"></div>
        </div>
      </div>
      <!-- 右侧楼层和床位选择 -->
      <div style="width: 50%; padding: 10px; box-sizing: border-box; display: flex; flex-direction: column; gap: 20px;">
        <!-- 楼层选择器 -->
        <div class="floor-select-bar">
          <el-form :inline="true" class="search-form">
            <el-form-item label="楼层" style="margin-bottom: 0;">
              <el-select v-model="selectedFloor" placeholder="请选择楼层" @change="handleFloorChange" class="floor-select">
                <el-option v-for="floor in floors" :key="floor" :label="floor" :value="floor" />
              </el-select>
            </el-form-item>
          </el-form>
        </div>
        <!-- Rooms List -->
        <div class="rooms-card">
          <div class="rooms-container" v-if="rooms.length > 0">
            <el-row :gutter="20">
              <el-col :span="6" v-for="room in rooms" :key="room.roomNumber">
                <el-card class="room-card" :class="{ 'selected-room': selectedRoom === room.roomNumber }" @click="handleRoomClick(room.roomNumber)">
                  <div class="room-info">
                    <div class="room-number">{{ room.roomNumber }}</div>
                    <div class="bed-count">{{ room.bedCount }} <span class="bed-count-label">个床位</span></div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <div v-else-if="!loadingRooms" class="empty-text">
            <img src="/nurse/src/assets/empty.svg" alt="empty" style="width:80px;opacity:0.6;" />
            该楼层暂无房间信息
          </div>
          <el-divider v-if="rooms.length > 0" />
          <!-- Beds List -->
          <div class="beds-container" v-if="selectedRoom">
            <div v-if="beds.length > 0">
              <el-row :gutter="20">
                <el-col :span="6" v-for="bed in beds" :key="bed.bedId">
                  <el-card 
                    class="bed-card" 
                    :class="['bed-status-' + bed.status, { 'selected-bed': bed.isActive }]"
                    :body-style="{ padding: '0px' }"
                    @mouseenter="handleMouseEnter(bed.bedId, bed.status)"
                    @mouseleave="handleMouseLeave(bed.bedId)"
                  >
                    <div v-if="!bed.isActive" class="card-front">
                      <div class="bed-details">
                        <div class="bed-number">{{ bed.number }}</div>
                        <div class="bed-status">
                          <el-tag :type="getStatusType(bed.status)" size="large" class="bed-status-tag">
                            <template v-if="bed.status === 0"><el-icon><i class="el-icon-plus"></i></el-icon> 空闲</template>
                            <template v-else>{{ getStatusText(bed.status) }}</template>
                          </el-tag>
                        </div>
                      </div>
                    </div>
                    <transition name="fade">
                      <div v-if="bed.isActive" class="card-back">
                        <div class="customer-details" v-if="bedInfo">
                          <p>姓名：{{ bedInfo.name }}</p>
                          <p>年龄：{{ bedInfo.age }}</p>
                          <p>性别：{{ bedInfo.gender === 'M' ? '男' : '女' }}</p>
                        </div>
                      </div>
                    </transition>
                  </el-card>
                </el-col>
              </el-row>
            </div>
            <div v-else class="empty-text">
              <img src="/nurse/src/assets/empty.svg" alt="empty" style="width:80px;opacity:0.6;" />
              该房间暂无床位信息
            </div>
          </div>
          <div v-else-if="!loadingRooms" class="empty-text">
            <img src="/nurse/src/assets/empty.svg" alt="empty" style="width:80px;opacity:0.6;" />
            请先从上方选择一个房间
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { ref, reactive, onMounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, RefreshRight, Plus, Edit, DeleteFilled } from '@element-plus/icons-vue';
import axios from 'axios';




// --- Reactive Data for UI ---
const chartRef = ref(null);
const floors = ref([]);
const selectedFloor = ref('');
const rooms = ref([]);
const selectedRoom = ref('');
const beds = ref([]);
const allBedsInFloor = ref([]);
const loadingRooms = ref(false);
const totalBeds = ref(0);
const freeBeds = ref(0);
const busyBeds = ref(0);
const outBeds = ref(0);
// 当前楼层的床位统计数据
const currentFloorFreeBeds = ref(0);  // 当前楼层空闲床位数
const currentFloorBusyBeds = ref(0);  // 当前楼层占用床位数
const currentFloorOutBeds = ref(0);   // 当前楼层外出床位数
const currentfloor=ref('');

// --- Form Rules ---

// --- API Logic ---
const loadFloors = async () => {
  try {
    const response = await axios.get('/bedinfo/floors');
    if (response.data.data) {
      floors.value = response.data.data;
      if (floors.value.length > 0) {
        selectedFloor.value = floors.value[0];
        handleFloorChange(floors.value[0]); // 加载默认楼层的数据
      }
    }
  } catch (error) {
    console.error('获取楼层列表失败:', error);
    ElMessage.error('获取楼层列表失败');
  }
};


const handleFloorChange = async (floor) => {
  selectedRoom.value = '';
  beds.value = [];
  rooms.value = [];
  loadingRooms.value = true;

  try {
    const roomsResponse = await axios.get(`/bedinfo/rooms/${floor}`);
    const roomNumbers = roomsResponse.data.data;
    if (!roomNumbers || roomNumbers.length === 0) {
      rooms.value = [];
      allBedsInFloor.value = [];
      return;
    }

    const bedRequests = roomNumbers.map(roomNum => axios.get(`/bedinfo/${roomNum}/beds`));
    const bedResponses = await Promise.all(bedRequests);

    const allBeds = bedResponses.flatMap(res => res.data.data);
    allBedsInFloor.value = allBeds;

    const roomsWithCount = roomNumbers.map(roomNum => {
      const bedsInRoom = allBeds.filter(bed => bed.room === roomNum);
      return {
        roomNumber: roomNum,
        bedCount: bedsInRoom.length,
      };
    });

    rooms.value = roomsWithCount;

    if (rooms.value.length > 0) {
      handleRoomClick(rooms.value[0].roomNumber);
    }

    // 在 handleFloorChange 函数中
const statsResponse = await axios.get(`/bedinfo/status-by-floor/${floor}`);
if (statsResponse.data) {
  currentFloorFreeBeds.value = statsResponse.data.free;
  currentFloorBusyBeds.value = statsResponse.data.busy;
  currentFloorOutBeds.value = statsResponse.data.out;
  currentfloor.value=floor;
}
initChart2(); // 在数据获取完成后再初始化图表

  } catch (error) {
    console.error(`获取楼层 ${floor} 的房间和床位信息失败:`, error);
    ElMessage.error('获取房间信息失败');
  } finally {
    loadingRooms.value = false;
  }
};

const handleRoomClick = (roomNumber) => {
  selectedRoom.value = roomNumber;
  beds.value = allBedsInFloor.value.filter(bed => bed.room === roomNumber);
};

const bedInfo = ref(null); // 用于存储选中的床位信息
// 处理鼠标进入事件
const handleMouseEnter = async (bedId, status) => {
  const bedIndex = beds.value.findIndex(bed => bed.bedId === bedId);
  if (bedIndex !== -1) {
    beds.value[bedIndex].isActive = true;

    if (status !== 0) { // 如果床位状态不是空闲
        try {
            const customerResponse = await axios.get(`/customer/by-bedId/${bedId}`);
            if (customerResponse.data.states === 200) {
                bedInfo.value = {
                    name: customerResponse.data.data.name,
                    age: customerResponse.data.data.age,
                    gender: customerResponse.data.data.gender
                };
            }
        } catch (error) {
            console.error('获取客户信息失败', error);
        }
    }
  }
};

// 处理鼠标离开事件
const handleMouseLeave = (bedId) => {
  const bedIndex = beds.value.findIndex(bed => bed.bedId === bedId);
  if (bedIndex !== -1) {
    beds.value[bedIndex].isActive = false;
    bedInfo.value=''
  }
};



// --- Helper Functions ---
const getStatusText = (status) => {
  switch (status) {
    case 0: return '空闲';
    case 1: return '外出';
    case 2: return '有人';
    default: return '未知';
  }
};

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'success';
    case 1: return 'warning';
    case 2: return 'danger';
    default: return 'info';
  }
};

const loadStats = () => {
  axios.get('/bedinfo/count').then(res => totalBeds.value = res.data.data || 0);
  axios.get('/bedinfo/free').then(res => freeBeds.value = res.data.data || 0);
  axios.get('/bedinfo/busy').then(res => busyBeds.value = res.data.data || 0);
  axios.get('/bedinfo/out').then(res => outBeds.value = res.data.data || 0);

};

const initChart = () => {
  const chart = echarts.init(chartRef.value);
  chart.setOption({
    title: {
              text: `床位信息`,
              left: 'left'
                },

    tooltip: {},
    legend: {
      data: ['空闲床位数', '占用床位数', '外出床位数']
    },
    series: [
      {
        name: '床位数',
        type: 'pie',
        radius: '50%',
        data: [
          { value: freeBeds.value, name: '空闲床位数' },
          { value: busyBeds.value, name: '占用床位数' },
          { value: outBeds.value, name: '外出床位数' }
        ]
      }
    ]
  });
};

// 在setup中添加新的ref
const chartRef2 = ref(null);

// 初始化第二个图表
const initChart2 = () => {
const chart = echarts.init(chartRef2.value);

chart.setOption({
  title: {
                    text: `${currentfloor.value}床位`,
                    left: 'center'
                },
    tooltip: {},
    dataset: {
        source: [
            ['status', 'amount', 'type'],
            [currentFloorFreeBeds.value, '空闲床位'],
            [currentFloorBusyBeds.value, '占用床位'],
            [currentFloorOutBeds.value, '外出床位']
        ]
    },
    grid: { containLabel: true },
    xAxis: { name: '数量' },
    yAxis: { type: 'category',
      data: ['外出', '占用', '空闲'] // 设置y轴标签
     },
    series: [
        {
            type: 'bar',
            encode: {
                x: 'amount',
                y: 'type'
            },
            data: [
                { value: currentFloorFreeBeds.value, itemStyle: { color: '#65B581' } },
                { value: currentFloorBusyBeds.value, itemStyle: { color: '#FFCE34' } },
                { value: currentFloorOutBeds.value, itemStyle: { color: '#FD665F' } }
            ]
        }
    ]
});
};

// --- Lifecycle Hooks ---
onMounted(() => {
  loadFloors();
  loadStats();
  initChart();
});

// 在updateChart中更新第二个图表
const updateChart2 = () => {
  const chart = echarts.getInstanceByDom(chartRef2.value);
  if (!chart) return;
  
  console.log(currentFloorFreeBeds.value);

  chart.setOption({
    dataset: {
      source: [
        ['status', 'amount', 'type'],
        [currentFloorFreeBeds.value, '空闲床位'],
        [currentFloorBusyBeds.value, '占用床位'],
        [currentFloorOutBeds.value, '外出床位']
      ]
    },
    series: [
      {
        type: 'bar',
        encode: {
          x: 'amount',
          y: 'type'
        },
        data: [ 
          { value: currentFloorFreeBeds.value, itemStyle: { color: '#FFCE34' } },
          { value: currentFloorBusyBeds.value, itemStyle: { color: '#FD665F' } },
          { value: currentFloorOutBeds.value, itemStyle: { color: '#65B581' } }
        ]
      }
    ]
  });
};

watch(selectedFloor, (newFloor) => {
  if (newFloor) {
    handleFloorChange(newFloor);
  }
});
watch([totalBeds, freeBeds, busyBeds, outBeds], () => {
  if (chartRef.value) {
    updateChart();
  }
});

const updateChart = () => {
  const chart = echarts.getInstanceByDom(chartRef.value);
  if (!chart) return;
  
  chart.setOption({
    series: [{
      data: [
        { value: freeBeds.value, name: '空闲床位数' },
        { value: busyBeds.value, name: '占用床位数' },
        { value: outBeds.value, name: '外出床位数' }
      ]
    }]
  });
};

// 监听当前楼层的床位数据变化，更新图表
watch([currentFloorFreeBeds, currentFloorBusyBeds, currentFloorOutBeds], () => {
  if (chartRef2.value) {
    updateChart2();
  }
});
</script>

<style scoped>
.bed-management-container {
  height: 82.5vh;
  box-sizing: border-box;
}
.stats-row {
  margin-bottom: 10px;
}
.stats-card {
  text-align: center;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  cursor: pointer;
  position: relative;
}
.stats-card:hover {
  box-shadow: 0 4px 16px rgba(64,158,255,0.18);
  transform: translateY(-2px) scale(1.03);
}
.stats-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
}
.stats-number-wrap {
  position: relative;
  width: 54px;
  height: 54px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
}
.stats-number {
  font-size: 32px;
  font-weight: 700;
  color: #222;
  position: absolute;
  left: 0;
  top: 0;
  width: 54px;
  height: 54px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}
.stats-label {
  font-size: 15px;
  color: #909399;
}
.stats-icon {
  position: absolute;
  left: 0;
  top: 0;
  width: 54px;
  height: 54px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.18;
  font-size: 38px;
  z-index: 1;
}
.stats-icon-total { background: #409EFF; color: #fff; }
.stats-icon-free { background: #67C23A; color: #fff; }
.stats-icon-busy { background: #FFCE34; color: #fff; }
.stats-icon-out { background: #F56C6C; color: #fff; }

.chart-card {
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  padding: 24px 18px 18px 18px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 320px;
}
.chart-box {
  width: 100%;
  height: 220px;
  margin-bottom: 10px;
}
.floor-select-bar {
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  padding: 10px;
}
.floor-select {
  border-radius: 12px;
  min-width: 120px;
}
.rooms-card {
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(64,158,255,0.10);
  padding: 20px;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}
.rooms-container {
  flex-grow: 1;
  overflow-y: auto;
}
.room-card {
  border-radius: 12px;
  transition: box-shadow 0.2s, transform 0.2s;
  cursor: pointer;
  border: 2px solid transparent;
  background: #f8faff;
  margin-bottom: 8px;
  height: 90px;
}
.room-card:hover {
  box-shadow: 0 4px 16px rgba(64,158,255,0.18);
  transform: scale(1.04);
  border-color: #409EFF;
}
.selected-room {
  border: 2px solid #67C23A !important;
  background: #f0f9eb !important;
}
.room-info {
  text-align: center;
}
.room-number {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 5px;
  color: #409EFF;
}
.bed-count {
  font-size: 15px;
  color: #67C23A;
}
.bed-count-label {
  color: #bbb;
  font-size: 13px;
}
.beds-container {
  margin-top: 20px;
  flex-grow: 1;
  overflow-y: auto;
}
.bed-card {
  position: relative;
  height: 90px;
  border-radius: 16px;
  transform-style: preserve-3d;
  transition: transform 0.5s, box-shadow 0.2s;
  box-shadow: 0 2px 8px rgba(64,158,255,0.08);
  cursor: pointer;
  background: #f8faff;
  border: 2px solid transparent;
  margin: 5px 0;
}
.bed-card:hover {
  box-shadow: 0 4px 16px rgba(64,158,255,0.18);
  transform: scale(1.04);
  border-color: #409EFF;
}
.selected-bed {
  background-color: #f0f9eb !important;
  border-color: #67c23a !important;
}
.bed-status-0 { border-color: #67C23A; }
.bed-status-1 { border-color: #FFCE34; }
.bed-status-2 { border-color: #F56C6C; }
.card-front, .card-back {
  width: 100%;
  height: 100%;
  position: absolute;
  backface-visibility: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border-radius: 16px;
}
.card-back {
  background-color: #f5ceef;
  animation: fadeIn 0.3s;
}
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
.customer-details p {
  margin: 5px 0;
  font-size: 15px;
}
.bed-number {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 5px;
}
.bed-status {
  margin-top: 4px;
}
.bed-status-tag {
  border-radius: 16px !important;
  font-size: 15px !important;
  padding: 0 14px !important;
  min-width: 60px;
}
.empty-text {
  color: #909399;
  text-align: center;
  padding: 40px 0;
  font-size: 16px;
}
@media (max-width: 1200px) {
  .bed-management-container > div { flex-direction: column !important; }
  .stats-row, .chart-card, .floor-select-bar, .rooms-card { width: 100% !important; }
}
</style>