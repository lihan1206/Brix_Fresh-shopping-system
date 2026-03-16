<template>
  <div class="admin-merchants card">
    <div class="header flex-between m-b-24">
      <h3>商家入驻审核</h3>
        <el-radio-group v-model="status" @change="loadMerchants">
        <el-radio-button :value="''">全部</el-radio-button>
        <el-radio-button :value="1">营业中</el-radio-button>
        <el-radio-button :value="2">待审核</el-radio-button>
        <el-radio-button :value="0">停业</el-radio-button>
      </el-radio-group>
    </div>

    <el-table :data="merchants" v-loading="loading" stripe border>
      <el-table-column prop="shopName" label="店铺名称" width="200" />
      <el-table-column prop="username" label="申请人" width="120" />
      <el-table-column prop="phone" label="联系电话" width="150" />
      <el-table-column prop="shopDesc" label="店铺简介" min-width="250" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status === 1 ? 'success' : (row.status === 2 ? 'warning' : 'danger')">
            {{ row.status === 1 ? '正常' : (row.status === 2 ? '待审核' : '停业') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="申请时间" width="180" />
      <el-table-column label="动作" width="180" fixed="right">
        <template #default="{row}">
          <el-button v-if="row.status === 2 || row.status === 0" link type="success" @click="handleAudit(row, 1)">通过</el-button>
          <el-button v-if="row.status === 2" link type="danger" @click="handleAudit(row, 0)">驳回</el-button>
          <el-button v-if="row.status === 1" link type="danger" @click="handleAudit(row, 0)">关停</el-button>
          <el-button link type="success" @click="showLicense(row)">执照详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="m-t-24 flex-end">
        <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadMerchants()}" />
    </div>

    <!-- 执照详情弹窗 -->
    <el-dialog v-model="licenseVisible" title="营业执照详情" width="500px" center>
        <div class="text-center p-20">
            <img :src="currentLicense || '/placeholder-lic.png'" class="license-img" />
            <div class="m-t-20 font-16 font-700">{{ currentShopName }}</div>
        </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi as userApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const merchants = ref([])
const total = ref(0)
const status = ref('')
const page = ref(1)

const licenseVisible = ref(false)
const currentLicense = ref('')
const currentShopName = ref('')
const showLicense = (row) => {
    if (!row.license) {
        ElMessage.warning('该商家暂未上传营业执照')
        return
    }
    currentLicense.value = row.license
    currentShopName.value = row.shopName
    licenseVisible.value = true
}

const loadMerchants = async () => {
    loading.value = true
    try {
        const res = await userApi.adminListMerchants({ page: page.value, size: 10, status: status.value })
        merchants.value = res.data.records
        total.value = res.data.total
    } finally { loading.value = false }
}

onMounted(loadMerchants)

const handleAudit = (row, targetStatus) => {
    const action = targetStatus === 1 ? '审核通过' : '关停'
    ElMessageBox.confirm(`确定执行 ${action} 操作吗？`).then(async () => {
        await userApi.adminUpdateMerchant(row.id, { status: targetStatus })
        ElMessage.success('操作已执行')
        loadMerchants()
    })
}
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.m-t-24 { margin-top: 24px; }
.flex-end { display: flex; justify-content: flex-end; }
.license-img { width: 100%; border-radius: 8px; box-shadow: var(--shadow-md); border: 1px solid #eee; }
.text-center { text-align: center; }
.p-20 { padding: 20px; }
.font-16 { font-size: 16px; }
.font-700 { font-weight: 700; }
</style>
