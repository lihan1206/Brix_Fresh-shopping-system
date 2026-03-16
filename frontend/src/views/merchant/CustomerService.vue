<template>
  <div class="merchant-cs card flex column" style="height: calc(100vh - 128px)">
    <el-row class="flex-1 overflow-hidden">
      <!-- 会话列表 -->
      <el-col :span="6" class="border-r flex column overflow-hidden">
        <div class="p-16 bg-f8 font-700 border-b">待接待咨询</div>
        <div class="session-list flex-1 overflow-auto">
          <div v-for="s in sessions" :key="s.id" 
               :class="['session-item pointer', activeSession?.id === s.id ? 'active' : '']"
               @click="handleSelect(s)">
            <div class="flex-between">
              <span class="u-id">用户 {{ s.userId }}</span>
              <span class="time">{{ s.lastTime }}</span>
            </div>
            <div class="last-msg m-t-8">{{ s.lastMessage || '发起了新咨询' }}</div>
          </div>
          <div v-if="sessions.length === 0" class="empty p-40 text-center text-muted">暂无待处理消息</div>
        </div>
      </el-col>
      
      <!-- 聊天窗口 -->
      <el-col :span="18" class="flex column overflow-hidden">
        <template v-if="activeSession">
          <div class="chat-header p-16 border-b flex-between">
            <span class="font-700">正在与 用户 {{ activeSession.userId }} 对话</span>
            <el-button link type="primary">查看订单</el-button>
          </div>
          <div class="chat-messages p-24 flex-1 overflow-auto" ref="msgContainer">
            <div v-for="m in messages" :key="m.id" :class="['message-row m-b-24', m.senderType === 2 ? 'mine' : 'theirs']">
              <div class="avatar-sm m-x-8">{{ m.senderType === 2 ? '商' : '用' }}</div>
              <div class="bubble-box">
                <div class="chat-bubble" :class="m.senderType === 2 ? 'mine' : 'theirs'">{{ m.content }}</div>
                <div class="m-time m-t-4">{{ m.createdAt }}</div>
              </div>
            </div>
          </div>
          <div class="chat-input p-20 border-t">
            <el-input v-model="text" type="textarea" :rows="3" placeholder="按 Ctrl + Enter 发送回复..." @keyup.ctrl.enter="send" />
            <div class="actions m-t-12 flex-end">
                <el-button type="primary" :disabled="!text" @click="send">发送回复</el-button>
            </div>
          </div>
        </template>
        <div v-else class="flex-center flex-1 text-muted column">
            <el-icon size="64" class="m-b-16"><ChatDotRound /></el-icon>
            <p>点击左侧会话开始接待顾客</p>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { csApi } from '@/api'
import { ChatDotRound } from '@element-plus/icons-vue'

const sessions = ref([])
const activeSession = ref(null)
const messages = ref([])
const text = ref('')
const msgContainer = ref(null)
let timer = null

const loadSessions = async () => {
    const res = await csApi.merchantSessions()
    sessions.value = res.data
}

const handleSelect = async (s) => {
    activeSession.value = s
    await loadMessages()
}

const loadMessages = async () => {
    if (!activeSession.value) return
    const res = await csApi.messages(activeSession.value.id)
    messages.value = res.data
    nextTick(scrollToBottom)
}

const send = async () => {
    if (!text.value.trim()) return
    await csApi.sendMessage(activeSession.value.id, { content: text.value })
    text.value = ''
    loadMessages()
}

const scrollToBottom = () => {
    if (msgContainer.value) msgContainer.value.scrollTop = msgContainer.value.scrollHeight
}

onMounted(() => {
    loadSessions()
    timer = setInterval(() => {
        loadSessions()
        loadMessages()
    }, 5000)
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.session-item { padding: 18px; border-bottom: 1px solid #f0f0f0; transition: 0.2s; }
.session-item:hover { background: #fafafa; }
.session-item.active { background: var(--primary-light); border-left: 4px solid var(--primary); }
.session-item .u-id { font-weight: 600; font-size: 14px; }
.session-item .time { font-size: 11px; color: #999; }
.session-list .last-msg { font-size: 12px; color: #666; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.message-row { display: flex; align-items: flex-end; }
.message-row.mine { flex-direction: row-reverse; }
.m-x-8 { margin: 0 8px; }
.bubble-box { max-width: 60%; }
.m-time { font-size: 10px; color: #ccc; }
.chat-messages { background: #fdfdfd; }

.column { flex-direction: column; }
.p-0 { padding: 0 !important; }
.bg-f8 { background: #f8fbf9; }
.border-r { border-right: 1px solid #eee; }
.border-b { border-bottom: 1px solid #eee; }
.border-t { border-top: 1px solid #eee; }
.flex-end { display: flex; justify-content: flex-end; }
</style>
