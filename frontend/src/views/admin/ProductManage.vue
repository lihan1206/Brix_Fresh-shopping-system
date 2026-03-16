<template>
  <div class="admin-products card">
    <div class="header flex-between m-b-24">
      <h3>平台全站商品管理</h3>
      <el-radio-group v-model="status" @change="loadProducts">
        <el-radio-button :value="''">全部</el-radio-button>
        <el-radio-button :value="1">在售中</el-radio-button>
        <el-radio-button :value="0">已下架</el-radio-button>
      </el-radio-group>
    </div>

    <el-table :data="products" v-loading="loading" stripe border>
      <el-table-column label="商品图" width="100">
        <template #default="{row}"><img :src="row.image" style="width:50px;height:50px;border-radius:4px" /></template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="150" />
      <el-table-column prop="shopName" label="所属商家" width="150" />
      <el-table-column prop="price" label="价格" width="120" />
      <el-table-column prop="sales" label="销量" width="100" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{row}">
          <el-tag :type="row.status === 1 ? 'success' : (row.status === 2 ? 'warning' : 'info')">
            {{ row.status === 1 ? '在售' : (row.status === 2 ? '待审核' : '下架') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{row}">
          <template v-if="row.status === 2">
            <el-button link type="success" @click="handleToggle(row, 1)">通过</el-button>
            <el-button link type="danger" @click="handleToggle(row, 0)">驳回</el-button>
          </template>
          <template v-else>
            <el-switch v-model="row.active" :active-value="1" :inactive-value="0" @change="handleToggle(row)" />
          </template>
          <el-button link type="danger" class="m-l-12" @click="handleDelete(row.id)">违规删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="m-t-24 flex-end">
        <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadProducts()}" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const products = ref([])
const total = ref(0)
const status = ref('')
const page = ref(1)

const loadProducts = async () => {
    loading.value = true
    try {
        const res = await productApi.adminList({ page: page.value, size: 10, keyword: '', status: status.value })
        products.value = res.data.records.map(p => ({...p, active: p.status}))
        total.value = res.data.total
    } finally { loading.value = false }
}

onMounted(loadProducts)

const handleToggle = async (row, targetStatus) => {
    const statusVal = targetStatus !== undefined ? targetStatus : row.active
    await productApi.adminUpdateStatus(row.id, statusVal)
    ElMessage.success('操作生效')
    loadProducts()
}

const handleDelete = (id) => {
    ElMessageBox.confirm('风险操作：确定永久下架并删除该商品？').then(async () => {
        await productApi.merchantDelete(id) // 复用删除接口
        loadProducts()
    })
}
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.m-t-24 { margin-top: 24px; }
.flex-end { display: flex; justify-content: flex-end; }
.m-l-12 { margin-left: 12px; }
</style>
