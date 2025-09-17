<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { useWebSocket } from '@/utils/websocket'
import { getUnreadMessages, markAsRead } from '@/api/message'

const props = defineProps(['userId'])
const messages = ref([])
const unreadCount = ref(0)

const { connect, disconnect, addMessageHandler } = useWebSocket(props.userId)

// 处理实时消息
const handleNewMessage = (message) => {
  messages.value.unshift(message)
  unreadCount.value++
}

// 标记消息为已读
const readMessage = async (id) => {
  await markAsRead(id)
  messages.value = messages.value.map(msg => 
    msg.id === id ? { ...msg, status: 1 } : msg
  )
  unreadCount.value--
}

// 初始化加载未读消息
const loadUnreadMessages = async () => {
  const res = await getUnreadMessages(props.userId)
  messages.value = res.data
  unreadCount.value = res.data.length
}

onMounted(() => {
  connect()
  addMessageHandler(handleNewMessage)
  loadUnreadMessages()
})

onUnmounted(() => {
  disconnect()
})
</script>

<template>
  <div class="message-center">
    <div class="header">
      <h3>消息中心 <span v-if="unreadCount" class="badge">{{ unreadCount }}</span></h3>
    </div>
    
    <div class="message-list">
      <div v-for="msg in messages" :key="msg.id" 
           :class="['message-item', { unread: msg.status === 0 }]"
           @click="readMessage(msg.id)">
        <div class="sender">发送人: {{ msg.send }}</div>
        <div class="content">{{ msg.content }}</div>
        <div class="time">{{ msg.createTime }}</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.message-item {
  padding: 10px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
}
.unread {
  background-color: #f0f7ff;
  font-weight: bold;
}
.badge {
  background-color: #f56c6c;
  color: white;
  border-radius: 50%;
  padding: 2px 8px;
  font-size: 12px;
}
</style>