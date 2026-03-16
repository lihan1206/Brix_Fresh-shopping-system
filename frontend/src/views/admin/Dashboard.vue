<template>
  <div class="admin-dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="s in systemStats" :key="s.name">
        <div class="stat-card card">
          <div class="flex-between">
            <div class="stat-info">
              <p class="name">{{ s.name }}</p>
              <h2 class="val m-t-8">{{ s.val }}</h2>
            </div>
            <div class="icon-circle" :style="{ background: s.bg, color: s.color }">
              <el-icon><component :is="s.icon" /></el-icon>
            </div>
          </div>
          <p class="m-t-16 font-12"><span class="success-text">↑ 15%</span> 较上月增长</p>
        </div>
      </el-col>
    </el-row>

    <div class="m-t-24 flex gap-24">
      <div class="card flex-1">
        <div class="header m-b-20 flex-between">
            <h3>待审核列表</h3>
            <el-link type="primary" underline="never" @click="router.push('/admin/merchants')">管理所有</el-link>
        </div>
        <el-tabs v-model="activeAudit">
            <el-tab-pane :label="`商家入驻 (${auditMerchants.length})`" name="merchant">
                <el-table :data="auditMerchants" size="small">
                    <el-table-column prop="shopName" label="店铺名称" />
                    <el-table-column prop="phone" label="联系方式" />
                    <el-table-column label="动作">
                        <template #default>
                            <el-button link type="primary" @click="goAudit('merchant')">去审核</el-button>
                        </template>
                    </el-table-column>
                </el-table>
            </el-tab-pane>
            <el-tab-pane :label="`商品上架 (${auditProducts.length})`" name="product">
                <el-table :data="auditProducts" size="small">
                    <el-table-column prop="name" label="商品名称" />
                    <el-table-column prop="price" label="价格" />
                    <el-table-column label="动作">
                        <template #default>
                            <el-button link type="primary" @click="goAudit('product')">去审核</el-button>
                        </template>
                    </el-table-column>
                </el-table>
            </el-tab-pane>
        </el-tabs>
      </div>

      <div class="card" style="width: 400px">
        <h3 class="m-b-20">系统资源占用</h3>
        <div class="monitor-list">
            <div class="m-b-20">
                <div class="flex-between m-b-8 font-13"><span>CPU 使用率</span><span>42%</span></div>
                <el-progress :percentage="42" color="#2d8a4e" :show-text="false" />
            </div>
            <div class="m-b-20">
                 <div class="flex-between m-b-8 font-13"><span>内存占用</span><span>68%</span></div>
                 <el-progress :percentage="68" color="#f0a030" :show-text="false" />
            </div>
            <div>
                 <div class="flex-between m-b-8 font-13"><span>磁盘空间</span><span>24%</span></div>
                 <el-progress :percentage="24" color="#409eff" :show-text="false" />
            </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Shop, Money, Box } from '@element-plus/icons-vue'
import { adminApi } from '@/api'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeAudit = ref('merchant')
const systemStats = ref([
    { name: '累计注册用户', val: '0', icon: User, bg: '#e8f5e9', color: '#2e7d32', key: 'totalUsers' },
    { name: '活跃入驻商家', val: '0', icon: Shop, bg: '#fff3e0', color: '#ef6c00', key: 'activeMerchants' },
    { name: '本月交易总额', val: '¥0', icon: Money, bg: '#e3f2fd', color: '#1565c0', key: 'monthlyGmv' },
    { name: '全站在线商品', val: '0', icon: Box, bg: '#f3e5f5', color: '#7b1fa2', key: 'onlineProducts' },
])

const auditMerchants = ref([])
const auditProducts = ref([])

const fetchStats = async () => {
    try {
        const res = await adminApi.getDashboardStats()
        systemStats.value.forEach(s => {
            const rawVal = res.data[s.key] || 0
            if (s.key === 'monthlyGmv') {
                s.val = '¥' + Number(rawVal).toLocaleString()
            } else {
                s.val = Number(rawVal).toLocaleString()
            }
        })
        auditMerchants.value = res.data.auditMerchants || []
        auditProducts.value = res.data.auditProducts || []
    } catch (err) {
        console.error('Fetch dashboard stats failed', err)
    }
}

const goAudit = (type) => {
    if (type === 'merchant') router.push('/admin/merchants')
    else router.push('/admin/products')
}

onMounted(() => {
    fetchStats()
})
</script>

<style scoped>
.stat-card { padding: 24px; position: relative; overflow: hidden; }
.stat-info .name { font-size: 14px; color: #78909c; margin: 0; }
.stat-info .val { font-size: 28px; font-weight: 700; color: #263238; }
.icon-circle { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px; }
.monitor-list { padding: 10px 0; }
.font-13 { font-size: 13px; }
.m-b-8 { margin-bottom: 8px; }
.m-b-20 { margin-bottom: 20px; }
.m-t-8 { margin-top: 8px; }
.m-t-24 { margin-top: 24px; }
.success-text { color: #2d8a4e; }
</style>
