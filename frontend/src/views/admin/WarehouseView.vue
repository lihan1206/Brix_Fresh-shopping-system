<template>
  <div class="admin-warehouse card">
    <div class="header flex-between m-b-24">
      <h3>全站仓储实时监控</h3>
      <div class="flex-center gap-12">
          <el-button type="primary" plain @click="loadData">刷新动态</el-button>
      </div>
    </div>

    <el-table :data="warehouseData" v-loading="loading" stripe border>
      <el-table-column prop="productName" label="关联商品" min-width="180" />
      <el-table-column prop="shopId" label="所属商家 ID" width="120" align="center" />
      <el-table-column prop="quantity" label="库存余量" width="120">
          <template #default="{row}">
              <span :class="row.quantity < 20 ? 'danger-text font-700' : ''">{{row.quantity}}</span>
          </template>
      </el-table-column>
      <el-table-column prop="location" label="物理仓位" width="150" />
      <el-table-column prop="batchNo" label="入库批次" width="180" />
      <el-table-column prop="entryDate" label="入库时间" width="180" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { warehouseApi } from '@/api'

const loading = ref(false)
const warehouseData = ref([])

const loadData = async () => {
    loading.value = true
    try {
        const res = await warehouseApi.adminList({ page: 1, size: 100 })
        warehouseData.value = res.data.records
    } finally { loading.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.danger-text { color: var(--danger); }
.font-700 { font-weight: 700; }
</style>
