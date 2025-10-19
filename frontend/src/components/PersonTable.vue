<template>
  <div class="table-container">
    <h2>Persons</h2>
    <table v-if="!loading && persons.length > 0">
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Eye Color</th>
          <th>Hair Color</th>
          <th @click="editLocation">Location</th>
          <th>Birthday</th>
          <th>Height</th>
          <th>Nationality</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="person in persons" :key="person.id">
          <td>{{ person.id }}</td>
          <td>{{ person.name }}</td>
          <td>{{ person.eyeColor }}</td>
          <td>{{ person.hairColor }}</td>
          <td @click="editLocation(person.location)">{{ locationSummary(person.location) }}</td>
          <td>{{ person.birthday }}</td>
          <td>{{ person.height }}</td>
          <td>{{ person.nationality }}</td>
          <td>
            <button @click="editPerson(person)" class="edit-btn">Edit</button>
            <button @click="deletePerson(person.id)" class="delete-btn">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-else-if="!loading">No persons found.</p>
    <p v-if="loading">Loading...</p>
    <p v-if="error">{{ error }}</p>

    <!-- Edit Person Modal -->
    <div v-if="editingPerson" class="modal" @click="closeEdit">
      <div class="modal-content" @click.stop>
        <h3>Edit Person</h3>
        <form @submit.prevent="saveEdit">
          <label>Name:</label>
          <input v-model="editData.name" required />

          <label>Eye Color:</label>
          <select v-model="editData.eyeColor">
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>

          <label>Hair Color:</label>
          <select v-model="editData.hairColor">
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>

          <label>Birthday:</label>
          <input v-model="editData.birthday" type="datetime-local" />

          <label>Height:</label>
          <input v-model="editData.height" type="number" step="0.01" />

          <label>Nationality:</label>
          <select v-model="editData.nationality">
            <option v-for="nat in nationalityOptions" :key="nat" :value="nat">{{ nat }}</option>
          </select>

          <button type="submit">Save</button>
          <button type="button" @click="closeEdit">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Edit Location Modal -->
    <div v-if="editingLocation" class="modal" @click="closeEditLocation">
      <div class="modal-content" @click.stop>
        <h3>Edit Location</h3>
        <form @submit.prevent="saveLocationEdit">
          <label>X:</label>
          <input v-model="locationData.location_x" type="number" step="0.01" required />

          <label>Y:</label>
          <input v-model="locationData.location_y" type="number" step="0.01" required />

          <label>Z:</label>
          <input v-model="locationData.location_z" type="number" step="0.01" required />

          <button type="submit">Save</button>
          <button type="button" @click="closeEditLocation">Cancel</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { fetchPersons, deletePerson as deletePersonApi, updatePerson } from '../services/personWebSocket.js'
import { Person, COLORS, NATIONALITIES } from '../models.js'

const persons = ref([])
const loading = ref(false)
const error = ref('')
const editingPerson = ref(null)
const editData = ref({})
const editingLocation = ref(null)
const locationData = ref({})
const colorOptions = Object.values(COLORS)
const nationalityOptions = Object.values(NATIONALITIES)

const handleWebSocketNotification = (notification) => {
  console.log('Person notification received:', notification)
  if (notification.message === 'Person updated' ||
      notification.message === 'Person deleted' ||
      notification.message === 'New person created') {
    loadPersons() // Reload data when changes occur
  }
}

onMounted(async () => {
  await loadPersons()
  const { onPersonWebSocketNotification, offPersonWebSocketNotification } = await import('../services/personWebSocket.js')
  onPersonWebSocketNotification(handleWebSocketNotification)
})

onUnmounted(async () => {
  const { offPersonWebSocketNotification } = await import('../services/personWebSocket.js')
  offPersonWebSocketNotification(handleWebSocketNotification)
})

const loadPersons = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await fetchPersons()
    console.log('Fetched persons:', response)
    persons.value = response.map(person => new Person(person))
  } catch (err) {
    error.value = 'Failed to load persons'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const deletePerson = async (id) => {
  if (!confirm('Are you sure you want to delete this person?')) return
  try {
    await deletePersonApi(id)
    await loadPersons()
  } catch (err) {
    alert('Failed to delete person')
    console.error(err)
  }
}

const editPerson = (person) => {
  editingPerson.value = person
  editData.value = { ...person }
}

const saveEdit = async () => {
  try {
    await updatePerson(editData.value)
    closeEdit()
    await loadPersons()
  } catch (err) {
    alert('Failed to update person')
    console.error(err)
  }
}

const closeEdit = () => {
  editingPerson.value = null
  editData.value = {}
}

const locationSummary = (location) => {
  return `X:${location.location_x}, Y:${location.location_y}, Z:${location.location_z}`
}

const editLocation = (location) => {
  if (location) {
    editingLocation.value = true
    locationData.value = { ...location }
  }
}

const saveLocationEdit = async () => {
  // Note: This would require updating the person with the new location
  // For now, just close the modal as location editing might need backend support
  closeEditLocation()
}

const closeEditLocation = () => {
  editingLocation.value = null
  locationData.value = {}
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

td {
    color: #0461c4ff;
}

th {
  background-color: #f2f2f2;
}

th:hover {
  cursor: pointer;
  background-color: #e9ecef;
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