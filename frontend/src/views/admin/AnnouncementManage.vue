<template>
  <div class="admin-announcements card">
    <div class="header flex-between m-b-24">
      <h3>系统公告发布中心</h3>
      <el-button type="primary" :icon="Notification" @click="addAnnouncement">发布新公告</el-button>
    </div>

    <el-table :data="announcements" v-loading="loading" stripe border>
        <el-table-column prop="title" label="公告标题" min-width="300" />
        <el-table-column prop="createdAt" label="发布时间" width="200" />
        <el-table-column label="动作" width="150" fixed="right">
            <template #default="{row}">
                <el-button link type="danger" @click="delAnnouncement(row.id)">撤回公告</el-button>
            </template>
        </el-table-column>
    </el-table>

    <!-- 公告弹窗 -->
    <el-dialog v-model="annDialog" title="拟定新公告" width="500px">
        <el-form label-position="top">
            <el-form-item label="标题" required><el-input v-model="annForm.title" placeholder="如：系统升级通知" /></el-form-item>
            <el-form-item label="正文内容"><el-input v-model="annForm.content" type="textarea" rows="5" placeholder="请填写具体详情..." /></el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="annDialog = false">取消</el-button>
            <el-button type="primary" @click="saveAnnouncement">立即发布</el-button>
        </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { announcementApi } from '@/api'
import { Notification } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const announcements = ref([])
const annDialog = ref(false)
const annForm = ref({})

const loadData = async () => {
    loading.value = true
    try {
        const res = await announcementApi.list({page:1, size:100})
        announcements.value = res.data.records
    } finally { loading.value = false }
}

onMounted(loadData)

const addAnnouncement = () => { annForm.value = {}; annDialog.value = true }
const saveAnnouncement = async () => {
    await announcementApi.create(annForm.value)
    ElMessage.success('公告已发布')
    annDialog.value = false
    loadData()
}
const delAnnouncement = (id) => {
    ElMessageBox.confirm('确定撤回？').then(async () => {
        await announcementApi.delete(id)
        loadData()
    })
}
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
</style>
