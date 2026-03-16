<template>
  <div class="merchant-orders card">
    <div class="header m-b-24">
      <h3>订单管理</h3>
    </div>

    <el-tabs v-model="status" @tab-change="loadOrders">
      <el-tab-pane label="全量订单" :name="null" />
      <el-tab-pane label="待发货" :name="1" />
      <el-tab-pane label="待收货" :name="2" />
      <el-tab-pane label="已完成" :name="3" />
      <el-tab-pane label="已取消" :name="4" />
    </el-tabs>

    <el-table ref="orderTable" :data="orders" v-loading="loading" stripe class="m-t-20">
      <el-table-column type="expand">
        <template #default="{row}">
          <div class="p-20 bg-f5">
            <h4 class="m-b-16">订单详情</h4>
            <el-table :data="row.items" border size="small">
              <el-table-column prop="productName" label="商品名称" />
              <el-table-column prop="price" label="购买单价" />
              <el-table-column prop="quantity" label="数量" />
              <el-table-column prop="subtotal" label="小计" />
            </el-table>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="totalAmount" label="总金额">
        <template #default="{row}">¥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="createdAt" label="下单时间" width="200" />
      <el-table-column prop="status" label="状态">
        <template #default="{row}">
          <el-tag :type="getStatusColor(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{row}">
          <el-button v-if="row.status === 1" type="primary" size="small" @click="handleShip(row.id)">发货</el-button>
          <el-button link type="primary" size="small" @click="toggleRow(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="m-t-24 flex-end">
      <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadOrders()}" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const status = ref(null)
const page = ref(1)
const orderTable = ref(null)

const toggleRow = (row) => {
    orderTable.value.toggleRowExpansion(row)
}

const loadOrders = async () => {
    loading.value = true
    try {
        const res = await orderApi.merchantList({ page: page.value, size: 10, status: status.value })
        orders.value = res.data.records
        total.value = res.data.total
    } finally { loading.value = false }
}

onMounted(loadOrders)

const getStatusText = (s) => ({ 1: '待发货', 2: '已发货', 3: '已完成', 4: '已取消' }[s] || '未知')
const getStatusColor = (s) => ({ 1: 'warning', 2: 'primary', 3: 'success', 4: 'info' }[s] || '')

const handleShip = (id) => {
    ElMessageBox.confirm('确认商品已打包出库？').then(async () => {
        await orderApi.merchantShip(id)
        ElMessage.success('已标记发货')
        loadOrders()
    })
}
</script>

<style scoped>
.m-b-24 { margin-bottom: 24px; }
.m-t-20 { margin-top: 20px; }
.m-t-24 { margin-top: 24px; }
.flex-end { display: flex; justify-content: flex-end; }
.bg-f5 { background: #fafafa; border-radius: 8px; }
.p-20 { padding: 20px; }
</style>
