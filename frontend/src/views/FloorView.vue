<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'

const bookings = ref([])
const error = ref('')

function formatRange(start, end) {
  const s = new Date(start)
  const e = new Date(end)
  return `${s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })} – ${e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
}

onMounted(async () => {
  try {
    const { data } = await api.get('/bookings/floor')
    bookings.value = data
  } catch (e) {
    error.value = e.message
  }
})
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>Floor today</h1>
        <p>Confirmed bookings that overlap today, with a live clearance check.</p>
      </div>
    </div>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <section class="panel">
      <div v-if="!bookings.length" class="empty">No confirmed bookings on the floor today.</div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>Bay</th>
            <th>Member</th>
            <th>Time</th>
            <th>Clearance</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="b in bookings" :key="b.id">
            <td>{{ b.bayName }}</td>
            <td>{{ b.memberName }}</td>
            <td>{{ formatRange(b.startAt, b.endAt) }}</td>
            <td>
              <span class="pill" :class="b.clearanceStillValid ? 'pill-ok' : 'pill-danger'">
                {{ b.clearanceStillValid ? 'Valid today' : 'Clearance no longer valid' }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>
