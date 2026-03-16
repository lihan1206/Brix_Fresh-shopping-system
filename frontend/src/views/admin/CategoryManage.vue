<template>
  <div class="admin-categories card">
    <div class="header flex-between m-b-24">
      <h3>类目与公告管理</h3>
      <div class="gap-12 flex">
          <el-button type="primary" :icon="Plus" @click="addCategory">新增分类</el-button>
          <el-button type="success" :icon="Notification" @click="addAnnouncement">发布公告</el-button>
      </div>
    </div>

    <el-tabs type="border-card">
        <el-tab-pane label="商品分类管理">
            <el-table :data="categories" stripe>
                <el-table-column prop="id" label="ID" width="100" />
                <el-table-column prop="name" label="分类名称" />
                <el-table-column prop="sort" label="排序权重" width="150" />
                <el-table-column label="动作" width="150">
                    <template #default="{row}">
                        <el-button link type="primary" @click="editCategory(row)">编辑</el-button>
                        <el-button link type="danger" @click="delCategory(row.id)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="全站公告管理">
            <el-table :data="announcements" stripe>
                <el-table-column prop="title" label="公告标题" min-width="300" />
                <el-table-column prop="createdAt" label="发布时间" width="200" />
                <el-table-column label="动作" width="150">
                    <template #default="{row}">
                        <el-button link type="danger" @click="delAnnouncement(row.id)">撤回</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-tab-pane>
    </el-tabs>

    <!-- 分类编辑弹窗 -->
    <el-dialog v-model="catDialog" title="分类维护" width="400px">
        <el-form label-position="top">
            <el-form-item label="名称" required><el-input v-model="catForm.name" /></el-form-item>
            <el-form-item label="排序"><el-input-number v-model="catForm.sort" /></el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="catDialog = false">取消</el-button>
            <el-button type="primary" @click="saveCategory">保存</el-button>
        </template>
    </el-dialog>

    <!-- 公告弹窗 -->
    <el-dialog v-model="annDialog" title="发布公告" width="500px">
        <el-form label-position="top">
            <el-form-item label="标题" required><el-input v-model="annForm.title" /></el-form-item>
            <el-form-item label="正文"><el-input v-model="annForm.content" type="textarea" rows="5" /></el-form-item>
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
import { categoryApi, announcementApi } from '@/api'
import { Plus, Notification } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const announcements = ref([])
const catDialog = ref(false)
const catForm = ref({})
const annDialog = ref(false)
const annForm = ref({})

const loadData = async () => {
    const [cRes, aRes] = await Promise.all([categoryApi.list(), announcementApi.list({page:1, size:100})])
    categories.value = cRes.data
    announcements.value = aRes.data.records
}

onMounted(loadData)

const addCategory = () => { catForm.value = { sort: 0 }; catDialog.value = true }
const editCategory = (row) => { catForm.value = { ...row }; catDialog.value = true }
const saveCategory = async () => {
    if (catForm.value.id) await categoryApi.update(catForm.value.id, catForm.value)
    else await categoryApi.create(catForm.value)
    ElMessage.success('分类已更新')
    catDialog.value = false
    loadData()
}
const delCategory = (id) => {
    ElMessageBox.confirm('确定删除？').then(async () => {
        await categoryApi.delete(id)
        loadData()
    })
}

const addAnnouncement = () => { annForm.value = {}; annDialog.value = true }
const saveAnnouncement = async () => {
    await announcementApi.create(annForm.value)
    ElMessage.success('公告已发布')
    annDialog.value = false
    loadData()
}
const delAnnouncement = (id) => {
    ElMessageBox.confirm('撤回后用户将不再可见，确定？').then(async () => {
        await announcementApi.delete(id)
        loadData()
    })
}
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.gap-12 { gap: 12px; }
</style>
