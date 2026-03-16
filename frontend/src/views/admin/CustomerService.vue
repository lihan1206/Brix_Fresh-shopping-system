<template>
  <div class="admin-cs card flex column" style="height: calc(100vh - 128px)">
    <el-row class="flex-1 overflow-hidden">
      <!-- 会话列表 -->
      <el-col :span="6" class="border-r flex column overflow-hidden">
        <div class="p-16 bg-f8 font-700 border-b flex-between">
            <span>在线会话监控</span>
            <el-tag size="small" type="success">运维中</el-tag>
        </div>
        <div class="session-list flex-1 overflow-auto">
          <div v-for="s in sessions" :key="s.id" 
               :class="['session-item pointer', activeSession?.id === s.id ? 'active' : '']"
               @click="handleSelect(s)">
            <div class="flex-between">
              <span class="u-id">用户 {{ s.userId }} (会话 ID: {{s.id}})</span>
            </div>
            <div class="last-msg m-t-8">最后活动: {{ s.lastTime }}</div>
          </div>
          <div v-if="sessions.length === 0" class="empty p-40 text-center text-muted">暂无系统会话数据</div>
        </div>
      </el-col>
      
      <!-- 聊天窗口 -->
      <el-col :span="18" class="flex column overflow-hidden">
        <template v-if="activeSession">
          <div class="chat-header p-16 border-b">
            正在全面监控 用户 {{ activeSession.userId }} 的对话动态
          </div>
          <div class="chat-messages p-24 flex-1 overflow-auto bg-f9" ref="msgContainer">
            <div v-for="m in messages" :key="m.id" :class="['message-row m-b-20', m.senderType === 1 ? 'theirs' : 'mine']">
              <div class="chat-bubble" :class="m.senderType === 1 ? 'theirs' : 'mine'">
                  <span class="role-tag">{{ m.senderType === 1 ? '用户' : '回复员' }}：</span>
                  {{ m.content }}
              </div>
            </div>
          </div>
          <div class="chat-input p-20 border-t">
            <el-input v-model="text" placeholder="以系统客服身份回复..." @keyup.enter="send" />
            <el-button type="primary" class="m-t-12" @click="send" :disabled="!text">发送官方回复</el-button>
          </div>
        </template>
        <div v-else class="flex-center flex-1 text-muted">选择左侧会话实施管控</div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { csApi } from '@/api'

const sessions = ref([])
const activeSession = ref(null)
const messages = ref([])
const text = ref('')
const msgContainer = ref(null)

const loadSessions = async () => {
    const res = await csApi.merchantSessions() // 管理员权限下获取全量
    sessions.value = res.data
}

const handleSelect = async (s) => {
    activeSession.value = s
    const res = await csApi.messages(s.id)
    messages.value = res.data
    nextTick(scrollToBottom)
}

const send = async () => {
    if (!text.value.trim()) return
    await csApi.sendMessage(activeSession.value.id, { content: text.value })
    text.value = ''
    handleSelect(activeSession.value)
}

const scrollToBottom = () => { if (msgContainer.value) msgContainer.value.scrollTop = msgContainer.value.scrollHeight }

onMounted(loadSessions)
</script>

<style scoped>
.session-item { padding: 16px; border-bottom: 1px solid #eee; }
.session-item.active { background: #e8f5e9; }
.chat-bubble { padding: 10px 16px; border-radius: 8px; font-size: 14px; max-width: 70%; }
.chat-bubble.mine { background: #2d8a4e; color: #fff; margin-left: auto; }
.chat-bubble.theirs { background: #fff; border: 1px solid #ddd; }
.bg-f9 { background: #f9f9f9; }
.role-tag { font-weight: 700; margin-right: 4px; font-size: 12px; opacity: 0.8; }
.message-row { display: flex; }
</style>
