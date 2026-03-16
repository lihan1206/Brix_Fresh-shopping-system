import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        // --- 用户前台 ---
        {
            path: '/',
            component: () => import('@/views/front/Layout.vue'),
            children: [
                { path: '', component: () => import('@/views/front/Home.vue') },
                { path: 'search', component: () => import('@/views/front/Search.vue') },
                { path: 'product/:id', component: () => import('@/views/front/ProductDetail.vue') },
                { path: 'cart', component: () => import('@/views/front/Cart.vue'), meta: { requiresAuth: true } },
                { path: 'order/confirm', component: () => import('@/views/front/OrderConfirm.vue'), meta: { requiresAuth: true } },
                { path: 'profile', component: () => import('@/views/front/Profile.vue'), meta: { requiresAuth: true } },
                { path: 'orders', component: () => import('@/views/front/UserOrders.vue'), meta: { requiresAuth: true } },
                { path: 'cs', component: () => import('@/views/front/CustomerService.vue'), meta: { requiresAuth: true } },
            ]
        },
        // --- 登录注册 ---
        { path: '/login', component: () => import('@/views/Login.vue') },
        { path: '/register', component: () => import('@/views/Register.vue') },
        // --- 商家后台 ---
        {
            path: '/merchant',
            component: () => import('@/views/merchant/Layout.vue'),
            meta: { requiresAuth: true, role: 'MERCHANT' },
            children: [
                { path: '', component: () => import('@/views/merchant/Dashboard.vue') },
                { path: 'products', component: () => import('@/views/merchant/ProductManage.vue') },
                { path: 'orders', component: () => import('@/views/merchant/OrderManage.vue') },
                { path: 'warehouse', component: () => import('@/views/merchant/WarehouseManage.vue') },
                { path: 'outbound', component: () => import('@/views/merchant/OutboundManage.vue') },
                { path: 'ads', component: () => import('@/views/merchant/AdManage.vue') },
                { path: 'cs', component: () => import('@/views/merchant/CustomerService.vue') },
                { path: 'profile', component: () => import('@/views/merchant/Profile.vue') },
            ]
        },
        // --- 管理员后台 ---
        {
            path: '/admin',
            component: () => import('@/views/admin/Layout.vue'),
            meta: { requiresAuth: true, role: 'ADMIN' },
            children: [
                { path: '', component: () => import('@/views/admin/Dashboard.vue') },
                { path: 'users', component: () => import('@/views/admin/UserManage.vue') },
                { path: 'merchants', component: () => import('@/views/admin/MerchantManage.vue') },
                { path: 'products', component: () => import('@/views/admin/ProductManage.vue') },
                { path: 'categories', component: () => import('@/views/admin/CategoryManage.vue') },
                { path: 'announcements', component: () => import('@/views/admin/AnnouncementManage.vue') },
                { path: 'banners', component: () => import('@/views/admin/BannerManage.vue') },
                { path: 'ads', component: () => import('@/views/admin/AdManage.vue') },
                { path: 'cs', component: () => import('@/views/admin/CustomerService.vue') },
                { path: 'warehouse', component: () => import('@/views/admin/WarehouseView.vue') },
            ]
        },
        { path: '/:pathMatch(.*)*', redirect: '/' }
    ]
})

router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    if (to.meta.requiresAuth && !userStore.isLoggedIn) {
        next('/login')
    } else if (to.meta.role && userStore.role !== to.meta.role) {
        next('/')
    } else {
        next()
    }
})

export default router
