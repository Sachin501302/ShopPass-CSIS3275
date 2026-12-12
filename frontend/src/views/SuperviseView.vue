<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'

const query = ref('')
const members = ref([])
const selected = ref(null)
const certs = ref([])
const bays = ref([])
const certType = ref('Hot Work')
const expiresOn = ref('')
const revokeReason = ref('')
const blockReason = ref('')
const message = ref('')
const error = ref('')

async function search() {
  const { data } = await api.get('/admin/members', { params: { q: query.value || undefined } })
  members.value = data
}

async function selectMember(m) {
  selected.value = m
  const { data } = await api.get(`/certifications/member/${m.id}`)
  certs.value = data
}

async function loadBays() {
  const { data } = await api.get('/bays/all')
  bays.value = data
}

async function grant() {
  error.value = ''
  message.value = ''
  try {
    await api.post('/certifications', {
      memberId: selected.value.id,
      certificationType: certType.value,
      expiresOn: expiresOn.value,
    })
    message.value = 'Certification granted.'
    await selectMember(selected.value)
  } catch (e) {
    error.value = e.message
  }
}

async function revoke(id) {
  error.value = ''
  message.value = ''
  try {
    await api.post(`/certifications/${id}/revoke`, { reason: revokeReason.value || 'Revoked by supervisor' })
    message.value = 'Certification revoked. Dependent future bookings were cancelled.'
    revokeReason.value = ''
    await selectMember(selected.value)
  } catch (e) {
    error.value = e.message
  }
}

async function block(bay) {
  error.value = ''
  message.value = ''
  try {
    await api.post(`/bays/${bay.id}/block`, { reason: blockReason.value || 'Unsafe / out of service' })
    message.value = `${bay.name} blocked.`
    blockReason.value = ''
    await loadBays()
  } catch (e) {
    error.value = e.message
  }
}

async function unblock(bay) {
  await api.post(`/bays/${bay.id}/unblock`)
  message.value = `${bay.name} reopened.`
  await loadBays()
}

onMounted(async () => {
  const d = new Date()
  d.setMonth(d.getMonth() + 6)
  expiresOn.value = d.toISOString().slice(0, 10)
  await Promise.all([search(), loadBays()])
})
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>Certify & block</h1>
        <p>Grant or revoke clearance, and take a bay offline when it is unsafe.</p>
      </div>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="message" class="alert alert-ok">{{ message }}</div>

    <div class="grid-2">
      <section class="panel stack">
        <h2>Members</h2>
        <form class="actions" @submit.prevent="search">
          <input v-model="query" placeholder="Search name or email" style="flex:1;border:1px solid var(--line);border-radius:12px;padding:0.7rem 0.85rem" />
          <button class="btn btn-secondary">Search</button>
        </form>
        <div class="stack">
          <button
            v-for="m in members"
            :key="m.id"
            class="btn btn-secondary"
            style="justify-content:space-between;display:flex"
            @click="selectMember(m)"
          >
            <span>{{ m.name }}</span>
            <span style="opacity:0.7">{{ m.email }}</span>
          </button>
        </div>

        <div v-if="selected" class="stack" style="margin-top:0.5rem;padding-top:1rem;border-top:1px solid var(--line)">
          <h3>{{ selected.name }}</h3>
          <table class="table">
            <thead><tr><th>Type</th><th>Expires</th><th>Status</th><th></th></tr></thead>
            <tbody>
              <tr v-for="c in certs" :key="c.id">
                <td>{{ c.certificationType }}</td>
                <td>{{ c.expiresOn }}</td>
                <td><span class="pill" :class="c.status==='VALID'?'pill-ok':(c.status==='EXPIRED'?'pill-warn':'pill-danger')">{{ c.status }}</span></td>
                <td>
                  <button v-if="!c.status || c.status !== 'REVOKED'" class="btn btn-danger" @click="revoke(c.id)">Revoke</button>
                </td>
              </tr>
            </tbody>
          </table>
          <div class="field">
            <label>Revoke reason</label>
            <input v-model="revokeReason" placeholder="Why is clearance withdrawn?" />
          </div>
          <h3>Grant certification</h3>
          <div class="form-row">
            <div class="field">
              <label>Type</label>
              <input v-model="certType" />
            </div>
            <div class="field">
              <label>Expires</label>
              <input v-model="expiresOn" type="date" />
            </div>
          </div>
          <button class="btn btn-primary" @click="grant">Grant</button>
        </div>
      </section>

      <section class="panel stack">
        <h2>Bay blocks</h2>
        <div class="field">
          <label>Block reason</label>
          <input v-model="blockReason" placeholder="Unsafe / maintenance" />
        </div>
        <article v-for="bay in bays" :key="bay.id" class="bay-item">
          <div>
            <h3>{{ bay.name }}</h3>
            <div class="meta">{{ bay.location }}</div>
            <div style="margin-top:0.5rem">
              <span class="pill" :class="bay.blocked ? 'pill-danger' : 'pill-ok'">
                {{ bay.blocked ? `Blocked: ${bay.blockReason}` : 'Open' }}
              </span>
            </div>
          </div>
          <div class="actions">
            <button v-if="!bay.blocked" class="btn btn-danger" @click="block(bay)">Block</button>
            <button v-else class="btn btn-primary" @click="unblock(bay)">Unblock</button>
          </div>
        </article>
      </section>
    </div>
  </div>
</template>
