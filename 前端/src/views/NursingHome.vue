<template>
  <div class="home-flex">
    <!-- 左侧：今日护理安排 -->
    <div class="today-task-panel">
      <div class="panel-header">
        <span class="panel-title">今日护理安排</span>
        <el-button type="primary" size="small" @click="aiGenerateTasks" class="ai-btn">
          <el-icon style="margin-right:4px"><Cpu /></el-icon>AI一键生成
        </el-button>
      </div>
      <div class="task-list scrollable-task-list">
        <div v-for="task in todayTasks" :key="task.id" class="task-item" :class="{done: task.done}">
          <div class="task-left">
            <el-checkbox v-model="task.done" @change="onCheckTask(task)"></el-checkbox>
            <div class="task-info">
              <div class="task-main">
                <span class="customer">{{ task.customer }}</span>
                <span class="project">{{ task.project }}</span>
                <span class="cycle">{{ task.cycle }}</span>
              </div>
              <div class="task-note" v-if="task.note">{{ task.note }}</div>
            </div>
          </div>
          <div class="task-right">
            <span class="task-time">{{ task.time }}</span>
            <el-tooltip v-if="task.alarm" content="到点提醒" placement="top">
              <el-icon :class="['alarm-icon', {alarming: isAlarmSoon(task)}]">
                <AlarmClock />
              </el-icon>
            </el-tooltip>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { Warning, CircleCheck, AlarmClock, Cpu } from '@element-plus/icons-vue';
import axios from 'axios'

const todayTasks = ref([
  { id: 1, customer: '张三', project: '洗澡', time: '08:30', cycle: '第2/3次', note: '需家属陪同', done: false, alarm: true },
  { id: 2, customer: '李四', project: '测血压', time: '09:00', cycle: '第1/7次', note: '', done: false, alarm: true },
  { id: 3, customer: '王五', project: '翻身', time: '10:30', cycle: '第1/5次', note: '', done: false, alarm: false },
  { id: 4, customer: '赵六', project: '服药', time: '11:00', cycle: '第7/7次', note: '', done: true, alarm: false },
  { id: 5, customer: '张三', project: '测血糖', time: '14:00', cycle: '第1/2次', note: '', done: false, alarm: true },
]);

const remindList = ref([
  { id: 1, text: '10分钟后需为张三洗澡' },
  { id: 2, text: '09:00需为李四测血压' },
]);

const doneCount = computed(() => todayTasks.value.filter(t => t.done).length);
const todoCount = computed(() => todayTasks.value.filter(t => !t.done).length);

function onCheckTask(task) {
  ElMessage.success(`${task.customer}的${task.project}已${task.done ? '完成' : '取消完成'}`);
}

async function aiGenerateTasks() {
  const userId = localStorage.getItem('userId')
  const res = await axios.post('/api/ai/auto-today-nursing', { userId: Number(userId) })
  if (res.data && Array.isArray(res.data.data) && res.data.data.length > 0) {
    // 批量保存到日程
    const today = new Date().toISOString().slice(0,10)
    for (const task of res.data.data) {
      const content = `${task.customerName || '-'}-${task.projectName || '-'}-${task.planTime || '-'}`
      const time = `${today} ${task.planTime || '00:00'}`
      await axios.post('/schedule/add', { userId, content, time })
    }
    ElMessage.success('AI已为你生成并保存今日护理安排！')
    // 刷新任务列表
    loadTodayTasks()
  } else {
    ElMessage.warning('AI未生成护理任务')
  }
}

async function loadTodayTasks() {
  const userId = localStorage.getItem('userId')
  const res = await axios.get('/schedule/list', { params: { userId } })
  const today = new Date().toISOString().slice(0,10)
  todayTasks.value = (res.data.data || []).map((item, idx) => {
    // content: 客户-项目-时间
    const [customer, project, time] = (item.content || '').split('-')
    return {
      id: item.id || idx,
      customer,
      project,
      time: time || '',
      cycle: '',
      note: '',
      done: false,
      alarm: true
    }
  }).filter(task => {
    // 只显示今日的任务
    if (!task.time) return false
    // 支持 time 可能为 '2025-07-09 09:00' 或 '09:00'
    if (task.time.length > 10) {
      return task.time.startsWith(today)
    } else {
      // 只有时间，默认显示
      return true
    }
  })
}

// 闹钟提醒功能（假实现，实际可用setTimeout+Notification）
function isAlarmSoon(task) {
  // 假设当前时间08:20，08:30的任务高亮
  if (!task.alarm || task.done) return false;
  const now = new Date();
  const [h, m] = task.time.split(':').map(Number);
  const taskTime = new Date();
  taskTime.setHours(h, m, 0, 0);
  const diff = (taskTime - now) / 60000;
  return diff >= 0 && diff <= 15; // 15分钟内高亮
}

onMounted(() => {
  loadTodayTasks()
});
</script>

<style scoped>
.home-flex {
  display: flex;
  gap: 32px;
  align-items: flex-start;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  padding: 32px 36px 32px 36px;
  min-height: 600px;
}
.today-task-panel {
  width: 420px;
  background: #f7faff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  padding: 24px 18px 18px 18px;
  min-height: 520px;
  max-height: 520px;
}
.scrollable-task-list {
  max-height: 420px;
  overflow-y: auto;
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}
.panel-title {
  font-size: 20px;
  font-weight: bold;
  color: #2563a6;
}
.ai-btn {
  font-size: 14px;
  border-radius: 18px;
  padding: 4px 18px;
  font-weight: bold;
}
.task-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  padding: 12px 16px;
  transition: background 0.2s;
  border-left: 4px solid #409EFF;
}
.task-item.done {
  opacity: 0.6;
  border-left: 4px solid #67C23A;
  background: #f6ffed;
}
.task-left {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}
.task-info {
  display: flex;
  flex-direction: column;
}
.task-main {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: bold;
}
.customer {
  color: #2563a6;
}
.project {
  color: #409EFF;
}
.cycle {
  color: #faad14;
  font-size: 14px;
  margin-left: 4px;
}
.task-note {
  font-size: 13px;
  color: #888;
  margin-top: 2px;
}
.task-right {
  display: flex;
  align-items: center;
  gap: 10px;
}
.task-time {
  font-size: 15px;
  color: #409EFF;
  font-weight: bold;
  min-width: 56px;
}
.alarm-icon {
  font-size: 20px;
  color: #faad14;
  transition: color 0.2s;
}
.alarm-icon.alarming {
  color: #F56C6C;
  animation: alarm-blink 1s infinite alternate;
}
@keyframes alarm-blink {
  0% { color: #faad14; }
  100% { color: #F56C6C; }
}
</style>