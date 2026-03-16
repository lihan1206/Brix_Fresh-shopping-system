<template>
  <div class="home-page page-container">
    <!-- 轮播图 & 侧边分类 -->
    <div class="hero-section">
      <div class="cat-sidebar card">
        <div v-for="cat in categories" :key="cat.id" class="cat-nav-item" @click="handleCatClick(cat.id)">
          <el-icon><Menu /></el-icon>
          <span>{{ cat.name }}</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>
      
      <div class="banner-area">
        <el-carousel height="400px" indicator-position="outside" arrow="always">
          <el-carousel-item v-for="item in banners" :key="item.id" @click="handleBannerClick(item)">
            <img :src="item.image" class="banner-img" />
            <div class="banner-content">
              <h2>{{ item.title }}</h2>
              <el-button type="primary" round>立即抢购</el-button>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>

      <div class="announcement-area card">
        <div class="anno-header flex-between mb-16">
          <span class="f-weight-700">官网公告</span>
          <el-button link type="primary">更多</el-button>
        </div>
        <div v-for="anno in announcements" :key="anno.id" class="anno-item">
          <span class="dot"></span>
          <span class="anno-title pointer">{{ anno.title }}</span>
        </div>
        
        <div class="user-card m-t-20 text-center" v-if="!userStore.isLoggedIn">
          <div class="avatar-ph">?</div>
          <p class="m-t-12">欢迎来到生鲜优选</p>
          <div class="flex-center gap-10 m-t-16">
            <el-button type="primary" size="small" @click="router.push('/login')">登录</el-button>
            <el-button plain size="small" @click="router.push('/register')">注册</el-button>
          </div>
        </div>
        <div class="user-card m-t-20 text-center" v-else>
          <div class="avatar">{{ userStore.nickname[0] }}</div>
          <p class="m-t-12">Hi, {{ userStore.nickname }}</p>
          <div class="benefit-tags flex-center gap-8 m-t-12">
            <span class="tag tag-fresh">绿色通道</span>
            <span class="tag tag-warning">极速配送</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 优势栏 -->
    <div class="features-bar flex-between m-t-60">
      <div class="feat-item flex-center">
        <el-icon class="feat-icon"><CircleCheck /></el-icon>
        <div>
          <h4>源地直供</h4>
          <p>从枝头到舌尖的新鲜</p>
        </div>
      </div>
      <div class="feat-item flex-center">
        <el-icon class="feat-icon"><Timer /></el-icon>
        <div>
          <h4>极速物流</h4>
          <p>专机配送，新鲜不过夜</p>
        </div>
      </div>
      <div class="feat-item flex-center">
        <el-icon class="feat-icon"><Suitcase /></el-icon>
        <div>
          <h4>品质严选</h4>
          <p>多重检测，安全无忧</p>
        </div>
      </div>
    </div>

    <!-- 今日推荐 -->
    <section class="section m-t-60">
      <div class="section-title">
        <span>今日鲜选</span>
        <small class="m-l-12" style="color:#999;font-weight:400">甄选每日最值得买的生鲜食材</small>
      </div>
      <div class="product-grid" v-loading="loading">
        <div v-for="p in recommendProducts" :key="p.id" class="product-card" @click="goToDetail(p.id)">
          <div class="tag-fresh-badge" v-if="p.freshness > 80">新鲜 {{p.freshness}}%</div>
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
    </section>

    <!-- 广告位 -->
    <div class="ad-banner m-t-60" v-if="ads.length">
      <img :src="ads[0].image" @click="handleAdClick(ads[0])" />
    </div>

    <!-- 精彩活动 / 专题 -->
    <section class="section m-t-60">
      <div class="section-title">热门品类</div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="cat in categories.slice(0,4)" :key="cat.id">
          <div class="cat-card pointer" @click="handleCatClick(cat.id)">
            <div class="cat-icon-bg">
              <el-icon><Crop /></el-icon>
            </div>
            <h4>{{ cat.name }}</h4>
            <p>挑选最心仪的{{ cat.name }}</p>
          </div>
        </el-col>
      </el-row>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { categoryApi, bannerApi, announcementApi, productApi, cartApi, adApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Menu, ArrowRight, CircleCheck, Timer, Suitcase, Plus, Crop } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const categories = ref([])
const banners = ref([])
const announcements = ref([])
const recommendProducts = ref([])
const ads = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const [catRes, banRes, annRes, recRes, adRes] = await Promise.all([
      categoryApi.list(),
      bannerApi.list(),
      announcementApi.list({ page: 1, size: 5 }),
      productApi.recommended(8),
      adApi.list(2) // 首页大图广告
    ])
    categories.value = catRes.data
    banners.value = banRes.data
    announcements.value = annRes.data.records
    recommendProducts.value = recRes.data
    ads.value = adRes.data
  } finally {
    loading.value = false
  }
})

const goToDetail = (id) => router.push(`/product/${id}`)
const handleCatClick = (id) => router.push({ path: '/search', query: { cat: id } })
const handleBannerClick = (b) => { if(b.link) window.open(b.link) }
const handleAdClick = (ad) => { if(ad.link) window.open(ad.link) }

const addToCart = async (p) => {
  if (!userStore.isLoggedIn) return router.push('/login')
  await cartApi.add({ productId: p.id, quantity: 1 })
  ElMessage.success('已加入购物车')
  const cartRes = await cartApi.list()
  userStore.setCartCount(cartRes.data.length)
}
</script>

<style scoped>
.hero-section {
  display: flex;
  gap: 20px;
  height: 400px;
}
.cat-sidebar {
  width: 240px;
  padding: 12px 0;
  display: flex;
  flex-direction: column;
}
.cat-nav-item {
  padding: 12px 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}
.cat-nav-item:hover {
  background: var(--primary-light);
  color: var(--primary);
}
.cat-nav-item .arrow {
  margin-left: auto;
  opacity: 0.5;
}

.banner-area {
  flex: 1;
  border-radius: var(--radius-md);
  overflow: hidden;
}
.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.banner-content {
  position: absolute;
  left: 60px;
  top: 50%;
  transform: translateY(-50%);
  color: #fff;
  text-shadow: 0 2px 10px rgba(0,0,0,0.3);
}
.banner-content h2 { font-size: 40px; margin-bottom: 24px; }

.announcement-area {
  width: 280px;
}
.anno-item {
  padding: 8px 0;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}
.dot { width: 4px; height: 4px; background: var(--primary); border-radius: 50%; }
.anno-title { 
  white-space: nowrap; 
  overflow: hidden; 
  text-overflow: ellipsis; 
  color: var(--text-main);
}
.anno-title:hover { color: var(--primary); }

.avatar-ph {
  width: 50px; height: 50px; background: #eee; border-radius: 50%; 
  margin: 0 auto; display: flex; align-items: center; justify-content: center; font-size: 24px; color: #ccc;
}
.user-card { border-top: 1px solid #f0f0f0; padding-top: 20px; }

.features-bar {
  background: #fff;
  padding: 30px;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.feat-item { 
  display: flex;
  align-items: center;
  gap: 16px; 
  white-space: nowrap;
}
.feat-icon { font-size: 40px; color: var(--primary); flex-shrink: 0; }
.feat-item h4 { margin: 0; font-size: 16px; line-height: 1.2; }
.feat-item p { margin: 4px 0 0; font-size: 13px; color: var(--text-muted); }

.tag-fresh-badge {
  position: absolute; top: 12px; left: 12px; z-index: 10;
  background: rgba(45, 138, 78, 0.9); color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 12px;
}

.ad-banner { height: 120px; border-radius: var(--radius-md); overflow: hidden; cursor: pointer; }
.ad-banner img { width: 100%; height: 100%; object-fit: cover; }

.cat-card {
  text-align: center; background: #fff; padding: 30px 20px; border-radius: var(--radius-md); transition: all 0.3s;
}
.cat-card:hover { background: var(--primary); color: #fff; transform: translateY(-5px); }
.cat-icon-bg {
  width: 60px; height: 60px; background: var(--primary-light); border-radius: 20px; 
  display: flex; align-items: center; justify-content: center; margin: 0 auto 20px; font-size: 28px; color: var(--primary);
}
.cat-card:hover .cat-icon-bg { background: rgba(255,255,255,0.2); color: #fff; }
.cat-card h4 { margin: 0 0 8px; }
.cat-card p { font-size: 13px; opacity: 0.7; }

.m-l-12 { margin-left: 12px; }
</style>
