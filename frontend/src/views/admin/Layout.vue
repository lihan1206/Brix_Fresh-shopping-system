<template>
  <div class="admin-layout">
    <aside class="admin-sidebar shadow-lg">
      <div class="logo">
        <el-icon><Monitor /></el-icon>
        <span>系统智控中心</span>
      </div>
      
      <div class="sidebar-menu">
        <div v-for="item in menuItems" :key="item.path" 
             :class="['menu-item', (item.path === '/admin' ? activePath === '/admin' : activePath.startsWith(item.path)) ? 'active' : '']"
             @click="handleMenuClick(item.path)">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </div>
      
      <div class="sidebar-footer">
        <div class="auth-info">
          <div class="avatar-sm">A</div>
          <div class="info">
            <p class="name">系统管理员</p>
            <p class="role">最高权限</p>
          </div>
        </div>
      </div>
    </aside>

    <main class="admin-main">
      <header class="admin-topbar">
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>总控制台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentMenuLabel }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="top-actions flex-center gap-20">
          <el-button link @click="handleLogout">安全退出</el-button>
        </div>
      </header>

      <section class="admin-content">
        <router-view />
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { 
  Monitor, User, Shop, Box, Menu, Notification, Picture, Postcard, ChatLineRound, House
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const menuItems = [
  { label: '概览', path: '/admin', icon: Monitor },
  { label: '用户管理', path: '/admin/users', icon: User },
  { label: '商家审核', path: '/admin/merchants', icon: Shop },
  { label: '全站商品', path: '/admin/products', icon: Box },
  { label: '类目维护', path: '/admin/categories', icon: Menu },
  { label: '仓储动态', path: '/admin/warehouse', icon: House },
  { label: '滚动大屏', path: '/admin/banners', icon: Picture },
  { label: '官方公告', path: '/admin/announcements', icon: Notification },
  { label: '全站广告', path: '/admin/ads', icon: Postcard },
  { label: '人工客服', path: '/admin/cs', icon: ChatLineRound },
]

const activePath = computed(() => route.path)
const currentMenuLabel = computed(() => {
    if (route.path === '/admin') return '仪表盘'
    return menuItems.find(i => i.path === route.path)?.label || '子页面'
})

const handleMenuClick = (path) => router.push(path)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout { height: 100vh; display: flex; overflow: hidden; }
.admin-sidebar { 
  width: 240px; 
  background: #0d1b12; 
  color: #fff; 
  display: flex; 
  flex-direction: column; 
}
.logo { padding: 32px 24px; display: flex; align-items: center; gap: 12px; font-size: 18px; font-weight: 700; color: #2d8a4e; white-space: nowrap; }
.sidebar-menu { flex: 1; padding: 0 12px; overflow-y: auto; }
.menu-item { 
  padding: 12px 18px; 
  border-radius: 8px; 
  margin-bottom: 2px; 
  display: flex; 
  align-items: center; 
  gap: 12px; 
  cursor: pointer; 
  color: #90a4ae;
  font-size: 14px;
}
.menu-item:hover { background: rgba(255,255,255,0.04); color: #fff; }
.menu-item.active { background: #2d8a4e; color: #fff; }

.sidebar-footer { padding: 20px; border-top: 1px solid rgba(255,255,255,0.05); }
.auth-info { display: flex; align-items: center; gap: 12px; }
.avatar-sm { width: 32px; height: 32px; background: #2d8a4e; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-weight: 700; }
.auth-info .name { margin: 0; font-size: 14px; font-weight: 600; }
.auth-info .role { margin: 2px 0 0; font-size: 11px; color: #455a64; }

.admin-main { flex: 1; display: flex; flex-direction: column; background: #f0f2f5; }
.admin-topbar { background: #fff; padding: 0 24px; height: 56px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #e0e0e0; }
.admin-content { flex: 1; padding: 24px; overflow-y: auto; }

.gap-20 { gap: 20px; }
</style>
