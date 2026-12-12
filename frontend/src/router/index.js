import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/', name: 'landing', component: () => import('../views/LandingView.vue'), meta: { public: true, bare: true } },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { public: true, bare: true } },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue'), meta: { public: true, bare: true } },
  { path: '/app', name: 'home', component: () => import('../views/HomeView.vue') },
  { path: '/bays', name: 'bays', component: () => import('../views/BaysView.vue') },
  { path: '/bookings', name: 'bookings', component: () => import('../views/BookingsView.vue') },
  { path: '/certifications', name: 'certifications', component: () => import('../views/CertificationsView.vue') },
  { path: '/notices', name: 'notices', component: () => import('../views/NoticesView.vue') },
  { path: '/floor', name: 'floor', component: () => import('../views/FloorView.vue'), meta: { roles: ['SUPERVISOR', 'ADMINISTRATOR'] } },
  { path: '/supervise', name: 'supervise', component: () => import('../views/SuperviseView.vue'), meta: { roles: ['SUPERVISOR', 'ADMINISTRATOR'] } },
  { path: '/admin', name: 'admin', component: () => import('../views/AdminView.vue'), meta: { roles: ['ADMINISTRATOR'] } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    if (auth.isAuthenticated && (to.name === 'login' || to.name === 'register' || to.name === 'landing')) {
      return { name: 'home' }
    }
    return true
  }
  if (!auth.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) {
    return { name: 'home' }
  }
  return true
})

export default router
