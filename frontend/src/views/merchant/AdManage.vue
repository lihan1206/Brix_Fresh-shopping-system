<template>
  <div class="merchant-ads card">
    <div class="header flex-between m-b-24">
      <h3>营销推广位申请</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">申请站内推广</el-button>
    </div>

    <el-table :data="myAds" v-loading="loading" stripe border>
        <el-table-column prop="title" label="广告主题" />
        <el-table-column label="预览" width="200">
            <template #default="{row}"><img :src="row.image" style="width:100px;height:40px;object-fit:cover" /></template>
        </el-table-column>
        <el-table-column prop="status" label="审核状态" width="120">
            <template #default="{row}">
                <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{row.status === 1 ? '推广中' : '审核中'}}</el-tag>
            </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="申请日期" width="180" />
    </el-table>

    <div class="m-t-40 p-24 bg-f8 border text-muted font-13">
        <h4>推广说明：</h4>
        <p>1. 首页广告位按周申请，需经过平台管理员人工审核。</p>
        <p>2. 优质生鲜商家将获得优先推荐展示权。</p>
        <p>3. 推广期间请确保商品供应充足，违规降权将扣除积分。</p>
    </div>

    <el-dialog v-model="dialogVisible" title="发起推广申请" width="450px">
        <el-form label-position="top">
            <el-form-item label="主推商品 ID" required><el-input v-model="form.productId" /></el-form-item>
            <el-form-item label="宣传标语"><el-input v-model="form.title" placeholder="如：限时八折，产地直供" /></el-form-item>
            <el-form-item label="广告封面"><el-input v-model="form.image" placeholder="URL 地址" /></el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSubmit">提交平台审核</el-button>
        </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adApi } from '@/api'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const myAds = ref([])
const dialogVisible = ref(false)
const form = ref({ title: '', image: '', productId: '' })

onMounted(async () => {
    const res = await adApi.list(10) // 简易版混调
    myAds.value = res.data
})

const handleAdd = () => { dialogVisible.value = true }
const handleSubmit = async () => {
    await adApi.create({ ...form.value, merchantId: 1, status: 0 })
    ElMessage.success('申请提交成功，请等待管理员审核')
    dialogVisible.value = false
}
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.m-t-40 { margin-top: 40px; }
.bg-f8 { background: #f8faf9; border-radius: 8px; }
.font-13 { font-size: 13px; line-height: 1.8; }
</style>
