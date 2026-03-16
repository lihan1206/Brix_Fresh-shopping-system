<template>
  <div class="front-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="page-container flex-between">
        <div class="logo-area" @click="router.push('/')">
          <el-icon class="logo-icon"><Shop /></el-icon>
          <span class="logo-text">生鲜优选</span>
        </div>
        
        <div class="search-bar">
          <el-input 
            v-model="keyword" 
            placeholder="搜索新鲜食材..." 
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch"><el-icon><Search /></el-icon></el-button>
            </template>
          </el-input>
        </div>

        <div class="nav-actions">
          <template v-if="userStore.isLoggedIn">
            <el-badge :value="userStore.cartCount" :hidden="userStore.cartCount === 0" class="action-item">
              <el-button link @click="router.push('/cart')"><el-icon><ShoppingCart /></el-icon> 购物车</el-button>
            </el-badge>
            <el-dropdown trigger="click">
              <div class="user-info pointer actions-item">
                <div class="avatar">{{ userStore.nickname[0] }}</div>
                <span class="m-l-8">{{ userStore.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/cs')">在线客服</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" plain @click="router.push('/login')">登录</el-button>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 分类简易导航 -->
    <nav class="cat-nav">
      <div class="page-container flex-center gap-20">
        <span class="cat-item" @click="router.push('/')">首页</span>
        <span v-for="cat in categories" :key="cat.id" class="cat-item" @click="handleCatSearch(cat.id)">{{ cat.name }}</span>
      </div>
    </nav>

    <!-- 主体内容 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="page-container">
        <el-row :gutter="40">
          <el-col :span="8">
            <h3 class="f-logo">生鲜优选 MALL</h3>
            <p class="f-desc">专注于高品质生鲜食材的直供平台，为每一份期待新鲜的心提供最优质的选择。</p>
          </el-col>
          <el-col :span="8">
            <h4 class="f-title">快速链接</h4>
            <div class="f-links">
              <span @click="router.push('/')">首页</span>
              <span @click="router.push('/orders')">我的订单</span>
              <span @click="router.push('/cart')">购物车</span>
            </div>
          </el-col>
          <el-col :span="8">
            <h4 class="f-title">商家合作</h4>
            <p class="f-desc">欢迎全国绿色食材基地及优质生鲜商户入驻，协同构建透明、高效的生鲜采购生态。</p>
            <el-button type="success" size="small" @click="router.push('/register?type=merchant')">商家入驻</el-button>
          </el-col>
        </el-row>
        <div class="copyright">© 2026 生鲜优选购物平台 版权所有</div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { categoryApi, cartApi } from '@/api'
import { Shop, Search, ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')
const categories = ref([])

onMounted(async () => {
  const res = await categoryApi.list()
  categories.value = res.data
  if (userStore.isLoggedIn) {
    const cartRes = await cartApi.list()
    userStore.setCartCount(cartRes.data.length)
  }
})

const handleSearch = () => {
  router.push({ path: '/search', query: { q: keyword.value } })
}

const handleCatSearch = (id) => {
  router.push({ path: '/search', query: { cat: id } })
}

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
.header {
  background: #fff;
  height: 88px;
  box-shadow: 0 1px 0 rgba(0,0,0,0.05);
  display: flex;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 1000;
}
.header .page-container {
  gap: 60px;
}
.logo-area {
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  white-space: nowrap;
}
.logo-icon {
  font-size: 32px;
  color: var(--primary);
}
.logo-text {
  font-size: 24px;
  font-weight: 700;
  white-space: nowrap;
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.search-bar { 
  flex: 1;
  max-width: 560px;
}
.search-input :deep(.el-input-group__append) {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}
.nav-actions {
  display: flex;
  align-items: center;
  gap: 32px;
}
.action-item {
  color: var(--text-main);
}
.action-item .el-button {
  font-size: 16px;
}
.m-l-8 { margin-left: 8px; }

.cat-nav {
  height: 48px;
  background: #fff;
  border-bottom: 2px solid var(--primary-light);
  display: flex;
  align-items: center;
}
.cat-item {
  cursor: pointer;
  font-size: 15px;
  color: var(--text-main);
  transition: color 0.2s;
}
.cat-item:hover { color: var(--primary); }

.main-content {
  min-height: calc(100vh - 80px - 48px - 300px);
  padding: 32px 0;
}

.footer {
  background: #2b3a30;
  color: #c9d1cc;
  padding: 60px 0 20px;
  margin-top: 60px;
}
.f-logo { color: #fff; margin-bottom: 20px; }
.f-title { color: #fff; margin-bottom: 20px; }
.f-links span { display: block; margin-bottom: 12px; cursor: pointer; transition: color 0.2s; }
.f-links span:hover { color: var(--primary); }
.copyright { text-align: center; margin-top: 40px; padding-top: 20px; border-top: 1px solid rgba(255,255,255,0.1); font-size: 13px; }

.pointer { cursor: pointer; }
.actions-item { display: flex; align-items: center; }
</style>
