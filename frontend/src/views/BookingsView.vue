<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'

const view = ref('upcoming')
const bookings = ref([])
const error = ref('')
const success = ref('')

function formatRange(start, end) {
  const s = new Date(start)
  const e = new Date(end)
  return `${s.toLocaleString()} – ${e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
}

async function load() {
  const { data } = await api.get('/bookings/mine', { params: { view: view.value } })
  bookings.value = data
}

async function cancel(id) {
  error.value = ''
  success.value = ''
  try {
    await api.post(`/bookings/${id}/cancel`)
    success.value = 'Booking cancelled.'
    await load()
  } catch (e) {
    error.value = e.message
  }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>My bookings</h1>
        <p>Upcoming confirmed sessions appear first. Cancel a future booking if your plans change.</p>
      </div>
      <div class="actions">
        <button class="btn" :class="view==='upcoming' ? 'btn-primary' : 'btn-secondary'" @click="view='upcoming'; load()">Upcoming</button>
        <button class="btn" :class="view==='past' ? 'btn-primary' : 'btn-secondary'" @click="view='past'; load()">Past</button>
        <button class="btn" :class="view==='all' ? 'btn-primary' : 'btn-secondary'" @click="view='all'; load()">All</button>
      </div>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="success" class="alert alert-ok">{{ success }}</div>

    <section class="panel">
      <div v-if="!bookings.length" class="empty">No bookings in this view. <a href="/bays">Browse bays</a></div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>Bay</th>
            <th>When</th>
            <th>Status</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="b in bookings" :key="b.id">
            <td>{{ b.bayName }}</td>
            <td>{{ formatRange(b.startAt, b.endAt) }}</td>
            <td>
              <span class="pill" :class="b.status === 'CONFIRMED' ? 'pill-ok' : 'pill-muted'">{{ b.status }}</span>
              <div v-if="b.cancelReason" style="font-size:0.82rem;color:#607077;margin-top:0.25rem">{{ b.cancelReason }}</div>
            </td>
            <td>
              <button
                v-if="b.status === 'CONFIRMED' && new Date(b.startAt) > new Date()"
                class="btn btn-danger"
                @click="cancel(b.id)"
              >Cancel</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>
