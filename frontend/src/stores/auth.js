import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../api/client'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('shoppass_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('shoppass_user') || 'null'))
  const profile = ref(null)
  const warnings = ref([])
  const unread = ref(0)

  const isAuthenticated = computed(() => !!token.value && !!user.value)
  const role = computed(() => user.value?.role || null)
  const isMember = computed(() => role.value === 'MEMBER')
  const isSupervisor = computed(() => role.value === 'SUPERVISOR' || role.value === 'ADMINISTRATOR')
  const isAdmin = computed(() => role.value === 'ADMINISTRATOR')

  function persist(auth) {
    token.value = auth.token
    user.value = auth.user
    localStorage.setItem('shoppass_token', auth.token)
    localStorage.setItem('shoppass_user', JSON.stringify(auth.user))
  }

  async function login(email, password) {
    const { data } = await api.post('/auth/login', { email, password })
    persist(data)
    await refreshProfile()
    return data
  }

  async function register(name, email, password) {
    const { data } = await api.post('/auth/register', { name, email, password })
    persist(data)
    await refreshProfile()
    return data
  }

  function logout() {
    token.value = ''
    user.value = null
    profile.value = null
    warnings.value = []
    unread.value = 0
    localStorage.removeItem('shoppass_token')
    localStorage.removeItem('shoppass_user')
  }

  async function refreshProfile() {
    if (!token.value) return
    const [{ data: me }, { data: warn }, { data: count }] = await Promise.all([
      api.get('/auth/me'),
      api.get('/auth/warnings'),
      api.get('/notices/unread-count'),
    ])
    profile.value = me
    user.value = me.user
    localStorage.setItem('shoppass_user', JSON.stringify(me.user))
    warnings.value = warn.warnings || []
    unread.value = count.count || 0
  }

  return {
    token, user, profile, warnings, unread,
    isAuthenticated, role, isMember, isSupervisor, isAdmin,
    login, register, logout, refreshProfile,
  }
})
