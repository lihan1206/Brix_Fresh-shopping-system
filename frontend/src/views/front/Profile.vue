<template>
  <div class="profile-page page-container" v-loading="loading">
    <div class="section-title">个人中心</div>
    
    <el-row :gutter="30">
      <el-col :span="6">
        <div class="side-menu card p-0 overflow-hidden">
          <div class="user-brief text-center p-24">
            <div class="avatar-lg mx-auto">{{ userStore.nickname[0] }}</div>
            <h3 class="m-t-16">{{ userStore.nickname }}</h3>
            <p class="text-muted font-12 m-t-8">{{ userStore.username }}</p>
          </div>
          <el-menu :default-active="activeMenu" class="border-0">
            <el-menu-item index="info" @click="activeMenu = 'info'">
              <el-icon><User /></el-icon> 资料设置
            </el-menu-item>
            <el-menu-item index="address" @click="activeMenu = 'address'">
              <el-icon><Location /></el-icon> 地址管理
            </el-menu-item>
            <el-menu-item index="password" @click="activeMenu = 'password'">
              <el-icon><Lock /></el-icon> 安全设置
            </el-menu-item>
          </el-menu>
        </div>
      </el-col>
      
      <el-col :span="18">
        <!-- 资料设置 -->
        <div v-if="activeMenu === 'info'" class="card">
          <h3 class="m-b-32">基本信息</h3>
          <el-form :model="profile" label-width="100px" style="max-width:500px">
            <el-form-item label="用户名">
              <el-input v-model="profile.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profile.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profile.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profile.email" />
            </el-form-item>
            <el-form-item class="m-t-32">
              <el-button type="primary" :loading="saving" @click="handleUpdateProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 地址管理 -->
        <div v-if="activeMenu === 'address'" class="card">
          <div class="flex-between m-b-24">
            <h3>地址管理</h3>
            <el-button type="primary" @click="handleAddAddress">新增收货地址</el-button>
          </div>
          <el-table :data="addresses" stripe>
            <el-table-column prop="receiver" label="收货人" width="120" />
            <el-table-column prop="phone" label="联系电话" width="150" />
            <el-table-column label="收货地址">
              <template #default="{row}">{{row.province}} {{row.detail}}</template>
            </el-table-column>
            <el-table-column label="标签" width="100">
              <template #default="{row}">
                <el-tag v-if="row.isDefault === 1" type="success" size="small">默认</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{row}">
                <el-button link type="primary" @click="handleEditAddress(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteAddress(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 修改密码 -->
        <div v-if="activeMenu === 'password'" class="card">
          <h3 class="m-b-32">安全设置</h3>
          <el-form :model="pwdForm" label-width="100px" style="max-width:400px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认新密码">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item class="m-t-32">
              <el-button type="danger" @click="handleUpdatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Location, Lock } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const activeMenu = ref('info')

const profile = ref({ username: '', nickname: '', phone: '', email: '', avatar: '' })
const addresses = ref([])
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

onMounted(async () => {
  loading.value = true
  try {
    const [pRes, aRes] = await Promise.all([userApi.getProfile(), userApi.getAddresses()])
    profile.value = pRes.data
    addresses.value = aRes.data
  } finally {
    loading.value = false
  }
})

const handleUpdateProfile = async () => {
    saving.value = true
    try {
        await userApi.updateProfile(profile.value)
        ElMessage.success('资料已更新')
    } finally {
        saving.value = false
    }
}

const handleDeleteAddress = (id) => {
    ElMessageBox.confirm('确定删除该地址？').then(async () => {
        await userApi.deleteAddress(id)
        addresses.value = (await userApi.getAddresses()).data
        ElMessage.success('已删除')
    })
}

const handleUpdatePassword = async () => {
    if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) return ElMessage.error('两次密码不一致')
    await userApi.changePassword(pwdForm.value)
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    window.location.href = '/login'
}
</script>

<style scoped>
.avatar-lg { width: 80px; height: 80px; background: var(--primary-light); color: var(--primary); border-radius: 50%; font-size: 32px; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.p-0 { padding: 0 !important; }
.mx-auto { margin-left: auto; margin-right: auto; }
.overflow-hidden { overflow: hidden; }
.border-0 { border: none !important; }
.m-b-32 { margin-bottom: 32px; }
.text-muted { color: #888; }
.font-12 { font-size: 12px; }
</style>
