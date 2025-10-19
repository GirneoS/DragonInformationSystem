<template>
  <div class="table-container">
    <h2>Dragons</h2>
    <table v-if="!loading && dragons.length > 0">
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th @click="editCoordinates">Coordinates</th>
          <th>Creation Date</th>
          <th>Cave ID</th>
          <th>Killer ID</th>
          <th>Age</th>
          <th>Color</th>
          <th>Dragon Type</th>
          <th>Character</th>
          <th @click="editDragonHead">Dragon Head</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="dragon in dragons" :key="dragon.id">
          <td>{{ dragon.id }}</td>
          <td>{{ dragon.name }}</td>
          <td @click="editCoordinates(dragon.coordinates)">{{ coordinatesSummary(dragon.coordinates) }}</td>
          <td>{{ dragon.creation_date }}</td>
          <td @click="switchToCave(dragon.cave_id)" class="clickable-id">{{ dragon.cave_id }}</td>
          <td @click="switchToPerson(dragon.killer_id)" class="clickable-id">{{ dragon.killer_id }}</td>
          <td>{{ dragon.age }}</td>
          <td>{{ dragon.color }}</td>
          <td>{{ dragon.dragon_type }}</td>
          <td>{{ dragon.dragon_character }}</td>
          <td @click="editDragonHead(dragon.dragon_head)">{{ dragonHeadSummary(dragon.dragon_head) }}</td>
          <td>
            <button @click="editDragon(dragon)" class="edit-btn">Edit</button>
            <button @click="deleteDragon(dragon.id)" class="delete-btn">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-else-if="!loading">No dragons found.</p>
    <p v-if="loading">Loading...</p>
    <p v-if="error">{{ error }}</p>

    <!-- Edit Dragon Modal -->
    <div v-if="editingDragon" class="modal" @click="closeEdit">
      <div class="modal-content" @click.stop>
        <h3>Edit Dragon</h3>
        <form @submit.prevent="saveEdit">
          <label>Name:</label>
          <input v-model="editData.name" required />

          <label>Age:</label>
          <input v-model="editData.age" type="number" />

          <label>Color:</label>
          <select v-model="editData.color">
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>

          <label>Dragon Type:</label>
          <select v-model="editData.dragon_type">
            <option v-for="type in dragonTypeOptions" :key="type" :value="type">{{ type }}</option>
          </select>

          <label>Dragon Character:</label>
          <select v-model="editData.dragon_character">
            <option v-for="char in dragonCharacterOptions" :key="char" :value="char">{{ char }}</option>
          </select>

          <label>Cave ID:</label>
          <input v-model="editData.cave_id" type="number" />

          <label>Killer ID:</label>
          <input v-model="editData.killer_id" type="number" />

          <button type="submit">Save</button>
          <button type="button" @click="closeEdit">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Edit Coordinates Modal -->
    <div v-if="editingCoordinates" class="modal" @click="closeEditCoordinates">
      <div class="modal-content" @click.stop>
        <h3>Edit Coordinates</h3>
        <form @submit.prevent="saveCoordinatesEdit">
          <label>X Coordinate:</label>
          <input v-model.number="coordinatesData.x_coordinate" type="number" required />

          <label>Y Coordinate:</label>
          <input v-model.number="coordinatesData.y_coordinate" type="number" required />

          <button type="submit">Save</button>
          <button type="button" @click="closeEditCoordinates">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Edit Dragon Head Modal -->
    <div v-if="editingDragonHead" class="modal" @click="closeEditDragonHead">
      <div class="modal-content" @click.stop>
        <h3>Edit Dragon Head</h3>
        <form @submit.prevent="saveDragonHeadEdit">
          <label>Head Size:</label>
          <input v-model="dragonHeadData.head_size" type="number" step="0.01" required />

          <label>Eyes Count:</label>
          <input v-model="dragonHeadData.eyes_count" type="number" step="0.01" required />

          <label>Tooth Count:</label>
          <input v-model="dragonHeadData.tooth_count" type="number" step="0.01" required />

          <button type="submit">Save</button>
          <button type="button" @click="closeEditDragonHead">Cancel</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, defineEmits } from 'vue'
import { fetchDragons, deleteDragon as deleteDragonApi, updateDragon, onWebSocketNotification, offWebSocketNotification } from '../services/api.js'
import { Dragon, COLORS, DRAGON_TYPES, DRAGON_CHARACTERS } from '../models.js'

const emit = defineEmits(['switchEntity'])

const dragons = ref([])
const loading = ref(false)
const error = ref('')
const editingDragon = ref(null)
const editData = ref({})
const editingCoordinates = ref(null)
const coordinatesData = ref({})
const editingDragonHead = ref(null)
const dragonHeadData = ref({})
const colorOptions = Object.values(COLORS)
const dragonTypeOptions = Object.values(DRAGON_TYPES)
const dragonCharacterOptions = Object.values(DRAGON_CHARACTERS)

const handleWebSocketNotification = (notification) => {
  console.log('Dragon notification received:', notification)
  if (notification.message === 'Dragon updated' ||
      notification.message === 'Dragon deleted' ||
      notification.message === 'New dragon created') {
    loadDragons() // Reload data when changes occur
  }
}

onMounted(async () => {
  await loadDragons()
  onWebSocketNotification(handleWebSocketNotification)
})

onUnmounted(() => {
  offWebSocketNotification(handleWebSocketNotification)
})

const loadDragons = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await fetchDragons()
    console.log(response)
    dragons.value = response.map(dragon => new Dragon(dragon))
  } catch (err) {
    error.value = 'Failed to load dragons'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const deleteDragon = async (id) => {
  if (!confirm('Are you sure you want to delete this dragon?')) return
  try {
    await deleteDragonApi(id)
    await loadDragons()
  } catch (err) {
    alert('Failed to delete dragon')
    console.error(err)
  }
}

const editDragon = (dragon) => {
  editingDragon.value = dragon
  editData.value = { ...dragon }
}

const saveEdit = async () => {
  try {
    await updateDragon(editingDragon.value.id, editData.value)
    closeEdit()
    await loadDragons()
  } catch (err) {
    alert('Failed to update dragon')
    console.error(err)
  }
}

const closeEdit = () => {
  editingDragon.value = null
  editData.value = {}
}

const coordinatesSummary = (coordinates) => {
  return `X:${coordinates.x_coordinate}, Y:${coordinates.y_coordinate}`
}

const editCoordinates = (coordinates) => {
  if (coordinates) {
    editingCoordinates.value = true
    coordinatesData.value = { ...coordinates }
  }
}

const saveCoordinatesEdit = async () => {
  // Note: This would require updating the dragon with new coordinates
  // For now, just close the modal as coordinate editing might need backend support
  closeEditCoordinates()
}

const closeEditCoordinates = () => {
  editingCoordinates.value = null
  coordinatesData.value = {}
}

const dragonHeadSummary = (dragonHead) => {
  return `Size:${dragonHead.head_size}, Eyes:${dragonHead.eyes_count}, Teeth:${dragonHead.tooth_count}`
}

const editDragonHead = (dragonHead) => {
  if (dragonHead) {
    editingDragonHead.value = true
    dragonHeadData.value = { ...dragonHead }
  }
}

const saveDragonHeadEdit = async () => {
  // Note: This would require updating the dragon with new dragon head
  // For now, just close the modal as dragon head editing might need backend support
  closeEditDragonHead()
}

const closeEditDragonHead = () => {
  editingDragonHead.value = null
  dragonHeadData.value = {}
}

const switchToCave = (caveId) => {
  if (caveId) {
    emit('switchEntity', 'cave')
  }
}

const switchToPerson = (killerId) => {
  if (killerId) {
    emit('switchEntity', 'person')
  }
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

th:hover, .clickable-id {
  cursor: pointer;
  color: #007bff;
}

.clickable-id:hover {
  text-decoration: underline;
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

input, select {
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 4px;
}
</style>