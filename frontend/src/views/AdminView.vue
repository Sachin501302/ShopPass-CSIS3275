<script setup>
import { onMounted, ref } from 'vue'
import api from '../api/client'

const bays = ref([])
const users = ref([])
const message = ref('')
const error = ref('')
const bayName = ref('')
const bayLocation = ref('')
const toolBayId = ref(null)
const toolName = ref('')
const toolCert = ref('Hot Work')
const staff = ref({ name: '', email: '', password: 'password123', role: 'SUPERVISOR' })

async function load() {
  const [{ data: bayData }, { data: userData }] = await Promise.all([
    api.get('/bays/all'),
    api.get('/admin/users'),
  ])
  bays.value = bayData
  users.value = userData
  if (!toolBayId.value && bayData.length) toolBayId.value = bayData[0].id
}

async function createBay() {
  error.value = ''
  message.value = ''
  try {
    await api.post('/bays', { name: bayName.value, location: bayLocation.value })
    bayName.value = ''
    bayLocation.value = ''
    message.value = 'Bay created.'
    await load()
  } catch (e) {
    error.value = e.message
  }
}

async function addTool() {
  error.value = ''
  message.value = ''
  try {
    await api.post(`/bays/${toolBayId.value}/tools`, {
      name: toolName.value,
      requiredCertificationType: toolCert.value,
    })
    toolName.value = ''
    message.value = 'Tool added. Future bookings were re-checked.'
    await load()
  } catch (e) {
    error.value = e.message
  }
}

async function createStaff() {
  error.value = ''
  message.value = ''
  try {
    await api.post('/admin/staff', staff.value)
    message.value = 'Staff account created.'
    staff.value = { name: '', email: '', password: 'password123', role: 'SUPERVISOR' }
    await load()
  } catch (e) {
    error.value = e.message
  }
}

async function deactivate(id) {
  error.value = ''
  message.value = ''
  try {
    await api.post(`/admin/users/${id}/deactivate`)
    message.value = 'User deactivated.'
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
        <h1>Admin</h1>
        <p>Maintain the bay catalog, tools, and staff accounts.</p>
      </div>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="message" class="alert alert-ok">{{ message }}</div>

    <div class="grid-2">
      <section class="panel stack">
        <h2>Add bay</h2>
        <div class="form-row">
          <div class="field"><label>Name</label><input v-model="bayName" /></div>
          <div class="field"><label>Location</label><input v-model="bayLocation" /></div>
        </div>
        <button class="btn btn-primary" @click="createBay">Create bay</button>

        <h2>Add tool to bay</h2>
        <div class="field">
          <label>Bay</label>
          <select v-model="toolBayId">
            <option v-for="b in bays" :key="b.id" :value="b.id">{{ b.name }}</option>
          </select>
        </div>
        <div class="form-row">
          <div class="field"><label>Tool name</label><input v-model="toolName" /></div>
          <div class="field"><label>Required certification</label><input v-model="toolCert" /></div>
        </div>
        <button class="btn btn-primary" @click="addTool">Add tool</button>

        <h2>Catalog</h2>
        <article v-for="bay in bays" :key="bay.id" style="padding:0.8rem 0;border-bottom:1px solid var(--line)">
          <strong>{{ bay.name }}</strong>
          <div class="meta" style="color:#587068">{{ bay.location }} · {{ bay.active ? 'active' : 'inactive' }}</div>
          <div class="tools">
            <span v-for="t in bay.tools" :key="t.id" class="tool-chip">{{ t.name }} → {{ t.requiredCertificationType }}</span>
          </div>
        </article>
      </section>

      <section class="panel stack">
        <h2>Create staff</h2>
        <div class="field"><label>Name</label><input v-model="staff.name" /></div>
        <div class="field"><label>Email</label><input v-model="staff.email" type="email" /></div>
        <div class="field"><label>Temp password</label><input v-model="staff.password" /></div>
        <div class="field">
          <label>Role</label>
          <select v-model="staff.role">
            <option value="SUPERVISOR">SUPERVISOR</option>
            <option value="ADMINISTRATOR">ADMINISTRATOR</option>
          </select>
        </div>
        <button class="btn btn-primary" @click="createStaff">Create</button>

        <h2>Users</h2>
        <table class="table">
          <thead><tr><th>Name</th><th>Role</th><th>Status</th><th></th></tr></thead>
          <tbody>
            <tr v-for="u in users" :key="u.id">
              <td>
                <div>{{ u.name }}</div>
                <div style="font-size:0.8rem;color:#607077">{{ u.email }}</div>
              </td>
              <td>{{ u.role }}</td>
              <td><span class="pill" :class="u.active ? 'pill-ok' : 'pill-muted'">{{ u.active ? 'Active' : 'Inactive' }}</span></td>
              <td>
                <button v-if="u.active" class="btn btn-danger" @click="deactivate(u.id)">Deactivate</button>
              </td>
            </tr>
          </tbody>
        </table>
      </section>
    </div>
  </div>
</template>
