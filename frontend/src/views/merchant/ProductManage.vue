<template>
  <div class="merchant-products card">
    <div class="header flex-between m-b-24">
      <h3>我的商品库</h3>
      <div class="flex-center gap-12">
        <el-radio-group v-model="status" @change="loadProducts">
          <el-radio-button :value="''">全部</el-radio-button>
          <el-radio-button :value="1">在售中</el-radio-button>
          <el-radio-button :value="0">已下架</el-radio-button>
        </el-radio-group>
        <el-button type="primary" :icon="Plus" @click="handleCreate">发布新商品</el-button>
      </div>
    </div>

    <div class="filter-bar m-b-24 flex-between">
      <el-input v-model="keyword" placeholder="搜索商品名称..." class="w-300" @keyup.enter="loadProducts">
        <template #append><el-button :icon="Search" @click="loadProducts" /></template>
      </el-input>
      <el-select v-model="activeCat" placeholder="所属分类" clearable @change="loadProducts">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>

    <el-table :data="products" v-loading="loading" stripe>
      <el-table-column label="商品信息" min-width="280">
        <template #default="{row}">
          <div class="flex-center gap-12">
            <img :src="row.image || '/placeholder.png'" class="table-img" />
            <div>
              <p class="font-700 m-0">{{ row.name }}</p>
              <p class="text-muted font-12 m-t-4">ID: {{ row.id }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="价格" width="120">
        <template #default="{row}">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="sales" label="销量" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{row}">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已上架' : '已下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布日期" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="m-t-24 flex-end">
      <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadProducts()}" />
    </div>

    <!-- 编辑/新增弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '发布商品'" width="600px">
      <el-form :model="form" label-width="100px" label-position="top">
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="商品名称" required><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="分类" required>
              <el-select v-model="form.categoryId" class="w-full">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品描述"><el-input v-model="form.description" type="textarea" rows="3" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="8"><el-form-item label="价格"><el-input-number v-model="form.price" class="w-full" :precision="2" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="库存"><el-input-number v-model="form.stock" class="w-full" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="新鲜度(%)"><el-input-number v-model="form.freshness" class="w-full" :max="100" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
            <el-col :span="12"><el-form-item label="产地"><el-input v-model="form.origin" /></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="保质期"><el-input v-model="form.shelfLife" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="商品主图">
            <el-upload class="avatar-uploader" action="/api/upload/image" :show-file-list="false" :on-success="handleUploadSuccess" :headers="uploadHeaders">
                <img v-if="form.image" :src="form.image" class="avatar-img" />
                <el-icon v-else class="uploader-icon"><Plus /></el-icon>
            </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi, categoryApi } from '@/api'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const products = ref([])
const categories = ref([])
const total = ref(0)
const status = ref('')
const page = ref(1)
const keyword = ref('')
const activeCat = ref(null)

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ name: '', description: '', categoryId: null, price: 0, stock: 0, freshness: 100, origin: '', shelfLife: '', image: '' })

const uploadHeaders = { Authorization: 'Bearer ' + userStore.token }

const loadProducts = async () => {
    loading.value = true
    try {
        const res = await productApi.merchantList({ page: page.value, size: 10, keyword: keyword.value, status: status.value })
        products.value = res.data.records
        total.value = res.data.total
    } finally { loading.value = false }
}

onMounted(async () => {
    const catRes = await categoryApi.list()
    categories.value = catRes.data
    loadProducts()
})

const handleCreate = () => { isEdit.value = false; form.value = { freshness: 100 }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleUploadSuccess = (res) => { form.value.image = res.data }
const handleSave = async () => {
    saving.value = true
    try {
        if (isEdit.value) await productApi.merchantUpdate(form.value.id, form.value)
        else await productApi.merchantCreate(form.value)
        ElMessage.success('保存成功')
        dialogVisible.value = false
        loadProducts()
    } finally { saving.value = false }
}
const handleToggleStatus = async (row) => {
    await productApi.merchantUpdate(row.id, { ...row, status: row.status === 1 ? 0 : 1 })
    ElMessage.success('状态已变更')
    loadProducts()
}
const handleDelete = (id) => {
    ElMessageBox.confirm('确定删除该商品？').then(async () => {
        await productApi.merchantDelete(id)
        ElMessage.success('已删除')
        loadProducts()
    })
}
</script>

<style scoped>
.table-img { width: 50px; height: 50px; border-radius: 6px; object-fit: cover; }
.w-300 { width: 300px; }
.w-full { width: 100%; }
.m-b-24 { margin-bottom: 24px; }
.m-t-24 { margin-top: 24px; }
.avatar-uploader { border: 1px dashed #d9d9d9; border-radius: 8px; cursor: pointer; width: 120px; height: 120px; display: flex; align-items: center; justify-content: center; overflow: hidden; }
.avatar-uploader:hover { border-color: var(--primary); }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.uploader-icon { font-size: 28px; color: #8c939d; }

.flex-end { display: flex; justify-content: flex-end; }
</style>
