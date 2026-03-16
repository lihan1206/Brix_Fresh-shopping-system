<template>
  <div class="merchant-dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <div class="stat-card card">
          <div class="stat-header flex-between">
            <span class="label">{{ stat.label }}</span>
            <el-icon :class="stat.type"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-value m-t-16">{{ stat.value }}</div>
          <div class="stat-footer m-t-12">
            <span class="trend" :class="stat.trend > 0 ? 'up' : 'down'">
              {{ stat.trend > 0 ? '+' : '' }}{{ stat.trend }}% 
            </span>
            <span class="text-muted">较昨日</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <div class="m-t-24 flex-between gap-24">
      <div class="recent-orders card flex-1">
        <div class="header flex-between m-b-20">
          <h3>最近订单</h3>
          <el-button link type="primary" @click="router.push('/merchant/orders')">查看全部</el-button>
        </div>
        <el-table :data="recentOrders" stripe style="width: 100%">
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column prop="totalAmount" label="总额">
            <template #default="{row}">¥{{ row.totalAmount }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="{row}">
              <el-tag :type="row.status === 1 ? 'warning' : 'success'">{{ row.status === 1 ? '待发货' : '已发货' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="下单时间" />
        </el-table>
      </div>

      <div class="shop-notice card" style="width: 320px">
        <h3 class="m-b-20">管理通告</h3>
        <div class="notice-list">
          <div v-for="i in 3" :key="i" class="notice-item">
            <div class="title">关于春季大促活动报名的通知</div>
            <div class="time">2026-03-01 10:22</div>
          </div>
          <el-button class="w-full m-t-20" plain>查看更多通知</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi, adminApi } from '@/api'
import { Money, ShoppingCart, Box, Star } from '@element-plus/icons-vue'

const router = useRouter()
const recentOrders = ref([])
const stats = ref([
  { label: '今日营收', value: '¥0', icon: Money, trend: 0, type: 'primary-t' },
  { label: '待处理订单', value: '0', icon: ShoppingCart, trend: 0, type: 'warning-t' },
  { label: '销售商品数', value: '0', icon: Box, trend: 0, type: 'success-t' },
  { label: '店铺评分', value: '5.0', icon: Star, trend: 0, type: 'danger-t' },
])

onMounted(async () => {
  try {
    const [statRes, orderRes] = await Promise.all([
      adminApi.getMerchantDashboardStats(),
      orderApi.merchantList({ page: 1, size: 5 })
    ])
    
    if (statRes.data) {
      const s = statRes.data
      stats.value[0].value = '¥' + (s.todayRevenue || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })
      stats.value[1].value = s.pendingOrders || 0
      stats.value[2].value = (s.totalSales || 0).toString()
      stats.value[3].value = (s.shopRating || 5.0).toFixed(1)
    }
    
    if (orderRes.data) {
      recentOrders.value = orderRes.data.records
    }
  } catch (e) {
    console.error('Failed to load dashboard data', e)
    ElMessage.error('加载面板数据失败')
  }
})
</script>

<style scoped>
.stat-card { padding: 24px; }
.stat-header .label { color: #888; font-size: 14px; font-weight: 500; }
.stat-header .el-icon { font-size: 24px; padding: 8px; border-radius: 12px; }
.primary-t { background: #e8f5ee; color: var(--primary); }
.warning-t { background: #fff8e1; color: #ff8f00; }
.success-t { background: #e3f2fd; color: #0277bd; }
.danger-t { background: #fce4ec; color: #c62828; }

.stat-value { font-size: 32px; font-weight: 700; color: #1a1a1a; }
.stat-footer { font-size: 13px; }
.trend.up { color: var(--primary); font-weight: 700; }
.trend.down { color: var(--danger); font-weight: 700; }

.notice-item { padding: 12px 0; border-bottom: 1px dashed #eee; }
.notice-item:last-child { border-bottom: none; }
.notice-item .title { font-size: 14px; color: #333; margin-bottom: 4px; cursor: pointer; }
.notice-item .title:hover { color: var(--primary); }
.notice-item .time { font-size: 12px; color: #999; }

.m-t-24 { margin-top: 24px; }
.m-t-16 { margin-top: 16px; }
.m-t-12 { margin-top: 12px; }
.m-b-20 { margin-bottom: 20px; }
.w-full { width: 100%; }
</style>
