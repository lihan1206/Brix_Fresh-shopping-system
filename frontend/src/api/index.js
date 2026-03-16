import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const request = axios.create({
    baseURL: '/api',
    timeout: 30000
})

// 请求拦截器：附加 Token
request.interceptors.request.use(config => {
    const userStore = useUserStore()
    if (userStore.token) {
        config.headers['Authorization'] = 'Bearer ' + userStore.token
    }
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截器：统一错误处理
request.interceptors.response.use(
    response => {
        const res = response.data
        if (res.code !== 200) {
            ElMessage.error(res.message || '操作失败')
            if (res.code === 401 && window.location.pathname !== '/login') {
                const userStore = useUserStore()
                userStore.logout()
                window.location.href = '/login'
            }
            return Promise.reject(new Error(res.message))
        }
        return res
    },
    error => {
        const msg = error.response?.data?.message || error.message || '网络错误，请稍后重试'
        ElMessage.error(msg)
        return Promise.reject(error)
    }
)

export default request

// =================== API 封装 ===================

// 认证
export const authApi = {
    userLogin: (data) => request.post('/auth/user/login', data),
    userRegister: (data) => request.post('/auth/user/register', data),
    merchantLogin: (data) => request.post('/auth/merchant/login', data),
    merchantRegister: (data) => request.post('/auth/merchant/register', data),
    adminLogin: (data) => request.post('/auth/admin/login', data),
}

// 商品
export const productApi = {
    list: (params) => request.get('/public/products', { params }),
    detail: (id) => request.get(`/public/products/${id}`),
    recommended: (limit = 8) => request.get('/public/products/recommended', { params: { limit } }),
    reviews: (productId) => request.get(`/public/products/${productId}/reviews`),
    submitReview: (data) => request.post('/user/reviews', data),
    getReviewCheck: (params) => request.get('/user/reviews/check', { params }),
    // 商家
    merchantList: (params) => request.get('/merchant/products', { params }),
    merchantCreate: (data) => request.post('/merchant/products', data),
    merchantUpdate: (id, data) => request.put(`/merchant/products/${id}`, data),
    merchantDelete: (id) => request.delete(`/merchant/products/${id}`),
    // 管理员
    adminList: (params) => request.get('/admin/products', { params }),
    adminSetStatus: (id, status) => request.put(`/admin/products/${id}/status`, null, { params: { status } }),
    adminUpdateStatus: (id, status) => request.put(`/admin/products/${id}/status`, null, { params: { status } }),
}

// 商品分类
export const categoryApi = {
    list: () => request.get('/public/categories'),
    adminSave: (data) => request.post('/admin/categories', data),
    adminDelete: (id) => request.delete(`/admin/categories/${id}`),
    // 别名适配视图层
    create: (data) => request.post('/admin/categories', data),
    update: (id, data) => request.put(`/admin/categories/${id}`, data),
    delete: (id) => request.delete(`/admin/categories/${id}`),
}

// 购物车
export const cartApi = {
    list: () => request.get('/user/cart'),
    add: (data) => request.post('/user/cart', data),
    update: (id, data) => request.put(`/user/cart/${id}`, data),
    remove: (id) => request.delete(`/user/cart/${id}`),
}

// 订单
export const orderApi = {
    create: (data) => request.post('/user/orders', data),
    userList: (params) => request.get('/user/orders', { params }),
    receive: (id) => request.put(`/user/orders/${id}/receive`),
    cancel: (id) => request.put(`/user/orders/${id}/cancel`),
    merchantList: (params) => request.get('/merchant/orders', { params }),
    merchantShip: (id) => request.put(`/merchant/orders/${id}/ship`),
}

// 用户资料
export const userApi = {
    getProfile: () => request.get('/user/profile'),
    updateProfile: (data) => request.put('/user/profile', data),
    changePassword: (data) => request.put('/user/password', data),
    getAddresses: () => request.get('/user/addresses'),
    addAddress: (data) => request.post('/user/addresses', data),
    updateAddress: (id, data) => request.put(`/user/addresses/${id}`, data),
    deleteAddress: (id) => request.delete(`/user/addresses/${id}`),
    // 商家
    getMerchantProfile: () => request.get('/merchant/profile'),
    updateMerchantProfile: (data) => request.put('/merchant/profile', data),
    changeMerchantPassword: (data) => request.put('/merchant/password', data),
    // 管理员
    getAdminProfile: () => request.get('/admin/profile'),
    changeAdminPassword: (data) => request.put('/admin/password', data),
}

// 管理员 - 用户/商家管理
export const adminApi = {
    userList: (params) => request.get('/admin/users', { params }),
    setUserStatus: (id, status) => request.put(`/admin/users/${id}/status`, null, { params: { status } }),
    deleteUser: (id) => request.delete(`/admin/users/${id}`),
    merchantList: (params) => request.get('/admin/merchants', { params }),
    setMerchantStatus: (id, status) => request.put(`/admin/merchants/${id}/status`, null, { params: { status } }),
    deleteMerchant: (id) => request.delete(`/admin/merchants/${id}`),
    // 别名适配视图层 (UserManage.vue/MerchantManage.vue)
    adminListUsers: (params) => request.get('/admin/users', { params }),
    adminUpdateUser: (id, data) => request.put(`/admin/users/${id}/status`, null, { params: { status: data.status } }),
    adminListMerchants: (params) => request.get('/admin/merchants', { params }),
    adminUpdateMerchant: (id, data) => request.put(`/admin/merchants/${id}/status`, null, { params: { status: data.status } }),
    getMerchantDashboardStats: () => request.get('/merchant/dashboard/stats'),
    getDashboardStats: () => request.get('/admin/dashboard/stats'),
}

// 公告
export const announcementApi = {
    list: (params) => request.get('/public/announcements', { params }),
    adminList: () => request.get('/admin/announcements'),
    adminSave: (data) => request.post('/admin/announcements', data),
    adminDelete: (id) => request.delete(`/admin/announcements/${id}`),
    // 别名适配视图层
    create: (data) => request.post('/admin/announcements', data),
    delete: (id) => request.delete(`/admin/announcements/${id}`),
}

// 轮播图
export const bannerApi = {
    list: () => request.get('/public/banners'),
    adminList: () => request.get('/admin/banners'),
    adminSave: (data) => request.post('/admin/banners', data),
    adminDelete: (id) => request.delete(`/admin/banners/${id}`),
    // 别名适配视图层
    create: (data) => request.post('/admin/banners', data),
    update: (id, data) => request.put(`/admin/banners/${id}`, data),
    delete: (id) => request.delete(`/admin/banners/${id}`),
}

// 广告
export const adApi = {
    list: (type, merchantId) => request.get('/public/ads', { params: { type, merchantId } }),
    merchantList: (params) => request.get('/merchant/ads', { params }),
    merchantSave: (data) => request.post('/merchant/ads', data),
    merchantDelete: (id) => request.delete(`/merchant/ads/${id}`),
    adminList: (params) => request.get('/admin/ads', { params }),
    adminSave: (data) => request.post('/admin/ads', data),
    adminDelete: (id) => request.delete(`/admin/ads/${id}`),
    // 别名适配视图层
    create: (data) => request.post('/admin/ads', data),
    delete: (id) => request.delete(`/admin/ads/${id}`),
}

// 仓库
export const warehouseApi = {
    merchantList: (params) => request.get('/merchant/warehouse', { params }),
    merchantSave: (data) => request.post('/merchant/warehouse', data),
    merchantDelete: (id) => request.delete(`/merchant/warehouse/${id}`),
    outbound: (id, data) => request.post(`/merchant/warehouse/${id}/outbound`, data),
    merchantOutboundList: (params) => request.get('/merchant/outbound', { params }),
    merchantUpdateOutbound: (id, data) => request.put(`/merchant/outbound/${id}`, data),
    merchantDeleteOutbound: (id) => request.delete(`/merchant/outbound/${id}`),
    adminList: (params) => request.get('/admin/warehouse', { params }),
    adminDelete: (id) => request.delete(`/admin/warehouse/${id}`),
    adminOutboundList: (params) => request.get('/admin/outbound', { params }),
    adminDeleteOutbound: (id) => request.delete(`/admin/outbound/${id}`),
}

// 客服
export const csApi = {
    createSession: (data) => request.post('/user/cs/session', data),
    userSessions: () => request.get('/user/cs/sessions'),
    messages: (sessionId) => request.get(`/cs/sessions/${sessionId}/messages`),
    sendMessage: (sessionId, data) => request.post(`/cs/sessions/${sessionId}/messages`, data),
    merchantSessions: () => request.get('/merchant/cs/sessions'),
    adminSessions: () => request.get('/admin/cs/sessions'),
}

// 文件上传
export const uploadApi = {
    image: (formData) => request.post('/upload/image', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
    }),
}
