<template>
  <div>
    <!-- 右下角悬浮按钮 -->
    <div
      class="ai-float-btn"
      :class="{ 'ai-float-btn-hover': hover }"
      @mouseenter="hover = true"
      @mouseleave="hover = false"
      @click="drawerVisible = true"
    >
      <img src="@/assets/ai-bot.png" alt="AI助手" class="ai-bot-img" />
      <transition name="fade">
        <div v-if="hover" class="ai-tip">我是AI小助手，有需要可以来找我哦~</div>
      </transition>
    </div>
    <!-- 抽屉聊天窗口 -->
    <el-drawer
      v-model="drawerVisible"
      title="AI助手"
      direction="rtl"
      size="800px"
      :with-header="true"
      custom-class="ai-drawer"
    >
      <div class="chat-window" ref="chatWindowRef">
        <div
          v-for="(msg, idx) in messages"
          :key="idx"
          :class="['msg-row', msg.role]"
        >
          <div class="msg-bubble ai-approve-bubble" style="text-align:left;">
            <!-- AI膳食推荐一键添加按钮专用渲染 -->
            <template v-if="msg.mealPlanAction">
              <div v-html="msg.content"></div>
              <el-button
                type="primary"
                size="small"
                :loading="msg.adding"
                @click="handleAddMealCalendar(msg, idx)"
                style="margin-top:12px"
              >
                {{ msg.adding ? '添加中...' : '一键添加到膳食日历' }}
              </el-button>
            </template>
            <!-- 审批操作按钮渲染（外出/退住） -->
            <template v-else-if="msg.approveAction && msg.approveData">
              <div v-html="msg.content ? msg.content.replace(/\n/g, '<br/>') : ''"></div>
              <div style="margin-top:10px;">
                <el-button type="success" size="small" @click="handleApprove(msg.approveData, 1)">审核通过</el-button>
                <el-button type="danger" size="small" @click="handleApprove(msg.approveData, 2)">审核不通过</el-button>
              </div>
            </template>
            <!-- 护理推荐表格专用渲染 -->
            <template v-else-if="msg.type === 'nursingTable'">
              <div v-html="msg.html"></div>
              <el-button
                type="primary"
                size="small"
                style="margin-top: 12px"
                @click="saveNursingTasksToSchedule"
              >保存到日程</el-button>
            </template>
            <!-- 其它AI消息 -->
            <template v-else>
              <span v-html="msg.content ? msg.content.replace(/\n/g, '<br/>') : ''"></span>
            </template>
          </div>
        </div>
      </div>
      <!-- 管理员快捷功能 -->
      <div v-if="userType==='0'" class="ai-quick-actions">
        <el-button v-for="item in adminActions" :key="item.value" type="success" @click="sendAdminAction(item)">{{ item.label }}</el-button>
      </div>
      <!-- 护工快捷功能 -->
      <div v-if="userType==='1'" class="ai-quick-actions">
        <el-button v-for="item in nurseActions" :key="item.value" type="warning" @click="sendNurseAction(item)">{{ item.label }}</el-button>
      </div>
      <div class="chat-input-bar">
        <div class="ai-input-area">
          <el-input
            v-model="input"
            placeholder="输入内容"
            class="ai-input-large"
            @keyup.enter="send"
            :autosize="{ minRows: 2, maxRows: 4 }"
            type="textarea"
          />
          <div class="ai-btn-group">
            <el-button class="ai-btn attach-btn" circle>
              <el-icon><Paperclip /></el-icon>
            </el-button>
            <el-button class="ai-btn send-btn" type="primary" circle @click="send">
              <img src="@/assets/plane.png" alt="发送" class="plane-icon" />
            </el-button>
          </div>
        </div>
      </div>
      <div class="ai-footer-tip">AI也可能会犯错，请核查重要信息</div>
    </el-drawer>
    <el-dialog v-model="showApproveDialog" title="AI外出审批建议" width="700px" :close-on-click-modal="false">
      <el-table :data="approveList" style="width: 100%">
        <el-table-column prop="name" label="客户姓名" width="120" />
        <el-table-column prop="suggestion" label="AI建议" width="100" />
        <el-table-column prop="reason" label="理由" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleApprove(scope.row, 1)" :disabled="!scope.row.approve">同意并执行</el-button>
            <el-button type="danger" size="small" @click="handleApprove(scope.row, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="showApproveDialog = false">关闭</el-button>
      </template>
    </el-dialog>
    <div v-if="nursingTableHtml" v-html="nursingTableHtml"></div>
    <el-button
      v-if="showSaveScheduleBtn"
      type="primary"
      size="small"
      style="margin-top: 12px"
      @click="saveNursingTasksToSchedule"
    >保存到日程</el-button>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick, defineExpose } from 'vue'
import { Paperclip, User, WarningFilled, Timer, UserFilled, Document, DocumentFilled } from '@element-plus/icons-vue'
import axios from 'axios'
import { sendMessage } from '@/api/message'
import { ElMessage } from 'element-plus'
const drawerVisible = ref(false)
const input = ref('')
const hover = ref(false)
const messages = ref([
  { role: 'ai', content: '您好，我是您的全能AI助手' }
])
const loading = ref(false)
const chatWindowRef = ref(null)

// 读取用户类型
const userType = ref(null)
onMounted(() => {
  userType.value = localStorage.getItem('userType')
})


// 管理员快捷功能
const adminActions = [
  { label: '自动外出审批', value: 'auto_waichu_approve' },
  { label: '自动退住审批', value: 'auto_tuizhu_approve' },
  { label: '自动配置明天膳食', value: 'auto_meal_plan' } // 新增
]
// 护工快捷功能
const nurseActions = [
  { label: '自动生成今日护理安排', value: 'auto_today_nursing' },
]

const showApproveDialog = ref(false)
const approveList = ref([])
let lastNursingTasks = [] // 保存最近一次AI推荐的护理任务
const nursingTableHtml = ref('')
const showSaveScheduleBtn = ref(false)

async function send(msg) {
  // 如果是事件对象（如 KeyboardEvent），用 input.value
  let userMsg = msg
  if (msg && typeof msg === 'object' && (msg instanceof Event || msg instanceof KeyboardEvent)) {
    userMsg = input.value
  } else if (msg === undefined) {
    userMsg = input.value
  }
  if (typeof userMsg !== 'string') {
    userMsg = String(userMsg)
  }
  if (!userMsg.trim() || loading.value) return
  messages.value.push({ role: 'user', content: userMsg })
  if (!msg) input.value = ''
  loading.value = true
  // 先显示AI正在思考
  messages.value.push({ role: 'ai', content: '正在思考中...', temp: true })
  try {
    const res = await axios.post('/api/ai/chat', { message: userMsg })
    messages.value = messages.value.filter(m => !m.temp)
    if (res.data && res.data.data) {
      messages.value.push({ role: 'ai', content: res.data.data })
    } else {
      messages.value.push({ role: 'ai', content: 'AI服务异常，请稍后再试。' })
    }
  } catch (e) {
    messages.value = messages.value.filter(m => !m.temp)
    messages.value.push({ role: 'ai', content: 'AI服务异常，请检查网络或稍后再试。' })
  } finally {
    loading.value = false
  }
}

function triggerAction() {
  if (!selectedAction.value) return
  send(selectedAction.value)
  selectedAction.value = ''
}

function openAndSend(msgOrObj) {
  drawerVisible.value = true
  setTimeout(() => {
    if (typeof msgOrObj === 'object' && msgOrObj.type) {
      // 自动触发专属功能
      const action = adminActions.find(a => a.value === msgOrObj.type)
      if (action) sendAdminAction(action)
    } else {
      send(msgOrObj)
    }
  }, 300)
}
defineExpose({ openAndSend })

// 聊天窗口自动滚动到底部
watch(messages, async () => {
  await nextTick()
  const el = chatWindowRef.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
})

// 管理员功能按钮点击
async function sendAdminAction(action) {
  if (action.value === 'auto_waichu_approve') {
    messages.value.push({ role: 'user', content: `【管理员功能】${action.label}` })
    messages.value.push({ role: 'ai', content: '正在智能分析所有待审批外出申请，请稍候...' })
    try {
      const res = await axios.post('/api/ai/auto-waichu-approve')
      if (res.data && Array.isArray(res.data.data) && res.data.data.length > 0) {
        approveList.value = res.data.data
        // 在AI助手消息区一条一条显示
        res.data.data.forEach(item => {
          let msg = `【${item.name}】\n建议：${item.suggestion}\n理由：${item.reason}`
          if (item.outTime && item.planTime) {
            const t1 = new Date(item.outTime)
            const t2 = new Date(item.planTime)
            const hours = Math.round((t2-t1)/1000/60/60)
            msg += `\n外出时长：${hours}小时`
            if (item.reason.includes('外出时间过长')) {
              msg += `（超出限制）`
            }
          }
          if (item.reason.includes('无家人陪同')) {
            msg += `\n陪同人/关系信息异常：${item.people || ''} / ${item.relationship || ''}`
          }
          if (item.reason.includes('外出理由不合理')) {
            msg += `\n外出理由内容：${item.outReason || ''}`
          }
          
          // 挂载操作按钮
          messages.value.push({
            role: 'ai',
            content: msg,
            approveAction: true,
            approveData: item
          })
        })
        messages.value.push({ role: 'ai', content: `共分析${res.data.data.length}条外出申请，请逐条审批。` })
      } else {
        messages.value.push({ role: 'ai', content: res.data.data || '暂无待审批外出申请' })
      }
    } catch (e) {
      messages.value.push({ role: 'ai', content: '审批分析失败，请稍后再试。' })
    }
  } else if (action.value === 'auto_tuizhu_approve') {
    messages.value.push({ role: 'user', content: `【管理员功能】${action.label}` })
    messages.value.push({ role: 'ai', content: '正在智能分析所有待审批退住申请，请稍候...' })
    try {
      const res = await axios.post('/api/ai/auto-tuizhu-approve')
      if (res.data && Array.isArray(res.data.data) && res.data.data.length > 0) {
        res.data.data.forEach(item => {
          let msg = `<div style='font-weight:bold;font-size:16px;margin-bottom:4px;'>🏠 退住审批建议</div>`
          msg += `<div><b>姓名：</b>${item.name}</div>`
          msg += `<div><b>建议：</b><span style='color:${item.suggestion==='同意'?'#43c59e':'#f56c6c'}'>${item.suggestion}</span></div>`
          msg += `<div><b>理由：</b>${item.reasonDetail || item.reason || '-'}</div>`
          if(item.checkoutType!==undefined){
            msg += `<div><b>退住类型：</b>${item.checkoutType===0?'正常退住':'死亡退住'}</div>`
          }
          if(item.checkoutReason){
            msg += `<div><b>退住原因：</b>${item.checkoutReason}</div>`
          }
          messages.value.push({
            role: 'ai',
            content: msg,
            approveAction: true,
            approveData: item,
            approveType: 'tuizhu'
          })
        })
        messages.value.push({ role: 'ai', content: `共分析${res.data.data.length}条退住申请，请逐条审批。` })
      } else {
        messages.value.push({ role: 'ai', content: res.data.data || '暂无待审批退住申请' })
      }
    } catch (e) {
      messages.value.push({ role: 'ai', content: '退住审批分析失败，请稍后再试。' })
    }
  } else if (action.value === 'auto_meal_plan') {
    messages.value.push({ role: 'user', content: `【管理员功能】${action.label}` })
    messages.value.push({ role: 'ai', content: '正在智能分析明天膳食，请稍候...' })
    try {
      const tomorrow = new Date(Date.now() + 24*60*60*1000).toISOString().slice(0,10)
      const res = await axios.post('/api/ai/auto-meal-plan?date=' + tomorrow)
      if (res.data && res.data.data && res.data.data.plan) {
        const plan = res.data.data.plan
        const model = res.data.data.model
        const token = res.data.data.token
        // 美化AI回复
        let msg = `<div style='font-weight:bold;font-size:17px;margin-bottom:6px;'>🥗 明日膳食推荐</div>`
        const mealIcon = { breakfast: '🍚', lunch: '🍱', dinner: '🍲' }
        const mealLabel = { breakfast: '早餐', lunch: '午餐', dinner: '晚餐' }
        for (const type of ['breakfast','lunch','dinner']) {
          msg += `<div style='margin:8px 0 0 0;'><span style='font-weight:bold;'>${mealIcon[type]} ${mealLabel[type]}：</span>`
          if (plan[type] && plan[type].length > 0) {
            msg += plan[type].map(m => m.mealName).join('、')
          } else {
            msg += '<span style="color:#bbb">无推荐</span>'
          }
          msg += '</div>'
        }
        messages.value = messages.value.filter(m => !m.temp)
        messages.value.push({ role: 'ai', content: msg, mealPlan: plan, mealPlanDate: tomorrow, mealPlanAction: true })
        await nextTick()
        scrollToBottom()
      } else {
        messages.value = messages.value.filter(m => !m.temp)
        messages.value.push({ role: 'ai', content: res.data.msg || 'AI未返回推荐' })
        await nextTick()
        scrollToBottom()
      }
    } catch (e) {
      messages.value = messages.value.filter(m => !m.temp)
      messages.value.push({ role: 'ai', content: '膳食分析失败，请稍后再试。' })
      await nextTick()
      scrollToBottom()
    }
  } else if (action.value === 'auto_today_nursing') {
    messages.value.push({ role: 'user', content: `【管理员功能】${action.label}` })
    messages.value.push({ role: 'ai', content: '正在智能分析今日护理安排，请稍候...' })
    try {
      const res = await axios.post('/api/ai/auto-today-nursing')
      messages.value = messages.value.filter(m => !m.temp)
      if (res.data && Array.isArray(res.data.data) && res.data.data.length > 0) {
        lastNursingTasks = res.data.data // 保存下来供后续保存到日程
        // 美化AI回复
        let msg = `<div style='font-weight:bold;font-size:17px;margin-bottom:6px;'>🩺 今日护理安排推荐 <el-button type='primary' size='small' id='save-schedule-btn'>保存到日程</el-button></div>`
        msg += `<table style='width:100%;border-collapse:collapse;font-size:15px;'>`
        msg += `<tr style='background:#f7faff;'><th style='padding:4px 8px;border:1px solid #e0e7ef;'>客户</th><th style='padding:4px 8px;border:1px solid #e0e7ef;'>项目</th><th style='padding:4px 8px;border:1px solid #e0e7ef;'>应执行时间</th></tr>`
        for (const item of res.data.data) {
          msg += `<tr>`
          msg += `<td style='padding:4px 8px;border:1px solid #e0e7ef;'>${item.customerName || '-'}</td>`
          msg += `<td style='padding:4px 8px;border:1px solid #e0e7ef;'>${item.projectName || '-'}</td>`
          msg += `<td style='padding:4px 8px;border:1px solid #e0e7ef;'>${item.planTime || '-'}</td>`
          msg += `</tr>`
        }
        msg += `</table>`
        messages.value.push({ role: 'ai', content: msg })
        nextTick(() => {
          const btn = document.getElementById('save-schedule-btn')
          if (btn) {
            btn.onclick = saveNursingTasksToSchedule
          }
        })
      } else {
        messages.value.push({ role: 'ai', content: res.data.data || '暂无今日护理安排建议' })
      }
    } catch (e) {
      messages.value = messages.value.filter(m => !m.temp)
      messages.value.push({ role: 'ai', content: '护理安排分析失败，请稍后再试。' })
    }
  } else {
    messages.value.push({ role: 'user', content: `【管理员功能】${action.label}` })
    messages.value.push({ role: 'ai', content: `【占位】已触发“${action.label}”功能，后续将实现自动审批/日历等AI能力。` })
  }
}

// 一键添加膳食日历按钮
async function handleAddMealCalendar(msg, idx) {
  msg.adding = true
  let success = 0, fail = 0
  for (const type of ['breakfast','lunch','dinner']) {
    for (const meal of msg.mealPlan[type]) {
      try {
        await axios.post('/mealcalendar/add', null, {
  params: {
    mealId: meal.mealId,
    date: msg.mealPlanDate,
    type: type
  }
})
        success++
      } catch {
        fail++
      }
    }
  }
  messages.value.push({ role: 'ai', content: `膳食日历添加完成，成功${success}项${fail ? `，失败${fail}项` : ''}` })
  msg.adding = false
  await nextTick()
  scrollToBottom()
}

function scrollToBottom() {
  nextTick(() => {
    const el = chatWindowRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

// 审批操作
async function handleApprove(item, status) {
  // status: 1=同意, 2=拒绝
  try {
    let payload = {
      status,
      checkReason: item.reason,
      checkTime: new Date().toISOString()
    }
    let url = '/outrecord/update'
    if (item.checkoutId || item.approveType === 'tuizhu') {
      payload = {
        checkoutId: item.checkoutId,
        status,
        checkReason: item.reason,
        checkTime: new Date().toISOString(),
        customerId: item.customerId || null,
        userId: item.userId || null,
        checkoutType: item.checkoutType || null,
        checkoutReason: item.checkoutReason || null,
        checkoutTime: item.checkoutTime || null
      }
      url = '/checkout/update'
    } else {
      payload.outId = item.outId
    }
    const res = await axios.post(url, payload)
    if (res.data && res.data.data) {
      // 审批通过时同步更新客户状态
      if (status === 1) {
        if (item.checkoutId || item.approveType === 'tuizhu') {
          // 退住通过，客户状态3
          await axios.put(`/customer/updatestatus?customerId=${item.customerId}&status=3`)
          // 退住后解绑健康管家
          await axios.post('/customer/assignManager', null, {
            params: { customerId: item.customerId, userId: '' }
          })
        } else {
          // 外出通过，客户状态2
          await axios.put(`/customer/updatestatus?customerId=${item.customerId}&status=2`)
        }
      }
      messages.value.push({ role: 'ai', content: `【${item.name}】审批${status === 1 ? '同意' : '拒绝'}成功！` })
      // 审批后移除该条AI助手中的操作按钮
      const idx = messages.value.findIndex(m => m.approveAction && m.approveData && ((item.checkoutId && m.approveData.checkoutId === item.checkoutId) || (!item.checkoutId && m.approveData.outId === item.outId)))
      if (idx !== -1) messages.value.splice(idx, 1)
      // 发消息通知护工（如果有）
      if (item.userId) {
        let typeText = '外出'
        if (item.approveType === 'tuizhu' || item.checkoutId) {
          typeText = '退住'
        }
        const msgObj = {
          send: localStorage.getItem('userId'),
          receive: item.userId,
          content: `${item.name}的${typeText}申请已${status === 1 ? '通过' : '被拒绝'}审批，理由：${item.reason}`
        }
        try {
          await sendMessage(msgObj)
        } catch (e) {}
      }
    } else {
      messages.value.push({ role: 'ai', content: `【${item.name}】审批失败：${res.data.msg || '未知错误'}` })
    }
  } catch (e) {
    messages.value.push({ role: 'ai', content: `【${item.name}】审批失败` })
  }
}

async function saveNursingTasksToSchedule() {
  const userId = localStorage.getItem('userId')
  const today = new Date().toISOString().slice(0,10)
  let success = 0, fail = 0
  for (const task of lastNursingTasks) {
    const content = `${task.customerName || '-'}-${task.projectName || '-'}-${task.planTime || '-'}`
    const time = `${today} ${task.planTime || '00:00'}`
    try {
      await axios.post('/schedule/add', { userId, content, time })
      success++
    } catch {
      fail++
    }
  }
  showSaveScheduleBtn.value = false
  ElMessage.success(`护理任务已保存到日程，成功${success}条${fail ? '，失败'+fail+'条' : ''}`)
}

async function sendNurseAction(action) {
  if (action.value === 'auto_today_nursing') {
    messages.value.push({ role: 'user', content: `【护工功能】${action.label}` })
    messages.value.push({ role: 'ai', content: '正在为您智能生成今日护理安排，请稍候...' })
    try {
      const userId = localStorage.getItem('userId')
      const res = await axios.post('/api/ai/auto-today-nursing', { userId: Number(userId) })
      messages.value = messages.value.filter(m => !m.temp)
      if (res.data && Array.isArray(res.data.data) && res.data.data.length > 0) {
        lastNursingTasks = res.data.data // 保存下来供后续保存到日程
        // 美化AI回复
        let msg = `<div style='font-weight:bold;font-size:17px;margin-bottom:6px;'>🩺 今日护理安排推荐</div>`
        msg += `<table style='width:100%;border-collapse:collapse;font-size:15px;'>`
        msg += `<tr style='background:#f7faff;'><th style='padding:4px 8px;border:1px solid #e0e7ef;'>客户</th><th style='padding:4px 8px;border:1px solid #e0e7ef;'>项目</th><th style='padding:4px 8px;border:1px solid #e0e7ef;'>应执行时间</th></tr>`
        for (const item of res.data.data) {
          msg += `<tr>`
          msg += `<td style='padding:4px 8px;border:1px solid #e0e7ef;'>${item.customerName || '-'}</td>`
          msg += `<td style='padding:4px 8px;border:1px solid #e0e7ef;'>${item.projectName || '-'}</td>`
          msg += `<td style='padding:4px 8px;border:1px solid #e0e7ef;'>${item.planTime || '-'}</td>`
          msg += `</tr>`
        }
        msg += `</table>`
        messages.value.push({ role: 'ai', type: 'nursingTable', html: msg })
        messages.value.push({ role: 'ai', content: '已生成今日护理安排，请确认后保存到日程。' })
      } else {
        messages.value.push({ role: 'ai', content: res.data.data || '暂无今日护理安排建议' })
      }
    } catch (e) {
      messages.value = messages.value.filter(m => !m.temp)
      messages.value.push({ role: 'ai', content: '护理安排分析失败，请稍后再试。' })
    }
  }
}

</script>

<style scoped>
.ai-float-btn {
  position: fixed;
  right: -32px;
  bottom: 32px;
  z-index: 9999;
  cursor: pointer;
  width: 80px;
  height: 80px;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: right 0.3s;
  border: 2px solid #e6f0fa;
}
.ai-float-btn-hover {
  right: 32px !important;
}
.ai-float-btn .ai-tip {
  position: absolute;
  left: -220px;
  top: 50%;
  transform: translateY(-50%);
  background: #fff;
  color: #409EFF;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  padding: 8px 16px;
  font-size: 15px;
  white-space: nowrap;
  border: 1px solid #e6f0fa;
}
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
.ai-bot-img {
  width: 64px;
  height: 64px;
}
.ai-drawer {
  padding: 0 !important;
  background: #f7faff;
  display: flex;
  flex-direction: column;
}
.chat-window {
  height: 500px;
  overflow-y: auto;
  margin-bottom: 16px;
  padding: 32px 0 0 0;
  background: #f7faff;
  width: 100%;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
}
.msg-row {
  display: flex;
  margin-bottom: 18px;
}
.msg-row.user {
  justify-content: flex-end;
}
.msg-row.ai {
  justify-content: flex-start;
}
.msg-bubble {
  max-width: 70%;
  padding: 12px 18px;
  border-radius: 16px;
  font-size: 16px;
  line-height: 1.6;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  background: #fff;
  color: #333;
  word-break: break-all;
}
.msg-row.user .msg-bubble {
  background: linear-gradient(90deg, #e0f3ff 0%, #b3e5fc 100%);
  color: #409EFF;
  border-bottom-right-radius: 4px;
  border-bottom-left-radius: 16px;
  border-top-left-radius: 16px;
  border-top-right-radius: 16px;
  margin-left: auto;
}
.msg-row.ai .msg-bubble {
  background: #fff;
  color: #333;
  border-bottom-left-radius: 4px;
  border-bottom-right-radius: 16px;
  border-top-left-radius: 16px;
  border-top-right-radius: 16px;
  margin-right: auto;
}
.chat-input-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
}
.ai-input-area {
  display: flex;
  align-items: flex-end;
  width: 800px;
  background: #fff;
  border-radius: 32px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  padding: 16px 24px;
  gap: 16px;
}
.ai-input-large {
  flex: 1;
  border-radius: 24px;
  background: #f5f7fa;
  border: none;
  font-size: 18px;
  padding: 16px 20px;
  resize: none;
}
.ai-btn-group {
  display: flex;
  flex-direction: row;
  gap: 12px;
  align-items: flex-end;
}
.ai-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.10);
  background: #f5f7fa;
  border: none;
  transition: box-shadow 0.2s;
  font-size: 22px;
  padding: 0;
}
.ai-btn:hover {
  box-shadow: 0 4px 16px rgba(64,158,255,0.18);
  background: #e6f0fa;
}
.ai-btn.send-btn {
  background: #409EFF;
  color: #fff;
}
.ai-btn.send-btn:hover {
  background: #66b1ff;
}
.ai-btn .plane-icon {
  width: 22px;
  height: 22px;
  display: block;
}
.ai-footer-tip {
  text-align: center;
  color: #b0b0b0;
  font-size: 14px;
  margin-bottom: 8px;
  margin-top: 8px;
}
.ai-quick-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
  margin-left: auto;
  margin-right: auto;
  max-width: 800px;
}
.ai-approve-bubble {
  background: #f9f9ff;
  border: 1.5px solid #e0eaff;
  box-shadow: 0 2px 8px rgba(64,158,255,0.04);
  padding: 18px 22px;
  border-radius: 16px;
  margin-bottom: 8px;
}
@media (max-width: 700px) {
  .chat-window,
  .chat-input-bar,
  .ai-input-area {
    max-width: 100%;
    padding: 8px 4px;
  }
}
</style> 