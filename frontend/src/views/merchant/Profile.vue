<template>
  <div class="merchant-profile-page card p-40">
    <h3 class="m-b-32">商家资料与资质</h3>
    <el-tabs tab-position="left" style="height: 500px">
      <el-tab-pane label="店铺基本信息">
        <el-form :model="shopInfo" label-width="120px" style="max-width: 600px">
          <el-form-item label="店铺名称"><el-input v-model="shopInfo.shopName" /></el-form-item>
          <el-form-item label="主营品类"><el-input v-model="shopInfo.mainCategory" disabled /></el-form-item>
          <el-form-item label="店铺公告"><el-input v-model="shopInfo.shopNotice" type="textarea" rows="4" /></el-form-item>
          <el-form-item label="联系电话"><el-input v-model="shopInfo.phone" /></el-form-item>
          <el-form-item class="m-t-40">
            <el-button type="primary" size="large" @click="saveInfo">更新店铺资料</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="实名认证资质">
        <div class="p-20 bg-f8 border text-center">
            <p class="font-700 m-b-16">您的资质已通过平台认证</p>
            <p class="text-muted font-12">认证时间：2026-03-01</p>
            <el-divider />
            <div class="flex-center gap-24">
                <el-button link type="primary">查看执照</el-button>
                <el-button link type="primary">查看食品卫生许可</el-button>
            </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="经营状态设置">
        <div class="p-20 flex-between">
            <span>当前经营状态</span>
            <el-switch v-model="isOpen" active-text="营业中" inactive-text="休假中" @change="toggleOpen" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'
import { ElMessage } from 'element-plus'

const shopInfo = ref({ shopName: '生鲜精选店', mainCategory: '精品果园', shopNotice: '', phone: '' })
const isOpen = ref(true)

onMounted(async () => {
    const res = await userApi.getProfile()
    shopInfo.value = res.data
    isOpen.value = res.data.status === 1
})

const saveInfo = async () => {
    await userApi.updateProfile(shopInfo.value)
    ElMessage.success('资料更新成功')
}

const toggleOpen = async (val) => {
    await userApi.updateProfile({ ...shopInfo.value, status: val ? 1 : 0 })
    ElMessage.success(val ? '欢迎归来，店铺已开门' : '休息是更好的出发')
}
</script>

<style scoped>
.bg-f8 { background: #f8faf9; border-radius: 12px; }
.m-b-32 { margin-bottom: 32px; }
.m-b-16 { margin-bottom: 16px; }
.m-t-40 { margin-top: 40px; }
.p-20 { padding: 20px; }
.p-40 { padding: 40px; }
</style>
