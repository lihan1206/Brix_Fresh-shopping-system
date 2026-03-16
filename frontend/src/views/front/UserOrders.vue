<template>
  <div class="orders-page page-container" v-loading="loading">
    <div class="section-title">我的订单</div>
    
    <div class="filter-card card m-b-24">
      <el-tabs v-model="status" @tab-change="loadOrders">
        <el-tab-pane label="全部订单" :name="null"></el-tab-pane>
        <el-tab-pane label="待发货" :name="1"></el-tab-pane>
        <el-tab-pane label="待收货" :name="2"></el-tab-pane>
        <el-tab-pane label="已完成" :name="3"></el-tab-pane>
        <el-tab-pane label="已取消" :name="4"></el-tab-pane>
      </el-tabs>
    </div>

    <div class="order-list">
      <div v-for="order in orders" :key="order.id" class="order-item card m-b-20 p-0 overflow-hidden">
        <div class="order-header flex-between p-16 bg-f5">
          <div class="left flex-center gap-24 font-14">
            <span class="m-r-16">{{ order.createdAt }}</span>
            <span class="text-muted">订单号：{{ order.orderNo }}</span>
          </div>
          <div class="right font-14 font-700" :class="getStatusColor(order.status)">
            {{ getStatusText(order.status) }}
          </div>
        </div>
        
        <div class="order-body p-24">
          <div class="items-area flex-1">
            <div v-for="item in order.items" :key="item.id" class="item-row flex-center m-b-16">
              <img :src="item.productImage || '/placeholder.png'" class="item-img" />
              <div class="item-info flex-1">
                <h4 class="name">{{ item.productName }}</h4>
                <p class="text-muted">单价: ¥{{ item.price }} × {{ item.quantity }}</p>
              </div>
              <div v-if="order.status === 3" class="item-action">
                <el-button link :type="item.isReviewed ? 'info' : 'success'" size="small" @click="showReviewDialog(order, item)">
                  {{ item.isReviewed ? '查看评价' : '评价晒单' }}
                </el-button>
              </div>
            </div>
          </div>
          
          <el-divider direction="vertical" style="height: auto" />
          
          <div class="price-area text-center" style="width:120px">
            <p class="font-18 font-700">¥{{ order.totalAmount }}</p>
            <p class="font-12 text-muted">包含运费：¥0.00</p>
          </div>
          
          <el-divider direction="vertical" style="height: auto" />
          
          <div class="action-area text-center" style="width:150px">
            <el-button v-if="order.status === 2" type="primary" size="small" @click="handleReceive(order.id)">确认收货</el-button>
            <el-button v-if="order.status === 1" plain size="small" @click="handleCancel(order.id)">取消订单</el-button>
            <el-button link @click="goToDetail(order.id)">订单详情</el-button>
          </div>
        </div>
      </div>
      
      <div v-if="orders.length === 0" class="empty-state m-t-40 card">
        <el-icon class="empty-icon"><Document /></el-icon>
        <p>暂无相关订单记录</p>
      </div>
    </div>

    <div class="m-t-40 flex-center" v-if="total > 10">
      <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadOrders()}" />
    </div>

    <el-dialog v-model="reviewDialog" :title="reviewForm.isReadOnly ? '评价详情' : '商品评论'" width="450px">
        <el-form label-position="top">
            <el-form-item label="评分">
                <el-rate v-model="reviewForm.rating" :disabled="reviewForm.isReadOnly" />
            </el-form-item>
            <el-form-item label="评价内容">
                <el-input v-model="reviewForm.content" type="textarea" rows="4" :placeholder="reviewForm.isReadOnly ? '' : '分享您的使用体验...'" :readonly="reviewForm.isReadOnly" />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="reviewDialog = false">{{ reviewForm.isReadOnly ? '关闭' : '取消' }}</el-button>
            <el-button v-if="!reviewForm.isReadOnly" type="primary" @click="submitReview" :loading="reviewLoading">提交评价</el-button>
        </template>
    </el-dialog>

    <el-dialog v-model="detailDialog" title="订单详情" width="700px" custom-class="order-detail-dialog">
        <div v-if="detailOrder" class="detail-content p-20">
            <div class="detail-section m-b-24">
                <h4 class="m-b-12">基本信息</h4>
                <el-descriptions :column="2" border>
                    <el-descriptions-item label="订单编号">{{ detailOrder.orderNo }}</el-descriptions-item>
                    <el-descriptions-item label="当前状态">
                        <el-tag :type="getStatusColor(detailOrder.status)">{{ getStatusText(detailOrder.status) }}</el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="下单时间">{{ detailOrder.createdAt }}</el-descriptions-item>
                    <el-descriptions-item label="订单金额" class-name="price-text">¥{{ detailOrder.totalAmount }}</el-descriptions-item>
                </el-descriptions>
            </div>

            <div class="detail-section m-b-24">
                <h4 class="m-b-12">收货信息</h4>
                <div v-if="detailOrder.address" class="address-box bg-f5 p-16">
                    <p><strong>收货人：</strong>{{ detailOrder.address.receiver }} ({{ detailOrder.address.phone }})</p>
                    <p class="m-t-8"><strong>详细地址：</strong>{{ detailOrder.address.province }}{{ detailOrder.address.city }}{{ detailOrder.address.district }} {{ detailOrder.address.detail }}</p>
                </div>
            </div>

            <div class="detail-section">
                <h4 class="m-b-12">商品清单</h4>
                <el-table :data="detailOrder.items" border stripe size="small">
                    <el-table-column label="商品">
                        <template #default="{row}">
                            <div class="flex-center gap-12">
                                <img :src="row.productImage || '/placeholder.png'" class="mini-img" />
                                <span>{{ row.productName }}</span>
                            </div>
                        </template>
                    </el-table-column>
                    <el-table-column prop="price" label="单价" width="100">
                        <template #default="{row}">¥{{ row.price }}</template>
                    </el-table-column>
                    <el-table-column prop="quantity" label="数量" width="80" />
                    <el-table-column label="操作" width="100">
                        <template #default="{row}">
                            <el-button v-if="detailOrder.status === 3" link :type="row.isReviewed ? 'info' : 'success'" size="small" @click="showReviewDialog(detailOrder, row)">
                                {{ row.isReviewed ? '查看' : '评价' }}
                            </el-button>
                        </template>
                    </el-table-column>
                </el-table>
            </div>
        </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi, productApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const status = ref(null)
const page = ref(1)

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.userList({ page: page.value, size: 10, status: status.value })
    orders.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

onMounted(loadOrders)

const getStatusText = (s) => {
  const map = { 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
  return map[s] || '未知状态'
}

const getStatusColor = (s) => {
  const map = { 1: 'text-warning', 2: 'text-primary', 3: 'text-success', 4: 'text-muted' }
  return map[s] || ''
}

const handleReceive = (id) => {
  ElMessageBox.confirm('确认已收到商品？').then(async () => {
    await orderApi.receive(id)
    ElMessage.success('已确认收货')
    loadOrders()
  })
}

const handleCancel = (id) => {
    ElMessageBox.confirm('确定取消订单并退款？').then(async () => {
        await orderApi.cancel(id)
        ElMessage.success('订单已取消')
        loadOrders()
    })
}

const reviewDialog = ref(false)
const reviewLoading = ref(false)
const selectedOrder = ref(null)
const selectedItem = ref(null)
const reviewForm = ref({ rating: 5, content: '', isReadOnly: false })

const detailDialog = ref(false)
const detailOrder = ref(null)

const goToDetail = (id) => {
    detailOrder.value = orders.value.find(o => o.id === id)
    detailDialog.value = true
}

const showReviewDialog = async (order, item) => {
    selectedOrder.value = order
    selectedItem.value = item
    reviewForm.value = { rating: 5, content: '', isReadOnly: false }
    
    if (item.isReviewed) {
        try {
            const res = await productApi.getReviewCheck({ orderId: order.id, productId: item.productId })
            if (res.data) {
                reviewForm.value.rating = res.data.rating
                reviewForm.value.content = res.data.content
                reviewForm.value.isReadOnly = true
            }
        } catch (e) {
            console.error('Failed to fetch review', e)
        }
    }
    reviewDialog.value = true
}

const submitReview = async () => {
    if (!reviewForm.value.content) return ElMessage.warning('请输入评价内容')
    reviewLoading.value = true
    try {
        await productApi.submitReview({
            orderId: selectedOrder.value.id,
            productId: selectedItem.value.productId,
            rating: reviewForm.value.rating,
            content: reviewForm.value.content
        })
        ElMessage.success('感谢您的评价')
        reviewDialog.value = false
        loadOrders()
    } finally {
        reviewLoading.value = false
    }
}
</script>

<style scoped>
.bg-f5 { background: #fafafa; }
.order-item { border: 1px solid #f0f0f0; transition: all 0.3s; }
.order-item:hover { border-color: var(--primary); box-shadow: var(--shadow-sm); }
.order-body { display: flex; align-items: stretch; }
.item-img { width: 60px; height: 60px; border-radius: 4px; object-fit: cover; margin-right: 16px; }
.item-info .name { margin: 0 0 4px; font-weight: 500; }

.text-warning { color: #f0a030; }
.text-primary { color: var(--primary); }
.text-success { color: #2d8a4e; }
.text-muted { color: #999; }

.p-16 { padding: 16px; }
.p-20 { padding: 20px; }
.m-b-12 { margin-bottom: 12px; }
.m-t-8 { margin-top: 8px; }
.mini-img { width: 40px; height: 40px; border-radius: 4px; object-fit: cover; }
.address-box { border-radius: 8px; font-size: 14px; line-height: 1.6; }
.price-text { color: var(--el-color-danger); font-weight: 700; }
.action-area { display: flex; align-items: center; justify-content: center; gap: 8px; flex-wrap: wrap; }
.font-18 { font-size: 18px; }
.font-14 { font-size: 14px; }
.m-r-16 { margin-right: 16px; }
</style>
