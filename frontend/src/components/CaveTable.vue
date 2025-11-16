<template>
  <div class="table-container">
    <h2>Dragon Caves</h2>
    <div class="table-actions">
      <button class="primary-btn" @click="openCreateCaveForm">
        Create Cave
      </button>
    </div>

    <table v-if="!loading">
      <thead>
        <tr>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'id', desc: sortKey === 'id' && sortDirection === 'desc' }"
            @click="setSort('id')"
          >
            ID
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'depth', desc: sortKey === 'depth' && sortDirection === 'desc' }"
            @click="setSort('depth')"
          >
            Depth
          </th>
          <th>Actions</th>
        </tr>
        <tr class="filters-row">
          <th>
            <input v-model.lazy="columnFilters.id" placeholder="ID" />
          </th>
          <th>
            <input v-model.lazy="columnFilters.depth" placeholder="Depth" />
          </th>
          <th></th>
        </tr>
      </thead>
      <tbody v-if="filteredCaves.length > 0">
        <tr v-for="cave in paginatedCaves" :key="cave.id">
          <td>{{ cave.id }}</td>
          <td>{{ cave.depth }}</td>
          <td>
            <button @click="editCave(cave)" class="edit-btn">Edit</button>
            <button @click="deleteCave(cave.id)" class="delete-btn">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
    <div
      v-if="!loading && filteredCaves.length > 0 && totalPages > 1"
      class="pagination"
    >
      <button @click="goToPreviousPage" :disabled="currentPage === 1">Prev</button>
      <span>Page {{ currentPage }} of {{ totalPages }}</span>
      <button @click="goToNextPage" :disabled="currentPage === totalPages">Next</button>
    </div>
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

    <!-- Create Cave Modal -->
    <div v-if="isCreateCaveFormOpen" class="modal" @click="closeCreateCaveForm">
      <div class="modal-content" @click.stop>
        <h3>Create Cave</h3>
        <form @submit.prevent="submitCreateCave">
          <label>Depth:</label>
          <input v-model.number="newCaveData.depth" type="number" required />
          <div class="modal-actions">
            <button type="submit" class="primary-btn">Create</button>
            <button type="button" @click="closeCreateCaveForm">Cancel</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch, onMounted, onUnmounted } from 'vue'
import { fetchCaves, deleteCave as deleteCaveApi, updateCave, createCave as createCaveApi } from '../services/caveWebSocket.js'
import { DragonCave } from '../models.js'

const caves = ref([])
const loading = ref(false)
const error = ref('')
const editingCave = ref(null)
const editData = ref({})
const isCreateCaveFormOpen = ref(false)
const newCaveData = ref({ depth: 0 })
const pageSize = 10
const currentPage = ref(1)
const columnFilters = reactive({
  id: '',
  depth: ''
})
const sortKey = ref('')
const sortDirection = ref('asc')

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

const filteredCaves = computed(() => {
  return caves.value.filter((cave) => {
    if (columnFilters.id && !String(cave.id ?? '').includes(columnFilters.id.trim())) return false
    if (columnFilters.depth && !String(cave.depth ?? '').includes(columnFilters.depth.trim())) return false
    return true
  })
})

const sortedCaves = computed(() => {
  const data = [...filteredCaves.value]
  if (!sortKey.value) return data

  const multiplier = sortDirection.value === 'asc' ? 1 : -1
  const key = sortKey.value

  return data.sort((a, b) => {
    const aVal = getCaveSortValue(a, key)
    const bVal = getCaveSortValue(b, key)

    if (aVal === bVal) return 0
    if (aVal === undefined || aVal === null) return -1 * multiplier
    if (bVal === undefined || bVal === null) return 1 * multiplier
    return aVal < bVal ? -1 * multiplier : 1 * multiplier
  })
})

const totalPages = computed(() => {
  const total = Math.ceil(filteredCaves.value.length / pageSize)
  return total > 0 ? total : 1
})

const paginatedCaves = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return sortedCaves.value.slice(start, start + pageSize)
})

const goToPreviousPage = () => {
  if (currentPage.value > 1) {
    currentPage.value -= 1
  }
}

const goToNextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value += 1
  }
}

watch(filteredCaves, () => {
  currentPage.value = 1
})

watch(totalPages, (newTotal) => {
  if (currentPage.value > newTotal) {
    currentPage.value = newTotal
  }
})

watch(columnFilters, () => {
  currentPage.value = 1
}, { deep: true })

watch([sortKey, sortDirection], () => {
  currentPage.value = 1
})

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

const openCreateCaveForm = () => {
  newCaveData.value = { depth: 0 }
  isCreateCaveFormOpen.value = true
}

const closeCreateCaveForm = () => {
  isCreateCaveFormOpen.value = false
}

const submitCreateCave = async () => {
  try {
    await createCaveApi({ depth: newCaveData.value.depth ?? 0 })
    closeCreateCaveForm()
    await loadCaves()
  } catch (err) {
    alert('Failed to create cave')
    console.error(err)
  }
}

const setSort = (key) => {
  if (sortKey.value === key) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortKey.value = key
    sortDirection.value = 'asc'
  }
}

const getCaveSortValue = (cave, key) => {
  switch (key) {
    case 'id':
      return cave.id ?? 0
    case 'depth':
      return cave.depth ?? 0
    default:
      return 0
  }
}
</script>

<style scoped>
.table-container {
  margin: 1rem 0;
}

.table-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 1rem;
}

.primary-btn {
  padding: 0.5rem 1rem;
  background-color: #007bff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.primary-btn:hover {
  background-color: #0069d9;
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

td {
    color: #0461c4ff;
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

.pagination {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.pagination button {
  color: black;
  padding: 0.25rem 0.75rem;
  border: 1px solid #ccc;
  background-color: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.filters-row input {
  width: 100%;
  box-sizing: border-box;
  padding: 0.25rem;
  font-size: 0.85rem;
}

.sortable {
  cursor: pointer;
  user-select: none;
}

.sortable.sorted {
  color: #007bff;
}

.sortable.sorted::after {
  content: ' ▲';
  font-size: 0.75rem;
}

.sortable.sorted.desc::after {
  content: ' ▼';
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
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
