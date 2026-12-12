<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const certs = ref([])

function pillClass(status) {
  if (status === 'VALID') return 'pill-ok'
  if (status === 'EXPIRED') return 'pill-warn'
  return 'pill-danger'
}

onMounted(async () => {
  const { data } = await api.get('/certifications/mine')
  certs.value = data
  await auth.refreshProfile()
})
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>My tickets</h1>
        <p>Tool bays need every required certification to still be valid on every date your session touches.</p>
      </div>
    </div>

    <div v-for="w in auth.warnings" :key="w" class="alert alert-warn">{{ w }}</div>

    <section class="panel">
      <div v-if="!certs.length" class="empty">
        You have no certifications yet. Ask a supervisor for clearance before booking a tool bay.
      </div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>Type</th>
            <th>Granted</th>
            <th>Expires</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in certs" :key="c.id">
            <td>{{ c.certificationType }}</td>
            <td>{{ c.grantedOn }}</td>
            <td>{{ c.expiresOn }}</td>
            <td>
              <span class="pill" :class="pillClass(c.status)">{{ c.status }}</span>
              <div v-if="c.revokeReason" style="font-size:0.82rem;color:#607077;margin-top:0.25rem">{{ c.revokeReason }}</div>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>
