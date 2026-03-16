<template>
  <div class="front-cs page-container flex-center">
    <div class="chat-container card shadow-lg flex-center column">
       <el-icon size="80" color="#2d8a4e" class="m-b-32"><ChatLineRound /></el-icon>
       <h2>生鲜优选 在线客服</h2>
       <p class="text-muted m-b-40">新鲜健康生活，您的专属顾问时刻在线</p>
       
       <div class="chat-panel border p-24 w-full flex column" style="height: 500px; max-width: 600px">
           <div class="chat-messages flex-1 overflow-auto p-r-12" ref="msgContainer">
               <div v-for="m in messages" :key="m.id" :class="['message-row', m.senderType === 1 ? 'mine' : 'theirs']">
                   <div class="chat-bubble" :class="m.senderType === 1 ? 'mine' : 'theirs'">{{ m.content }}</div>
               </div>
               <div v-if="messages.length === 0" class="text-center p-40 text-muted font-12">发送消息开启咨询</div>
           </div>
           
           <div class="chat-input m-t-20 flex gap-12">
               <el-input v-model="text" placeholder="输入您的问题..." @keyup.enter="send" />
               <el-button type="primary" @click="send" :disabled="!text">发送</el-button>
           </div>
       </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { csApi } from '@/api'
import { ChatLineRound } from '@element-plus/icons-vue'

const sessionId = ref(null)
const messages = ref([])
const text = ref('')
const msgContainer = ref(null)
let timer = null

const initSession = async () => {
    // 使用通用参数对齐后端：targetType: 1 (商家), targetId: 1 (平台默认商户)
    const res = await csApi.createSession({ targetType: 1, targetId: 1 }) 
    sessionId.value = res.data
    loadMessages()
}

const loadMessages = async () => {
    if (!sessionId.value) return
    const res = await csApi.messages(sessionId.value)
    messages.value = res.data
    nextTick(scrollToBottom)
}

const send = async () => {
    if (!text.value.trim()) return
    await csApi.sendMessage(sessionId.value, { content: text.value })
    text.value = ''
    loadMessages()
}

const scrollToBottom = () => {
    if (msgContainer.value) msgContainer.value.scrollTop = msgContainer.value.scrollHeight
}

onMounted(() => {
    initSession()
    timer = setInterval(loadMessages, 3000)
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.chat-container { width: 100%; max-width: 800px; padding: 60px 40px; text-align: center; }
.chat-panel { text-align: left; background: #fafafa; border-radius: 12px; }
.message-row { display: flex; margin-bottom: 20px; }
.message-row.mine { justify-content: flex-end; }
.chat-bubble { max-width: 80%; padding: 12px 18px; border-radius: 16px; font-size: 14px; position: relative; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.chat-bubble.mine { background: var(--primary); color: #fff; border-bottom-right-radius: 4px; }
.chat-bubble.theirs { background: #fff; border-bottom-left-radius: 4px; }

.column { flex-direction: column; }
.m-b-32 { margin-bottom: 32px; }
.m-b-40 { margin-bottom: 40px; }
.p-r-12 { padding-right: 12px; }
.w-full { width: 100%; }
</style>
