<template>
  <div class="search-page page-container">
    <div class="filter-card card m-b-24">
      <div class="filter-row">
        <span class="label">全部分类：</span>
        <div class="options">
          <span :class="['opt-item', !activeCat ? 'active' : '']" @click="handleCatChange(null)">全部</span>
          <span v-for="cat in categories" :key="cat.id" 
                :class="['opt-item', activeCat == cat.id ? 'active' : '']" 
                @click="handleCatChange(cat.id)">{{ cat.name }}</span>
        </div>
      </div>
      <div class="filter-row">
        <span class="label">价格区间：</span>
        <div class="flex-center gap-10">
          <el-input-number v-model="minPrice" placeholder="最低价" :controls="false" size="small" style="width:100px" />
          <span>-</span>
          <el-input-number v-model="maxPrice" placeholder="最高价" :controls="false" size="small" style="width:100px" />
          <el-button type="primary" size="small" @click="loadProducts">确定</el-button>
        </div>
      </div>
    </div>

    <div class="sort-bar flex-between m-b-24">
      <div class="flex-center gap-24">
        <span :class="['sort-item', !sortBy ? 'active' : '']" @click="handleSort(null)">综合排序</span>
        <span :class="['sort-item', sortBy === 'sales' ? 'active' : '']" @click="handleSort('sales')">销量</span>
        <span :class="['sort-item', sortBy === 'price_asc' ? 'active' : '']" @click="handleSort('price_asc')">价格 ↑</span>
        <span :class="['sort-item', sortBy === 'price_desc' ? 'active' : '']" @click="handleSort('price_desc')">价格 ↓</span>
      </div>
      <div class="total-info">共找到 <span class="primary-text">{{ total }}</span> 件商品</div>
    </div>

    <div class="product-grid" v-loading="loading">
      <div v-for="p in products" :key="p.id" class="product-card" @click="goToDetail(p.id)">
        <img :src="p.image || '/placeholder.png'" class="product-image" />
        <div class="product-info">
          <h3 class="product-name">{{ p.name }}</h3>
          <p class="product-origin">{{ p.origin }} | 已售 {{ p.sales }}</p>
          <div class="flex-between">
            <span class="product-price"><span>¥</span>{{ p.price }}</span>
            <el-button circle plain size="small" type="primary" @click.stop="addToCart(p)">
              <el-icon><Plus /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state m-t-60" v-if="!loading && products.length === 0">
      <el-icon class="empty-icon"><Search /></el-icon>
      <p>抱歉，没有找到匹配的商品，换个关键词试试吧</p>
    </div>

    <div class="flex-center m-t-60" v-if="total > size">
      <el-pagination 
        v-model:current-page="page" 
        :page-size="size" 
        background 
        layout="prev, pager, next" 
        :total="total" 
        @current-change="loadProducts"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi, categoryApi, cartApi } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const products = ref([])
const categories = ref([])
const total = ref(0)
const loading = ref(false)

const page = ref(1)
const size = ref(12)
const activeCat = ref(route.query.cat || null)
const minPrice = ref(null)
const maxPrice = ref(null)
const sortBy = ref(null)

onMounted(async () => {
  const catRes = await categoryApi.list()
  categories.value = catRes.data
  loadProducts()
})

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await productApi.list({
      page: page.value,
      size: size.value,
      categoryId: activeCat.value,
      keyword: route.query.q,
      minPrice: minPrice.value,
      maxPrice: maxPrice.value,
      sortBy: sortBy.value
    })
    products.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

watch(() => route.query, () => {
  activeCat.value = route.query.cat || null
  loadProducts()
})

const handleCatChange = (id) => {
  activeCat.value = id
  page.value = 1
  loadProducts()
}

const handleSort = (sort) => {
  sortBy.value = sort
  page.value = 1
  loadProducts()
}

const goToDetail = (id) => router.push(`/product/${id}`)

const addToCart = async (p) => {
  if (!userStore.isLoggedIn) return router.push('/login')
  await cartApi.add({ productId: p.id, quantity: 1 })
  ElMessage.success('已加入购物车')
  const cartRes = await cartApi.list()
  userStore.setCartCount(cartRes.data.length)
}
</script>

<style scoped>
.filter-card { padding: 20px 30px; }
.filter-row { display: flex; align-items: flex-start; padding: 12px 0; border-bottom: 1px dashed #eee; }
.filter-row:last-child { border-bottom: none; }
.filter-row .label { width: 100px; font-weight: 500; color: var(--text-muted); padding-top: 4px; }
.options { display: flex; flex-wrap: wrap; gap: 8px; flex: 1; }
.opt-item { padding: 4px 12px; border-radius: 4px; cursor: pointer; transition: all 0.2s; }
.opt-item:hover { color: var(--primary); }
.opt-item.active { background: var(--primary); color: #fff; }

.sort-bar { padding: 12px 24px; background: #fff; border-radius: 8px; }
.sort-item { cursor: pointer; font-size: 14px; color: var(--text-main); transition: color 0.2s; }
.sort-item:hover, .sort-item.active { color: var(--primary); font-weight: 500; }
.primary-text { color: var(--primary); font-weight: 700; }

.product-grid { min-height: 400px; }
.m-b-24 { margin-bottom: 24px; }
.m-t-60 { margin-top: 60px; }
.gap-24 { gap: 24px; }
</style>
