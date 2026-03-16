<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-header">
        <el-icon class="logo-icon"><Shop /></el-icon>
        <h2>加入我们</h2>
        <p>开启您的新鲜健康生活</p>
      </div>

      <el-tabs v-model="activeTab" class="auth-tabs">
        <el-tab-pane label="用户注册" name="user"></el-tab-pane>
        <el-tab-pane label="商家入驻" name="merchant"></el-tab-pane>
      </el-tabs>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="m-t-20">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="建议使用手机号或英文字符" :prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" :prefix-icon="Check" show-password />
        </el-form-item>

        <template v-if="activeTab === 'merchant'">
          <el-form-item label="店铺名称" prop="shopName" required>
            <el-input v-model="form.shopName" placeholder="为您的精选小店起个响亮的名字" :prefix-icon="Brush" />
          </el-form-item>
          <el-form-item label="店铺描述" prop="shopDesc">
            <el-input v-model="form.shopDesc" type="textarea" placeholder="简单介绍一下您的主营生鲜..." rows="2" />
          </el-form-item>
          <el-form-item label="营业执照" prop="license" required>
            <el-upload
              class="license-uploader"
              action="/api/upload/image"
              :show-file-list="false"
              :on-success="handleLicenseSuccess"
              :before-upload="beforeLicenseUpload"
            >
              <img v-if="form.license" :src="form.license" class="license-preview" />
              <el-icon v-else class="license-uploader-icon"><Plus /></el-icon>
              <template #tip>
                <div class="el-upload__tip">请上传清晰的营业执照扫描件或照片</div>
              </template>
            </el-upload>
          </el-form-item>
        </template>

        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入常用手机号" :prefix-icon="Iphone" />
        </el-form-item>

        <el-checkbox v-model="agree" class="m-b-20">
          我已阅读并同意 <el-button link type="primary">《用户服务协议》</el-button>
        </el-checkbox>

        <div class="flex gap-12 m-t-24">
          <el-button type="primary" class="flex-1 btn-reg" :loading="loading" @click="handleRegister">
            立即注册
          </el-button>
          <el-button plain class="flex-1" @click="router.push('/login')">
            返回登录
          </el-button>
        </div>
      </el-form>

      <div class="auth-footer">
        加入生鲜优选 · 开启新鲜生活
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { authApi } from '@/api'
import { ElMessage } from 'element-plus'
import { User, Lock, Shop, Check, Iphone, Brush, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const activeTab = ref('user')
const loading = ref(false)
const agree = ref(true)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
  email: '',
  shopName: '',
  shopDesc: '',
  license: ''
})

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 3, message: '长度在 3 到 20 个字符', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码不能少于 6 位', trigger: 'blur' }],
  confirmPassword: [{ validator: validatePass2, trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }]
}

onMounted(() => {
  if (route.query.type === 'merchant') activeTab.value = 'merchant'
})

const handleLicenseSuccess = (res) => {
  if (res.code === 200) {
    form.license = res.data
    ElMessage.success('执照上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const beforeLicenseUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) ElMessage.error('上传文件必须是图片格式!')
  if (!isLt2M) ElMessage.error('上传图片大小不能超过 2MB!')
  return isImage && isLt2M
}

const handleRegister = async () => {
  if (!agree.value) return ElMessage.warning('请阅读并同意服务协议')
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (activeTab.value === 'merchant' && !form.shopName) return ElMessage.warning('请输入店铺名称')
      loading.value = true
      try {
        if (activeTab.value === 'user') {
          await authApi.userRegister(form)
          ElMessage({
            message: '注册请求已提交！请等待管理员审核，审核通过后即可登录。',
            type: 'success',
            duration: 5000
          })
        } else {
          if (!form.license) return ElMessage.warning('请上传营业执照')
          await authApi.merchantRegister(form)
          ElMessage({
            message: '入驻申请已提交！请等待系统管理员审核，审核通过后即可登录。',
            type: 'success',
            duration: 6000
          })
        }
        setTimeout(() => router.push('/login'), 2000)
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
  padding: 40px 20px;
}
.auth-card {
  width: 100%;
  max-width: 500px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  padding: 40px;
}
.auth-header {
  text-align: center;
  margin-bottom: 24px;
}
.logo-icon { font-size: 40px; color: var(--primary); margin-bottom: 12px; }
.auth-header h2 { font-size: 26px; font-weight: 700; color: var(--text-main); margin: 0 0 6px; }
.auth-header p { color: var(--text-muted); font-size: 14px; }
.auth-tabs :deep(.el-tabs__nav-scroll) { display: flex; justify-content: center; }
.btn-reg { height: 46px; font-size: 16px; font-weight: 600; border-radius: var(--radius-md); background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%); border: none; color: #fff; }
.btn-reg:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(45, 138, 78, 0.3); }
.auth-footer { text-align: center; margin-top: 24px; font-size: 14px; color: var(--text-muted); }
.link { color: var(--primary); font-weight: 600; text-decoration: none; }
.link:hover { text-decoration: underline; }
.w-full { width: 100%; }
.m-t-20 { margin-top: 20px; }
.m-b-20 { margin-bottom: 20px; }

/* 执照上传样式 */
.license-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}
.license-uploader:hover {
  border-color: var(--primary);
}
.license-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
.license-preview {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}
</style>
