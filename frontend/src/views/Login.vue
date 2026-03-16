<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-header">
        <el-icon class="logo-icon"><Shop /></el-icon>
        <h2>欢迎回来</h2>
        <p>登录您的生鲜优选账号</p>
      </div>

      <el-tabs v-model="activeTab" class="auth-tabs">
        <el-tab-pane label="用户登录" name="user"></el-tab-pane>
        <el-tab-pane label="商家登录" name="merchant"></el-tab-pane>
        <el-tab-pane label="管理员登录" name="admin"></el-tab-pane>
      </el-tabs>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="m-t-24">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
        </el-form-item>
        
        <div class="flex-between m-b-24">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
             </div>

        <div class="flex gap-12 m-t-24">
          <el-button type="primary" class="flex-1 btn-login" :loading="loading" @click="handleLogin">
            立即登录
          </el-button>
          <el-button plain class="flex-1" @click="router.push('/register')">
            立即注册
          </el-button>
        </div>
      </el-form>

      <div class="auth-footer">
        生鲜优选 · 您的健康之选
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { authApi } from '@/api'
import { ElMessage } from 'element-plus'
import { User, Lock, Shop } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const activeTab = ref('user')
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        let res
        if (activeTab.value === 'user') res = await authApi.userLogin(form)
        else if (activeTab.value === 'merchant') res = await authApi.merchantLogin(form)
        else res = await authApi.adminLogin(form)
        
        userStore.setLogin(res.data)
        ElMessage.success('登录成功')
        
        if (activeTab.value === 'merchant') router.push('/merchant')
        else if (activeTab.value === 'admin') router.push('/admin')
        else router.push('/')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8f5ee 0%, #d0eedd 50%, #b5e2c3 100%);
  padding: 20px;
}
.auth-card {
  width: 100%;
  max-width: 440px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  padding: 40px;
}
.auth-header {
  text-align: center;
  margin-bottom: 32px;
}
.logo-icon {
  font-size: 48px;
  color: var(--primary);
  margin-bottom: 16px;
}
.auth-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-main);
  margin: 0 0 8px;
}
.auth-header p {
  color: var(--text-muted);
  font-size: 15px;
}
.auth-tabs :deep(.el-tabs__nav-scroll) {
  display: flex;
  justify-content: center;
}
.auth-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
}
.btn-login {
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  border: none;
  color: #fff;
}
.btn-login:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(45, 138, 78, 0.3);
}
.auth-footer {
  text-align: center;
  margin-top: 32px;
  font-size: 14px;
  color: var(--text-muted);
}
.link {
  color: var(--primary);
  font-weight: 600;
  text-decoration: none;
}
.link:hover { text-decoration: underline; }
.w-full { width: 100%; }
.m-t-24 { margin-top: 24px; }
.m-b-24 { margin-bottom: 24px; }
.flex-between { display: flex; align-items: center; justify-content: space-between; }
</style>
