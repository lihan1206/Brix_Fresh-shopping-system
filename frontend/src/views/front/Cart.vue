<template>
  <div class="cart-page page-container" v-loading="loading">
    <div class="section-title">我的购物车</div>
    
    <div v-if="cartItems.length > 0" class="cart-content">
      <div class="cart-table card p-0">
        <div class="table-header">
          <div class="col-check"><el-checkbox v-model="allSelected" @change="toggleAll">全选</el-checkbox></div>
          <div class="col-info">商品信息</div>
          <div class="col-price">单价</div>
          <div class="col-num">数量</div>
          <div class="col-total">小计</div>
          <div class="col-action">操作</div>
        </div>
        
        <div v-for="item in cartItems" :key="item.id" class="table-row">
          <div class="col-check">
            <el-checkbox v-model="item.selected" @change="checkSelect" />
          </div>
          <div class="col-info flex-center gap-16 pointer" @click="goToDetail(item.productId)">
            <img :src="item.image || '/placeholder.png'" class="item-img" />
            <div class="info-text">
              <h4 class="name">{{ item.name }}</h4>
              <p class="stock">库存充足</p>
            </div>
          </div>
          <div class="col-price">¥{{ item.price }}</div>
          <div class="col-num">
            <el-input-number v-model="item.quantity" :min="1" :max="item.stock" @change="(v) => updateQty(item, v)" />
          </div>
          <div class="col-total primary-text font-700">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          <div class="col-action">
            <el-button link type="danger" @click="removeItem(item)">删除</el-button>
          </div>
        </div>
      </div>

      <div class="cart-footer card m-t-24 flex-between">
        <div class="left flex-center gap-24">
          <el-button link @click="clearCart">清空购物车</el-button>
          <span>已选 <span class="primary-text font-700">{{ selectedCount }}</span> 件商品</span>
        </div>
        <div class="right flex-center gap-32">
          <div class="total">合计：<span class="total-price">¥{{ totalPrice.toFixed(2) }}</span></div>
          <el-button type="primary" size="large" class="btn-checkout" :disabled="selectedCount === 0" @click="goCheckout">
            去结算
          </el-button>
        </div>
      </div>
    </div>

    <div v-else class="empty-state card m-t-24">
      <el-icon class="empty-icon"><ShoppingCart /></el-icon>
      <h3>购物车还是空的</h3>
      <p>去挑点新鲜食材吧</p>
      <el-button type="primary" class="m-t-24" @click="router.push('/')">去逛逛</el-button>
    </div>

    <section class="section m-t-60">
        <div class="section-title">热销好货</div>
        <div class="product-grid">
           <div v-for="p in hotProducts" :key="p.id" class="product-card" @click="goToDetail(p.id)">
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cartApi, productApi } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const cartItems = ref([])
const hotProducts = ref([])
const loading = ref(false)
const allSelected = ref(false)

const loadData = async () => {
    loading.value = true
    try {
        const [cRes, hRes] = await Promise.all([
          cartApi.list(),
          productApi.recommended(4)
        ])
        cartItems.value = cRes.data.map(i => ({...i, selected: false}))
        hotProducts.value = hRes.data
        userStore.setCartCount(cartItems.value.length)
    } finally {
        loading.value = false
    }
}

onMounted(loadData)

const selectedItems = computed(() => cartItems.value.filter(i => i.selected))
const selectedCount = computed(() => selectedItems.value.length)
const totalPrice = computed(() => selectedItems.value.reduce((sum, i) => sum + i.price * i.quantity, 0))

const toggleAll = (val) => {
    cartItems.value.forEach(i => i.selected = val)
}

const checkSelect = () => {
    allSelected.value = cartItems.value.every(i => i.selected)
}

const updateQty = async (item, val) => {
    await cartApi.update(item.id, { quantity: val })
}

const removeItem = (item) => {
    ElMessageBox.confirm('确定要删除这件商品吗？', '提示', { type: 'warning' }).then(async () => {
        await cartApi.remove(item.id)
        loadData()
    })
}

const clearCart = () => {
    ElMessageBox.confirm('确定清空所有商品吗？', '提示', { type: 'warning' }).then(async () => {
        await cartApi.clearCart()
        loadData()
    })
}

const goCheckout = () => {
    // 携带选中的项目到结算页
    sessionStorage.setItem('checkoutItems', JSON.stringify(selectedItems.value))
    router.push('/order/confirm')
}

const goToDetail = (id) => router.push(`/product/${id}`)
</script>

<style scoped>
.cart-table { overflow: hidden; }
.table-header { display: flex; background: #fafafa; padding: 12px 24px; color: #666; font-size: 14px; border-bottom: 1px solid #eee; }
.table-row { display: flex; align-items: center; padding: 24px; border-bottom: 1px solid #f5f5f5; }
.table-row:last-child { border-bottom: none; }

.col-check { width: 80px; }
.col-info { flex: 4; }
.col-price { flex: 1.5; text-align: center; }
.col-num { flex: 2; text-align: center; }
.col-total { flex: 1.5; text-align: center; }
.col-action { flex: 1.5; text-align: center; }

.item-img { width: 80px; height: 80px; border-radius: 8px; object-fit: cover; }
.info-text .name { font-size: 16px; margin: 0 0 8px; }
.info-text .stock { font-size: 12px; color: var(--primary); }

.total-price { font-size: 28px; font-weight: 700; color: var(--danger); }
.btn-checkout { padding: 0 48px; font-size: 18px; font-weight: 700; background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%); border: none; color: #fff; }
.btn-checkout:hover { transform: scale(1.05); }

.p-0 { padding: 0 !important; }
.primary-text { color: var(--primary); }
.font-700 { font-weight: 700; }
.m-t-24 { margin-top: 24px; }
.m-t-60 { margin-top: 60px; }
.gap-16 { gap: 16px; }
.gap-24 { gap: 24px; }
.gap-32 { gap: 32px; }
</style>
