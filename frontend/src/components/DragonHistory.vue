<template>
  <div class="history-container">
    <div class="history-controls">
      <div class="field">
        <label for="history-user">Username</label>
        <input
          id="history-user"
          v-model="username"
          type="text"
          placeholder="Enter username"
          :disabled="isAdmin"
        />
      </div>
      <label class="admin-toggle">
        <input type="checkbox" v-model="isAdmin" />
        <span>Admin</span>
      </label>
      <button class="primary-btn" @click="getHistory">Get History</button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <table v-if="hasLoaded" class="history-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>User</th>
          <th>Status</th>
          <th>Number Of Uploaded Entities</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(entry, index) in history" :key="entry.id || index">
          <td>{{ entry.id}}</td>
          <td>{{ entry.username }}</td>
          <td>{{ entry.status }}</td>
          <td>{{ entry.numberOfUploadedEntities }}</td>
        </tr>
        <tr v-if="history.length === 0">
          <td colspan="4" class="empty">No history records.</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { fetchHistory } from '../services/dragonWebSocket.js'

const username = ref('')
const isAdmin = ref(false)
const history = ref([])
const error = ref('')
const hasLoaded = ref(false)

const getHistory = async () => {
  error.value = ''
  try {
    if (isAdmin.value) {
      const data = await fetchHistory('admin')
      history.value = Array.isArray(data) ? data : []
      hasLoaded.value = true
      return
    }

    const trimmed = username.value.trim()
    if (!trimmed) {
      error.value = 'Введите имя пользователя или включите режим Admin.'
      return
    }
    if (trimmed.toLowerCase() === 'admin') {
      error.value = 'Имя admin запрещено. Используйте переключатель Admin.'
      return
    }

    const data = await fetchHistory(trimmed)
    history.value = Array.isArray(data) ? data : []
    hasLoaded.value = true
  } catch (err) {
    error.value = err.message || 'Failed to load history.'
    hasLoaded.value = true
    history.value = []
  }
}

watch(isAdmin, (value) => {
  if (value) {
    username.value = ''
  }
})
</script>

<style src="./DragonHistory.css" scoped></style>
