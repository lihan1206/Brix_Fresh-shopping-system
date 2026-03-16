<template>
  <div class="order-confirm page-container" v-loading="loading">
    <div class="section-title">确认订单信息</div>

    <el-row :gutter="30">
      <el-col :span="16">
        <!-- 收货地址 -->
        <div class="address-section card m-b-24">
          <div class="flex-between m-b-16">
            <h3 class="flex-center gap-8"><el-icon><Location /></el-icon> 收货人信息</h3>
            <el-button link type="primary" @click="showAddressDialog = true">管理收获地址</el-button>
          </div>
          <div class="address-list">
            <div v-for="addr in addresses" :key="addr.id" 
                 :class="['address-item', selectedAddressId === addr.id ? 'active' : '']"
                 @click="selectedAddressId = addr.id">
              <div class="addr-header flex-between">
                <span class="name">{{ addr.receiver }}</span>
                <span class="phone">{{ addr.phone }}</span>
              </div>
              <div class="addr-body m-t-8">{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detail }}</div>
              <div class="addr-badge" v-if="addr.isDefault === 1">默认地址</div>
            </div>
            <div class="address-item add-btn flex-center column" @click="showAddressDialog = true">
              <el-icon><Plus /></el-icon>
              <span>添加新地址</span>
            </div>
          </div>
        </div>

        <!-- 商品清单 -->
        <div class="items-section card">
          <h3 class="m-b-24">商品清单</h3>
          <div v-for="item in checkoutItems" :key="item.id" class="item-row flex-center">
            <img :src="item.image || '/placeholder.png'" class="item-img" />
            <div class="item-info flex-1">
              <h4 class="name">{{ item.name }}</h4>
              <p class="price">¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
            <div class="item-subtotal font-700">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
      </el-col>
      
      <el-col :span="8">
        <div class="summary-card card sticky-top">
          <h3 class="m-b-24">订单概览</h3>
          <div class="summary-line flex-between m-b-12">
            <span>商品总价</span>
            <span>¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <div class="summary-line flex-between m-b-12">
            <span>运费</span>
            <span class="success-text">免运费</span>
          </div>
          <div class="summary-line flex-between m-b-24">
              <span>实付款</span>
              <span class="total-amount">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <el-divider />
          <div class="addr-summary m-b-24" v-if="selectedAddress">
            <p>寄送至：{{ selectedAddress.province }} {{ selectedAddress.detail }}</p>
            <p>收货人：{{ selectedAddress.receiver }} {{ selectedAddress.phone }}</p>
          </div>
          <el-button type="primary" size="large" class="w-full btn-submit" :loading="submitting" @click="handleSubmit">
            提交订单并支付
          </el-button>
          <p class="m-t-16 text-center text-muted font-12">提交订单即表示您同意《交易条款》</p>
        </div>
      </el-col>
    </el-row>

    <!-- 地址管理弹窗 (简化) -->
    <el-dialog v-model="showAddressDialog" title="地址管理" width="500px">
        <el-form :model="addressForm" label-position="top">
            <el-form-item label="收货人"><el-input v-model="addressForm.receiver" /></el-form-item>
            <el-form-item label="手机号"><el-input v-model="addressForm.phone" /></el-form-item>
            <el-form-item label="省/市/区"><el-input v-model="addressForm.province" placeholder="如：广东省 深圳市 南山区" /></el-form-item>
            <el-form-item label="详细地址"><el-input v-model="addressForm.detail" /></el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="showAddressDialog = false">取消</el-button>
            <el-button type="primary" @click="handleSaveAddress">保存并使用</el-button>
        </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { userApi, orderApi, productApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Location, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const submitting = ref(false)
const addresses = ref([])
const selectedAddressId = ref(null)
const checkoutItems = ref([])
const showAddressDialog = ref(false)

const addressForm = ref({
    receiver: '',
    phone: '',
    province: '广东省',
    city: '深圳市',
    district: '南山区',
    detail: '',
    isDefault: 1
})

onMounted(async () => {
    loading.value = true
    try {
        // 加载地址
        const addrRes = await userApi.getAddresses()
        addresses.value = addrRes.data
        const defaultAddr = addresses.value.find(a => a.isDefault === 1)
        if (defaultAddr) selectedAddressId.value = defaultAddr.id

        // 处理结算项目
        const qProductId = route.query.productId
        if (qProductId) {
             const pRes = await productApi.detail(qProductId)
             checkoutItems.value = [{
                  productId: pRes.data.id,
                  name: pRes.data.name,
                  image: pRes.data.image,
                  price: pRes.data.price,
                  quantity: parseInt(route.query.qty)
             }]
        } else {
             const saved = sessionStorage.getItem('checkoutItems')
             if (saved) checkoutItems.value = JSON.parse(saved)
             else router.push('/cart')
        }
    } finally {
        loading.value = false
    }
})

const selectedAddress = computed(() => addresses.value.find(a => a.id === selectedAddressId.value))
const totalPrice = computed(() => checkoutItems.value.reduce((sum, i) => sum + i.price * i.quantity, 0))

const handleSaveAddress = async () => {
    const res = await userApi.addAddress(addressForm.value)
    const addrRes = await userApi.getAddresses()
    addresses.value = addrRes.data
    selectedAddressId.value = res.data
    showAddressDialog.value = false
    ElMessage.success('地址添加成功')
}

const handleSubmit = async () => {
    if (!selectedAddressId.value) return ElMessage.warning('请选择收货地址')
    submitting.value = true
    try {
        const res = await orderApi.create({
            addressId: selectedAddressId.value,
            items: checkoutItems.value.map(i => ({ productId: i.productId, quantity: i.quantity }))
        })
        ElMessage.success('订单提交成功，已模拟支付')
        sessionStorage.removeItem('checkoutItems')
        router.push('/orders')
    } finally {
        submitting.value = false
    }
}
</script>

<style scoped>
.address-list { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 16px; }
.address-item { border: 1px solid #eee; padding: 16px; border-radius: 8px; cursor: pointer; position: relative; transition: all 0.2s; background: #fff; }
.address-item:hover { border-color: var(--primary); background: var(--primary-light); }
.address-item.active { border-color: var(--primary); background: var(--primary-light); box-shadow: 0 0 0 1px var(--primary); }
.address-item .name { font-weight: 700; font-size: 16px; }
.address-item .phone { color: #888; }
.addr-badge { position: absolute; top: -10px; right: 10px; background: var(--primary); color: #fff; font-size: 10px; padding: 2px 6px; border-radius: 4px; }
.add-btn { border: 2px dashed #ddd; min-height: 100px; color: #999; }
.add-btn:hover { color: var(--primary); border-color: var(--primary); }

.item-row { padding: 16px 0; border-bottom: 1px solid #f5f5f5; }
.item-row:last-child { border-bottom: none; }
.item-img { width: 64px; height: 64px; border-radius: 4px; object-fit: cover; margin-right: 16px; }
.item-info .name { margin: 0 0 4px; font-weight: 500; }
.item-info .price { color: #888; font-size: 13px; }

.summary-card { padding: 32px; }
.summary-line { font-size: 14px; color: #666; }
.total-amount { font-size: 32px; font-weight: 700; color: var(--danger); }
.btn-submit { height: 50px; font-size: 18px; font-weight: 700; background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%); border: none; color: #fff; }
.btn-submit:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(45,138,78,0.3); }

.sticky-top { position: sticky; top: 100px; }
.w-full { width: 100%; }
.column { flex-direction: column; }
.font-12 { font-size: 12px; }
.success-text { color: var(--primary); }
</style>
