<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const notices = ref([])

async function load() {
  const { data } = await api.get('/notices')
  notices.value = data
}

async function markRead(id) {
  await api.post(`/notices/${id}/read`)
  await load()
  await auth.refreshProfile()
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>Notices</h1>
        <p>When the shop cancels a booking of yours, the reason appears here.</p>
      </div>
    </div>

    <section class="panel stack">
      <div v-if="!notices.length" class="empty">No notices yet.</div>
      <article
        v-for="n in notices"
        :key="n.id"
        class="notice-card"
      >
        <div class="actions" style="justify-content:space-between">
          <span class="pill" :class="n.read ? 'pill-muted' : 'pill-warn'">{{ n.read ? 'Read' : 'Unread' }}</span>
          <span style="color:#607077;font-size:0.85rem">{{ new Date(n.createdAt).toLocaleString() }}</span>
        </div>
        <p style="margin:0.7rem 0">{{ n.message }}</p>
        <button v-if="!n.read" class="btn btn-secondary" @click="markRead(n.id)">Mark as read</button>
      </article>
    </section>
  </div>
</template>
