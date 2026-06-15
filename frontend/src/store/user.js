import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    userRole: localStorage.getItem('userRole') || ''
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isTourist: (state) => state.userRole === 'TOURIST',
    isAgency: (state) => state.userRole === 'AGENCY',
    isGuide: (state) => state.userRole === 'GUIDE',
    isFinance: (state) => state.userRole === 'FINANCE'
  },

  actions: {
    async login(loginData) {
      const result = await loginApi(loginData)
      this.token = result.token
      this.userInfo = {
        userId: result.userId,
        username: result.username,
        realName: result.realName,
        avatar: result.avatar
      }
      this.userRole = result.role
      
      localStorage.setItem('token', result.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      localStorage.setItem('userRole', result.role)
      
      return result
    },

    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        console.error('Logout error:', e)
      }
      this.clearUser()
    },

    clearUser() {
      this.token = ''
      this.userInfo = null
      this.userRole = ''
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userRole')
    },

    updateUserInfo(userInfo) {
      this.userInfo = { ...this.userInfo, ...userInfo }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    }
  }
})
