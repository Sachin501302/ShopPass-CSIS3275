<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const bays = ref([])
const tool = ref('')
const error = ref('')
const success = ref('')
const bookingBay = ref(null)
const startAt = ref('')
const endAt = ref('')
const loading = ref(false)

function defaultTimes() {
  const start = new Date()
  start.setDate(start.getDate() + 1)
  start.setHours(14, 0, 0, 0)
  const end = new Date(start)
  end.setHours(16, 0, 0, 0)
  const toLocal = (d) => {
    const pad = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
  startAt.value = toLocal(start)
  endAt.value = toLocal(end)
}

async function load() {
  error.value = ''
  const { data } = await api.get('/bays', { params: { tool: tool.value || undefined } })
  bays.value = data
}

function openBook(bay) {
  bookingBay.value = bay
  success.value = ''
  error.value = ''
  defaultTimes()
}

async function submitBooking() {
  if (!bookingBay.value) return
  loading.value = true
  error.value = ''
  success.value = ''
  try {
    await api.post('/bookings', {
      bayId: bookingBay.value.id,
      startAt: startAt.value,
      endAt: endAt.value,
    })
    success.value = `Booked ${bookingBay.value.name}.`
    bookingBay.value = null
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>Bays</h1>
        <p>See the tools in each bay, then reserve a slot only if your tickets cover them for the whole visit.</p>
      </div>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="success" class="alert alert-ok">{{ success }}</div>

    <section class="panel" style="margin-bottom:1rem">
      <form class="actions" @submit.prevent="load">
        <div class="field" style="flex:1; min-width:220px">
          <label>Filter by tool</label>
          <input v-model="tool" placeholder="e.g. welder, saw" />
        </div>
        <button class="btn btn-secondary" style="align-self:end">Filter</button>
        <button class="btn btn-secondary" style="align-self:end" type="button" @click="tool=''; load()">Clear</button>
      </form>
    </section>

    <div v-if="!bays.length" class="panel empty">No bay matches.</div>
    <div v-else class="bay-list">
      <article v-for="bay in bays" :key="bay.id" class="bay-item">
        <div>
          <h3>{{ bay.name }}</h3>
          <div class="meta">{{ bay.location }}</div>
          <div class="tools">
            <span v-if="!bay.tools.length" class="tool-chip">No tools assigned</span>
            <span v-for="t in bay.tools" :key="t.id" class="tool-chip">
              {{ t.name }} · needs {{ t.requiredCertificationType }}
            </span>
          </div>
          <div style="margin-top:0.65rem">
            <span v-if="bay.blocked" class="pill pill-danger">Blocked: {{ bay.blockReason }}</span>
            <span v-else class="pill pill-ok">Open</span>
          </div>
        </div>
        <div class="actions" style="align-items:start">
          <button
            v-if="auth.isMember && !bay.blocked"
            class="btn btn-primary"
            @click="openBook(bay)"
          >Reserve</button>
        </div>
      </article>
    </div>

    <section v-if="bookingBay" class="panel" style="margin-top:1rem">
      <h2>Reserve {{ bookingBay.name }}</h2>
      <p class="meta" style="margin:0.4rem 0 1rem; color:#587068">Maximum 3 hours. Clearance must cover every tool for every date the session touches.</p>
      <form class="stack" @submit.prevent="submitBooking">
        <div class="form-row">
          <div class="field">
            <label>Start</label>
            <input v-model="startAt" type="datetime-local" required />
          </div>
          <div class="field">
            <label>End</label>
            <input v-model="endAt" type="datetime-local" required />
          </div>
        </div>
        <div class="actions">
          <button class="btn btn-primary" :disabled="loading">{{ loading ? 'Checking…' : 'Confirm booking' }}</button>
          <button class="btn btn-secondary" type="button" @click="bookingBay=null">Cancel</button>
        </div>
      </form>
    </section>
  </div>
</template>
