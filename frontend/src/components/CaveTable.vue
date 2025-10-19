<template>
  <div class="table-container">
    <h2>Dragon Caves</h2>
    <table v-if="!loading && caves.length > 0">
      <thead>
        <tr>
          <th>ID</th>
          <th>Depth</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="cave in caves" :key="cave.id">
          <td>{{ cave.id }}</td>
          <td>{{ cave.depth }}</td>
          <td>
            <button @click="editCave(cave)" class="edit-btn">Edit</button>
            <button @click="deleteCave(cave.id)" class="delete-btn">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-else-if="!loading">No caves found.</p>
    <p v-if="loading">Loading...</p>
    <p v-if="error">{{ error }}</p>

    <!-- Edit Modal -->
    <div v-if="editingCave" class="modal" @click="closeEdit">
      <div class="modal-content" @click.stop>
        <h3>Edit Cave</h3>
        <form @submit.prevent="saveEdit">
          <label>Depth:</label>
          <input v-model.number="editData.depth" type="number" required />
          <button type="submit">Save</button>
          <button type="button" @click="closeEdit">Cancel</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { fetchCaves, deleteCave as deleteCaveApi, updateCave } from '../services/caveWebSocket.js'
import { DragonCave } from '../models.js'

const caves = ref([])
const loading = ref(false)
const error = ref('')
const editingCave = ref(null)
const editData = ref({})

const handleWebSocketNotification = (notification) => {
  console.log('Cave notification received:', notification)
  if (notification.message === 'Cave updated' ||
      notification.message === 'Cave deleted' ||
      notification.message === 'New cave created') {
    loadCaves() // Reload data when changes occur
  }
}

onMounted(async () => {
  await loadCaves()
  const { onCaveWebSocketNotification, offCaveWebSocketNotification } = await import('../services/caveWebSocket.js')
  onCaveWebSocketNotification(handleWebSocketNotification)
})

onUnmounted(async () => {
  const { offCaveWebSocketNotification } = await import('../services/caveWebSocket.js')
  offCaveWebSocketNotification(handleWebSocketNotification)
})

const loadCaves = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await fetchCaves()
    caves.value = response.map(cave => new DragonCave(cave))
  } catch (err) {
    error.value = 'Failed to load caves'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const deleteCave = async (id) => {
  if (!confirm('Are you sure you want to delete this cave?')) return
  try {
    await deleteCaveApi(id)
    await loadCaves()
  } catch (err) {
    alert('Failed to delete cave')
    console.error(err)
  }
}

const editCave = (cave) => {
  editingCave.value = cave
  editData.value = { ...cave }
}

const saveEdit = async () => {
  try {
    await updateCave(editingCave.value.id, editData.value)
    closeEdit()
    await loadCaves()
  } catch (err) {
    alert('Failed to update cave')
    console.error(err)
  }
}

const closeEdit = () => {
  editingCave.value = null
  editData.value = {}
}
</script>

<style scoped>
.table-container {
  margin: 1rem 0;
}

table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 1rem;
}

th, td {
  border: 1px solid #ddd;
  padding: 8px;
  text-align: left;
}

th {
  background-color: #f2f2f2;
}

.edit-btn, .delete-btn {
  margin-right: 5px;
  padding: 5px 10px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.edit-btn {
  background-color: #007bff;
  color: white;
}

.delete-btn {
  background-color: #dc3545;
  color: white;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  max-width: 400px;
  width: 90%;
}

form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

label {
  font-weight: bold;
}

input {
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 4px;
}
</style>