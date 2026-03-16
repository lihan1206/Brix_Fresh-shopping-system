<template>
  <div class="admin-layout">
    <aside class="admin-sidebar shadow-lg">
      <div class="logo">
        <el-icon><Shop /></el-icon>
        <span>商家管理中心</span>
      </div>
      
      <div class="sidebar-menu">
        <div v-for="item in menuItems" :key="item.path" 
             :class="['menu-item', activePath === item.path ? 'active' : '']"
             @click="handleMenuClick(item.path)">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </div>
      
      <div class="sidebar-footer">
        <div class="auth-info" @click="router.push('/merchant/profile')">
          <div class="avatar-sm">{{ userStore.nickname[0] }}</div>
          <div class="info">
            <p class="name">{{ userStore.nickname }}</p>
            <p class="role">优质商家</p>
          </div>
        </div>
      </div>
    </aside>

    <main class="admin-main">
      <header class="admin-topbar">
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>商家后台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentMenuLabel }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="top-actions flex-center gap-20">
          <el-badge :is-dot="hasNewMsg" class="pointer" @click="router.push('/merchant/cs')">
               <el-icon size="20"><ChatDotRound /></el-icon>
          </el-badge>
          <el-button link @click="handleLogout">退出系统</el-button>
          <el-button type="success" size="small" @click="router.push('/')">回首页</el-button>
        </div>
      </header>

      <section class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { csApi } from '@/api'
import { 
  Shop, Monitor, Box, Memo, House, Goods, Van, ChatDotRound
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const hasNewMsg = ref(false)

const menuItems = [
  { label: '仪表盘', path: '/merchant', icon: Monitor },
  { label: '商品管理', path: '/merchant/products', icon: Box },
  { label: '订单管理', path: '/merchant/orders', icon: Van },
  { label: '仓库库存', path: '/merchant/warehouse', icon: House },
  { label: '出库记录', path: '/merchant/outbound', icon: Memo },
  { label: '营销推广', path: '/merchant/ads', icon: Goods },
  { label: '客服咨询', path: '/merchant/cs', icon: ChatDotRound },
]

const activePath = computed(() => route.path)
const currentMenuLabel = computed(() => menuItems.find(i => i.path === route.path)?.label || '主页')

onMounted(async () => {
    // 模拟轮询新消息
    const checkMsg = async () => {
        const res = await csApi.merchantSessions()
        // 简易逻辑：看有没有状态为1的会话
        hasNewMsg.value = res.data.some(s => s.status === 1)
    }
    checkMsg()
    setInterval(checkMsg, 15000)
})

const handleMenuClick = (path) => router.push(path)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout { height: 100vh; overflow: hidden; }
.admin-sidebar { 
  width: 260px; 
  background: #1a1a1a; 
  color: #fff; 
  display: flex; 
  flex-direction: column; 
}
.logo { padding: 32px 24px; display: flex; align-items: center; gap: 12px; font-size: 20px; font-weight: 700; color: var(--primary); white-space: nowrap; }
.sidebar-menu { flex: 1; padding: 0 12px; overflow-y: auto; }
.menu-item { 
  padding: 14px 20px; 
  border-radius: 12px; 
  margin-bottom: 4px; 
  display: flex; 
  align-items: center; 
  gap: 12px; 
  cursor: pointer; 
  color: #a0a0a0;
  transition: all 0.2s;
}
.menu-item:hover { background: rgba(255,255,255,0.05); color: #fff; }
.menu-item.active { background: var(--primary); color: #fff; }
.menu-item .el-icon { font-size: 18px; }

.sidebar-footer { padding: 20px; border-top: 1px solid rgba(255,255,255,0.05); }
.auth-info { display: flex; align-items: center; gap: 12px; cursor: pointer; padding: 12px; border-radius: 12px; }
.auth-info:hover { background: rgba(255,255,255,0.05); }
.avatar-sm { width: 36px; height: 36px; background: var(--primary); border-radius: 10px; display: flex; align-items: center; justify-content: center; font-weight: 700; }
.auth-info .name { margin: 0; font-size: 14px; font-weight: 600; }
.auth-info .role { margin: 2px 0 0; font-size: 12px; color: #666; }

.admin-main { flex: 1; display: flex; flex-direction: column; background: #f8faf9; }
.admin-topbar { background: #fff; padding: 0 32px; height: 64px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee; }
.admin-content { flex: 1; padding: 32px; overflow-y: auto; }

.gap-20 { gap: 20px; }
.pointer { cursor: pointer; }
</style>
