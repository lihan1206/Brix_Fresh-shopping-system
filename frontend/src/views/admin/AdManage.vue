<template>
  <div class="admin-ads card">
    <div class="header flex-between m-b-24">
      <h3>前台全局广告位管控</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">发布平台动态/硬广</el-button>
    </div>

    <el-table :data="ads" v-loading="loading" stripe border>
      <el-table-column prop="title" label="广告标题" width="200" />
      <el-table-column label="素材" width="240">
        <template #default="{row}"><img :src="row.image" class="ad-img" /></template>
      </el-table-column>
      <el-table-column prop="shopName" label="投放商家" width="150">
          <template #default="{row}">{{row.merchantId === 0 ? '官方自营' : row.merchantId}}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{row.status === 1 ? '展示中' : '已下线'}}</el-tag></template>
      </el-table-column>
      <el-table-column label="动作" fixed="right" width="150">
        <template #default="{row}">
          <el-button link type="danger" @click="handleDelete(row.id)">下线并删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="广告投放" width="500px">
        <el-form label-position="top">
            <el-form-item label="标题" required><el-input v-model="form.title" /></el-form-item>
            <el-form-item label="落地页URL"><el-input v-model="form.link" /></el-form-item>
            <el-form-item label="素材直链" required><el-input v-model="form.image" /></el-form-item>
            <el-form-item label="投放天数"><el-input-number v-model="form.days" /></el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSave">立即确认</el-button>
        </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adApi } from '@/api'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const ads = ref([])
const dialogVisible = ref(false)
const form = ref({ title: '', image: '', link: '', days: 30 })

const loadData = async () => {
    loading.value = true
    const res = await adApi.list(100)
    ads.value = res.data
    loading.value = false
}

onMounted(loadData)

const handleAdd = () => { form.value = { merchantId: 0, status: 1 }; dialogVisible.value = true }
const handleSave = async () => {
    await adApi.create(form.value)
    ElMessage.success('发布成功')
    dialogVisible.value = false
    loadData()
}
const handleDelete = (id) => {
    ElMessageBox.confirm('确定操作？').then(async () => {
        await adApi.delete(id)
        loadData()
    })
}
</script>

<style scoped>
.ad-img { width: 100%; height: 60px; object-fit: cover; border-radius: 4px; }
.m-b-24 { margin-bottom: 24px; }
</style>
