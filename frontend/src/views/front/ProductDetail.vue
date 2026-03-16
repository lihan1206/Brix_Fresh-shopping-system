<template>
  <div class="product-detail page-container" v-loading="loading">
    <div v-if="product" class="detail-card card">
      <el-row :gutter="60">
        <el-col :span="10">
          <div class="image-box">
            <img :src="product.image || '/placeholder.png'" class="main-image" />
            <div class="fresh-badge" v-if="product.freshness > 90">极鲜直供</div>
          </div>
        </el-col>
        <el-col :span="14">
          <div class="info-panel">
            <div class="merchant-info m-b-16">
              <span class="shop-tag">官方直营</span>
              <span class="shop-name">{{ product.shopName }}</span>
            </div>
            <h1 class="p-name">{{ product.name }}</h1>
            <p class="p-desc">{{ product.description }}</p>
            
            <div class="price-box m-t-24">
              <div class="price-row">
                <span class="label">售价</span>
                <span class="price"><span>¥</span>{{ product.price }}</span>
              </div>
              <div class="stats-row flex-between m-t-16">
                <span>产地：{{ product.origin }}</span>
                <span>累计销量：{{ product.sales }}</span>
                <span>库存：{{ product.stock }} {{ product.unit || '件' }}</span>
              </div>
            </div>

            <div class="buy-section m-t-32">
              <div class="label m-b-12">数量</div>
              <div class="flex-center gap-20">
                <el-input-number v-model="quantity" :min="1" :max="product.stock" />
                <el-button type="primary" size="large" class="btn-cart" @click="handleAddToCart">加入购物车</el-button>
                <el-button type="danger" size="large" class="btn-buy" @click="handleBuyNow">立即购买</el-button>
              </div>
            </div>

            <div class="service-points m-t-40">
              <div class="point-item"><el-icon><CircleCheckFilled /></el-icon> 48小时送达</div>
              <div class="point-item"><el-icon><CircleCheckFilled /></el-icon> 产地直采</div>
              <div class="point-item"><el-icon><CircleCheckFilled /></el-icon> 损坏必赔</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="m-t-40 content-tabs">
      <el-tabs v-model="activeTab" class="card p-24">
        <el-tab-pane label="商品详情" name="detail">
          <div class="rich-content">
            <p class="section-title">产品参数</p>
            <el-descriptions :column="2" border>
                <el-descriptions-item label="保质期">{{ product?.shelfLife }}</el-descriptions-item>
                <el-descriptions-item label="储藏方法">阴凉干燥处/冷藏</el-descriptions-item>
                <el-descriptions-item label="新鲜度指数">{{ product?.freshness }}%</el-descriptions-item>
                <el-descriptions-item label="发货产地">{{ product?.origin }}</el-descriptions-item>
            </el-descriptions>
            <div class="m-t-24">
              <img v-for="i in 3" :key="i" :src="product?.image" style="width:100%;margin-top:10px;border-radius:12px" />
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="用户评价" name="review">
            <div class="review-list">
                <div v-for="r in reviews" :key="r.id" class="review-item">
                    <div class="r-user flex-between">
                        <span class="u-name">用户 ID: {{ r.userId }}</span>
                        <el-rate v-model="r.rating" disabled />
                    </div>
                    <p class="r-content">{{ r.content }}</p>
                    <div class="r-time">{{ r.createdAt }}</div>
                </div>
                <div v-if="reviews.length === 0" class="empty-state">暂无评论</div>
            </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 猜你喜欢 -->
    <section class="section m-t-60">
        <div class="section-title">猜你喜欢</div>
        <div class="product-grid">
          <div v-for="p in recommendations" :key="p.id" class="product-card" @click="goToDetail(p.id)">
            <img :src="p.image || '/placeholder.png'" class="product-image" />
            <div class="product-info">
              <h3 class="product-name">{{ p.name }}</h3>
              <p class="product-price">¥{{ p.price }}</p>
            </div>
          </div>
        </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi, cartApi } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { CircleCheckFilled } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const product = ref(null)
const recommendations = ref([])
const reviews = ref([])
const loading = ref(false)
const quantity = ref(1)
const activeTab = ref('detail')

const loadAll = async () => {
    loading.value = true
    try {
        const id = route.params.id
        const [pRes, rRes, revRes] = await Promise.all([
          productApi.detail(id),
          productApi.recommended(4),
          productApi.reviews(id)
        ])
        product.value = pRes.data
        recommendations.value = rRes.data
        reviews.value = revRes.data
    } finally {
        loading.value = false
    }
}

onMounted(loadAll)
watch(() => route.params.id, loadAll)

const handleAddToCart = async () => {
  if (!userStore.isLoggedIn) return router.push('/login')
  await cartApi.add({ productId: product.value.id, quantity: quantity.value })
  ElMessage.success('成功加入购物车')
  const cartRes = await cartApi.list()
  userStore.setCartCount(cartRes.data.length)
}

const handleBuyNow = async () => {
  if (!userStore.isLoggedIn) return router.push('/login')
  // 这里简化逻辑，直接进入确认页并带上参数
  router.push({
    path: '/order/confirm',
    query: { productId: product.value.id, qty: quantity.value }
  })
}

const goToDetail = (id) => router.push(`/product/${id}`)
</script>

<style scoped>
.image-box { position: relative; border-radius: 16px; overflow: hidden; background: #fff; box-shadow: var(--shadow-sm); }
.main-image { width: 100%; aspect-ratio: 1; object-fit: cover; }
.fresh-badge { position: absolute; top: 20px; right: 20px; background: rgba(45, 138, 78, 0.9); color: #fff; padding: 6px 16px; border-radius: 100px; font-weight: 700; font-size: 14px; }

.info-panel { padding: 10px 0; }
.shop-tag { background: #e8f5ee; color: var(--primary); padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 700; margin-right: 12px; }
.shop-name { color: var(--text-muted); font-size: 14px; }
.p-name { font-size: 32px; font-weight: 700; color: var(--text-main); margin-bottom: 12px; }
.p-desc { color: var(--text-muted); font-size: 16px; line-height: 1.6; }

.price-box { background: #fafafa; padding: 24px; border-radius: 12px; }
.price-row .label { color: #888; margin-right: 20px; font-size: 14px; }
.price-row .price { color: var(--danger); font-size: 32px; font-weight: 700; }
.price-row .price span { font-size: 18px; margin-right: 4px; }
.stats-row { color: #999; font-size: 14px; border-top: 1px solid #eee; padding-top: 16px; }

.btn-cart { flex: 1; height: 54px; border-radius: 12px; font-size: 16px; font-weight: 600; border: 2px solid var(--primary); color: var(--primary); background: #fff; }
.btn-cart:hover { background: var(--primary-light); }
.btn-buy { flex: 1.5; height: 54px; border-radius: 12px; font-size: 18px; font-weight: 700; background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%); border: none; color: #fff; }
.btn-buy:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(45,138,78,0.3); }

.service-points { display: flex; gap: 32px; color: #666; font-size: 14px; }
.point-item .el-icon { color: var(--primary); margin-right: 4px; }

.review-item { padding: 20px 0; border-bottom: 1px solid #f0f0f0; }
.r-user { margin-bottom: 8px; font-weight: 500; }
.r-content { color: #444; margin-bottom: 8px; }
.r-time { color: #999; font-size: 12px; }

.m-t-24 { margin-top: 24px; }
.m-t-32 { margin-top: 32px; }
.m-t-40 { margin-top: 40px; }
.m-t-60 { margin-top: 60px; }
.m-b-12 { margin-bottom: 12px; }
.m-b-16 { margin-bottom: 16px; }
.p-24 { padding: 24px; }
</style>
