import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
    const token = ref(localStorage.getItem('token') || '')
    const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
    const cartCount = ref(0)

    const isLoggedIn = computed(() => !!token.value)
    const role = computed(() => userInfo.value?.role || '')
    const isUser = computed(() => role.value === 'USER')
    const isMerchant = computed(() => role.value === 'MERCHANT')
    const isAdmin = computed(() => role.value === 'ADMIN')
    const username = computed(() => userInfo.value?.username || '')
    const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')

    function setLogin(data) {
        token.value = data.token
        userInfo.value = data
        localStorage.setItem('token', data.token)
        localStorage.setItem('userInfo', JSON.stringify(data))
    }

    function logout() {
        token.value = ''
        userInfo.value = null
        cartCount.value = 0
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
    }

    function setCartCount(count) {
        cartCount.value = count
    }

    return {
        token, userInfo, cartCount, isLoggedIn,
        role, isUser, isMerchant, isAdmin, username, nickname,
        setLogin, logout, setCartCount
    }
})
