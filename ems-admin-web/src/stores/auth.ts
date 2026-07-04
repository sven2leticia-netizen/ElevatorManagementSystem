import { defineStore } from 'pinia'

import { fetchMenus, fetchProfile, login, type LoginUser, type MenuItem } from '../api/auth'

interface AuthState {
  token: string
  user: LoginUser | null
  menus: MenuItem[]
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: window.localStorage.getItem('ems_access_token') ?? '',
    user: null,
    menus: [],
  }),
  getters: {
    isAuthenticated: (state) => Boolean(state.token),
  },
  actions: {
    async login(username: string, password: string) {
      const result = await login({ username, password })
      this.token = result.accessToken
      this.user = result.user
      window.localStorage.setItem('ems_access_token', result.accessToken)
      this.menus = await fetchMenus()
    },
    async loadCurrentUser() {
      if (!this.token || this.user) {
        return
      }
      this.user = await fetchProfile()
      this.menus = await fetchMenus()
    },
    logout() {
      this.token = ''
      this.user = null
      this.menus = []
      window.localStorage.removeItem('ems_access_token')
    },
  },
})
