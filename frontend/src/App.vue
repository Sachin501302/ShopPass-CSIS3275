<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRoute, useRouter, RouterLink, RouterView } from 'vue-router'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const bare = computed(() => !!route.meta.bare)

const links = computed(() => {
  const items = [
    { to: '/app', label: 'Home', ico: '⌂' },
    { to: '/bays', label: 'Bays', ico: '▣' },
    { to: '/bookings', label: 'My bookings', ico: '◷' },
    { to: '/certifications', label: 'Certifications', ico: '✓' },
    { to: '/notices', label: auth.unread ? `Notices (${auth.unread})` : 'Notices', ico: '◉' },
  ]
  if (auth.isSupervisor) {
    items.push({ to: '/floor', label: 'Floor today', ico: '▦' })
    items.push({ to: '/supervise', label: 'Certify & block', ico: '⚑' })
  }
  if (auth.isAdmin) {
    items.push({ to: '/admin', label: 'Admin', ico: '⚙' })
  }
  return items
})

onMounted(async () => {
  if (auth.isAuthenticated) {
    try { await auth.refreshProfile() } catch { auth.logout() }
  }
})

watch(() => route.fullPath, async () => {
  if (auth.isAuthenticated && !bare.value) {
    try { await auth.refreshProfile() } catch { /* ignore */ }
  }
})

function signOut() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div v-if="bare">
    <RouterView />
  </div>
  <div v-else class="app-shell">
    <aside class="sidebar">
      <RouterLink to="/app" class="brand">
        <div class="brand-mark">SP</div>
        <div>
          <strong>ShopPass</strong>
          <span>Tickets before time slots</span>
        </div>
      </RouterLink>

      <nav class="nav-list">
        <RouterLink
          v-for="link in links"
          :key="link.to"
          :to="link.to"
          class="nav-link"
          active-class="active"
        >
          <span class="nav-ico">{{ link.ico }}</span>
          {{ link.label }}
        </RouterLink>
      </nav>

      <div class="user-chip" v-if="auth.user">
        <div class="name">{{ auth.user.name }}</div>
        <div class="role">{{ auth.user.role }}</div>
        <button class="btn btn-ghost" style="width:100%" @click="signOut">Sign out</button>
      </div>
    </aside>
    <main class="main">
      <RouterView />
    </main>
  </div>
</template>
