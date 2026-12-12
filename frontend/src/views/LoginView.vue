<script setup>
import { ref } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const email = ref('maya@shoppass.local')
const password = ref('password123')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    router.push(route.query.redirect || '/app')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function fill(demoEmail) {
  email.value = demoEmail
  password.value = 'password123'
}
</script>

<template>
  <div class="auth-screen">
    <section class="auth-hero">
      <div class="brand-mark" style="margin-bottom:0.4rem">SP</div>
      <h1>ShopPass</h1>
      <p>
        Sign in to reserve a bay only if your tickets still cover every tool
        until the session ends.
      </p>
    </section>
    <section class="auth-panel">
      <form class="auth-card stack" @submit.prevent="submit">
        <div>
          <h2>Welcome back</h2>
          <p class="sub">Use your shop email and password.</p>
        </div>
        <div v-if="error" class="alert alert-error">{{ error }}</div>
        <div class="field">
          <label>Email</label>
          <input v-model="email" type="email" required autocomplete="username" />
        </div>
        <div class="field">
          <label>Password</label>
          <input v-model="password" type="password" required autocomplete="current-password" />
        </div>
        <button class="btn btn-primary" :disabled="loading">
          {{ loading ? 'Signing in…' : 'Sign in' }}
        </button>
        <p class="sub" style="margin:0">No account yet? <RouterLink to="/register">Create one</RouterLink></p>
        <div class="demo-box">
          Demo logins (password <code>password123</code>):
          <div class="actions" style="margin-top:0.55rem">
            <button type="button" class="btn btn-secondary" @click="fill('maya@shoppass.local')">Maya</button>
            <button type="button" class="btn btn-secondary" @click="fill('supervisor@shoppass.local')">Supervisor</button>
            <button type="button" class="btn btn-secondary" @click="fill('admin@shoppass.local')">Admin</button>
          </div>
        </div>
      </form>
    </section>
  </div>
</template>
