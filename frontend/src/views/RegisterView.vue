<script setup>
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const name = ref('')
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.register(name.value, email.value, password.value)
    router.push('/app')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-screen">
    <section class="auth-hero">
      <div class="brand-mark" style="margin-bottom:0.4rem">SP</div>
      <h1>Join the shop</h1>
      <p>
        Create a member account so your bookings and safety tickets stay under your name.
      </p>
    </section>
    <section class="auth-panel">
      <form class="auth-card stack" @submit.prevent="submit">
        <div>
          <h2>Create account</h2>
          <p class="sub">New accounts start as members.</p>
        </div>
        <div v-if="error" class="alert alert-error">{{ error }}</div>
        <div class="field">
          <label>Full name</label>
          <input v-model="name" required placeholder="Your name" />
        </div>
        <div class="field">
          <label>Email</label>
          <input v-model="email" type="email" required placeholder="you@college.edu" />
        </div>
        <div class="field">
          <label>Password (min 8 characters)</label>
          <input v-model="password" type="password" minlength="8" required />
        </div>
        <button class="btn btn-primary" :disabled="loading">
          {{ loading ? 'Creating…' : 'Create account' }}
        </button>
        <p class="sub" style="margin:0">Already registered? <RouterLink to="/login">Sign in</RouterLink></p>
      </form>
    </section>
  </div>
</template>
