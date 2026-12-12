<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import api from '../api/client'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const bookings = ref([])
const bays = ref([])

function formatRange(start, end) {
  const s = new Date(start)
  const e = new Date(end)
  const opts = { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }
  return `${s.toLocaleString([], opts)} – ${e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
}

onMounted(async () => {
  await auth.refreshProfile()
  if (auth.isMember) {
    const [{ data: b }, { data: bayList }] = await Promise.all([
      api.get('/bookings/mine', { params: { view: 'upcoming' } }),
      api.get('/bays'),
    ])
    bookings.value = b.filter((x) => x.status === 'CONFIRMED').slice(0, 4)
    bays.value = bayList
  } else if (auth.isSupervisor) {
    const { data } = await api.get('/bookings/floor')
    bookings.value = data
  }
})

const validCerts = computed(() =>
  (auth.profile?.certifications || []).filter((c) => c.status === 'VALID').length
)
const openBays = computed(() => bays.value.filter((b) => !b.blocked).length)

const firstName = computed(() => {
  const raw = auth.user?.name?.split(' ')[0] || ''
  return raw ? raw.charAt(0).toUpperCase() + raw.slice(1) : ''
})
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>Hey, {{ firstName }}</h1>
        <p>
          ShopPass keeps the schedule honest: a bay is held only when your clearance
          covers every tool until the visit ends.
        </p>
      </div>
    </div>

    <div v-for="w in auth.warnings" :key="w" class="alert alert-warn">{{ w }}</div>

    <div class="grid-4" style="margin-bottom:1.1rem">
      <div class="stat">
        <div class="label">Your role</div>
        <div class="value" style="font-size:1.35rem">{{ auth.user?.role }}</div>
      </div>
      <div class="stat" v-if="auth.isMember">
        <div class="label">Valid tickets</div>
        <div class="value">{{ validCerts }}</div>
      </div>
      <div class="stat" v-if="auth.isMember">
        <div class="label">Open bays</div>
        <div class="value">{{ openBays }}</div>
      </div>
      <div class="stat" v-if="auth.isSupervisor">
        <div class="label">On the floor today</div>
        <div class="value">{{ bookings.length }}</div>
      </div>
      <div class="stat">
        <div class="label">Unread notices</div>
        <div class="value">{{ auth.unread }}</div>
      </div>
    </div>

    <div class="grid-2">
      <section class="panel">
        <div class="page-head" style="margin-bottom:0.55rem">
          <h2 style="font-size:1.35rem">{{ auth.isMember ? 'Upcoming bookings' : "Today's floor" }}</h2>
          <RouterLink class="btn btn-secondary" :to="auth.isMember ? '/bookings' : '/floor'">Open</RouterLink>
        </div>
        <div v-if="!bookings.length" class="empty">Nothing scheduled yet.</div>
        <table v-else class="table">
          <thead>
            <tr>
              <th>Bay</th>
              <th v-if="!auth.isMember">Member</th>
              <th>When</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="b in bookings" :key="b.id">
              <td><strong>{{ b.bayName }}</strong></td>
              <td v-if="!auth.isMember">{{ b.memberName }}</td>
              <td>{{ formatRange(b.startAt, b.endAt) }}</td>
              <td>
                <span class="pill" :class="b.clearanceStillValid ? 'pill-ok' : 'pill-danger'">
                  {{ b.clearanceStillValid ? b.status : 'Clearance issue' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </section>

      <section class="panel stack">
        <h2 style="font-size:1.35rem">Quick actions</h2>
        <p style="margin:0;color:#567068;font-size:0.92rem">Jump to the next thing you need to do.</p>
        <RouterLink v-if="auth.isMember" class="btn btn-primary" to="/bays">Browse bays & book</RouterLink>
        <RouterLink v-if="auth.isMember" class="btn btn-secondary" to="/certifications">Check my tickets</RouterLink>
        <RouterLink v-if="auth.isSupervisor" class="btn btn-primary" to="/supervise">Grant or revoke clearance</RouterLink>
        <RouterLink v-if="auth.isAdmin" class="btn btn-secondary" to="/admin">Manage catalog & staff</RouterLink>
        <RouterLink class="btn btn-secondary" to="/notices">Read notices</RouterLink>
      </section>
    </div>
  </div>
</template>
