<template>
  <div class="merchant-outbound card">
    <h3 class="m-b-24">出库流水记录</h3>
    
    <el-table :data="records" v-loading="loading" stripe border>
      <el-table-column prop="id" label="记录 ID" width="100" />
      <el-table-column prop="productName" label="关联商品" min-width="200" />
      <el-table-column prop="batchNo" label="批次" width="180" />
      <el-table-column prop="quantity" label="出库数量" width="120" />
      <el-table-column prop="reason" label="出库说明" min-width="250" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="操作时间" width="200" />
    </el-table>

    <div class="m-t-24 flex-end">
      <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadRecords()}" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { warehouseApi } from '@/api'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const page = ref(1)

const loadRecords = async () => {
    loading.value = true
    try {
        const res = await warehouseApi.merchantOutboundList({ page: page.value, size: 10 })
        records.value = res.data.records
        total.value = res.data.total
    } finally { loading.value = false }
}

onMounted(loadRecords)
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.m-t-24 { margin-top: 24px; }
.flex-end { display: flex; justify-content: flex-end; }
</style>
