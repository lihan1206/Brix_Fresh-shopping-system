<template>
  <div class="admin-banners card">
    <div class="header flex-between m-b-24">
      <h3>首页大图轮播管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">添加轮播图</el-button>
    </div>

    <el-table :data="banners" v-loading="loading" stripe>
      <el-table-column label="预览图" width="240">
        <template #default="{row}">
          <img :src="row.image" class="banner-preview" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="主标题" />
      <el-table-column prop="link" label="跳转链接" />
      <el-table-column prop="sort" label="排序轴" width="100" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" title="轮播配置" width="500px">
      <el-form label-position="top">
        <el-form-item label="轮播图标题" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="跳转URL"><el-input v-model="form.link" placeholder="http://" /></el-form-item>
        <el-form-item label="排序权重"><el-input-number v-model="form.sort" /></el-form-item>
        <el-form-item label="图片直链 (推荐 1200x400)"><el-input v-model="form.image" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { bannerApi } from '@/api'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const banners = ref([])
const dialogVisible = ref(false)
const form = ref({})

const loadData = async () => {
    const res = await bannerApi.list()
    banners.value = res.data
}

onMounted(loadData)

const handleAdd = () => { form.value = { sort: 0 }; dialogVisible.value = true }
const handleEdit = (row) => { form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => {
    if (form.value.id) await bannerApi.update(form.value.id, form.value)
    else await bannerApi.create(form.value)
    ElMessage.success('配置已生效')
    dialogVisible.value = false
    loadData()
}
const handleDelete = (id) => {
    ElMessageBox.confirm('确定移除该轮播图？').then(async () => {
        await bannerApi.delete(id)
        loadData()
    })
}
</script>

<style scoped>
.banner-preview { width: 100%; height: 80px; object-fit: cover; border-radius: 4px; }
.m-b-24 { margin-bottom: 24px; }
</style>
