<template>
  <div class="table-container">
    <h2>Persons</h2>
    <div class="table-actions">
      <div class="search-group">
        <label for="person-search">Search by name:</label>
        <input
          id="person-search"
          v-model="searchQuery"
          type="text"
          placeholder="Enter person name"
        />
      </div>
      <div class="actions-group">
        <button class="primary-btn" @click="openCreatePersonForm">
          Create Person
        </button>
        <button class="secondary-btn" @click="openKillersForm">
          Create Killers Team
        </button>
      </div>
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
            :class="{ sorted: sortKey === 'name', desc: sortKey === 'name' && sortDirection === 'desc' }"
            @click="setSort('name')"
          >
            Name
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'eyeColor', desc: sortKey === 'eyeColor' && sortDirection === 'desc' }"
            @click="setSort('eyeColor')"
          >
            Eye Color
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'hairColor', desc: sortKey === 'hairColor' && sortDirection === 'desc' }"
            @click="setSort('hairColor')"
          >
            Hair Color
          </th>
          <th @click="editLocation">Location</th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'birthday', desc: sortKey === 'birthday' && sortDirection === 'desc' }"
            @click="setSort('birthday')"
          >
            Birthday
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'height', desc: sortKey === 'height' && sortDirection === 'desc' }"
            @click="setSort('height')"
          >
            Height
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'nationality', desc: sortKey === 'nationality' && sortDirection === 'desc' }"
            @click="setSort('nationality')"
          >
            Nationality
          </th>
          <th>Actions</th>
        </tr>
        <tr class="filters-row">
          <th>
            <input v-model.lazy="columnFilters.id" placeholder="ID" />
          </th>
          <th>
            <input v-model.lazy="columnFilters.name" placeholder="Name" />
          </th>
          <th>
            <select v-model="columnFilters.eyeColor">
              <option value="">All</option>
              <option v-for="color in colorOptions" :key="`filter-eye-${color}`" :value="color">{{ color }}</option>
            </select>
          </th>
          <th>
            <select v-model="columnFilters.hairColor">
              <option value="">All</option>
              <option v-for="color in colorOptions" :key="`filter-hair-${color}`" :value="color">{{ color }}</option>
            </select>
          </th>
          <th></th>
          <th>
            <input v-model.lazy="columnFilters.birthday" placeholder="Birthday" />
          </th>
          <th>
            <input v-model.lazy="columnFilters.height" placeholder="Height" />
          </th>
          <th>
            <select v-model="columnFilters.nationality">
              <option value="">All</option>
              <option v-for="nat in nationalityOptions" :key="`filter-nat-${nat}`" :value="nat">{{ nat }}</option>
            </select>
          </th>
          <th></th>
        </tr>
      </thead>
      <tbody v-if="filteredPersons.length > 0">
        <tr v-for="person in paginatedPersons" :key="person.id">
          <td>{{ person.id }}</td>
          <td>{{ person.name }}</td>
          <td>{{ person.eyeColor }}</td>
          <td>{{ person.hairColor }}</td>
          <td @click="editLocation(person)">{{ locationSummary(person.location) }}</td>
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
    <div
      v-if="!loading && filteredPersons.length > 0 && totalPages > 1"
      class="pagination"
    >
      <button @click="goToPreviousPage" :disabled="currentPage === 1">Prev</button>
      <span>Page {{ currentPage }} of {{ totalPages }}</span>
      <button @click="goToNextPage" :disabled="currentPage === totalPages">Next</button>
    </div>
    <p v-else-if="!loading">No persons match the current filters.</p>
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
            <option :value="null">-</option>
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>

          <label>Birthday:</label>
          <input v-model="editData.birthday" type="datetime-local" />

          <label>Height:</label>
          <input v-model="editData.height" type="number" step="0.01" />

          <label>Nationality:</label>
          <select v-model="editData.nationality">
            <option :value="null">-</option>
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
          <input v-model="locationData.x" type="number" step="0.01" />

          <label>Y:</label>
          <input v-model="locationData.y" type="number" step="0.01" />

          <label>Z:</label>
          <input v-model="locationData.z" type="number" step="0.01" />

          <button type="submit">Save</button>
          <button type="button" @click="closeEditLocation">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Create Person Modal -->
    <div v-if="isCreatePersonFormOpen" class="modal" @click="closeCreatePersonForm">
      <div class="modal-content large" @click.stop>
        <h3>Create Person</h3>
        <form @submit.prevent="submitCreatePerson">
          <label>Name:</label>
          <input v-model="newPersonData.name" required />

          <label>Eye Color:</label>
          <select v-model="newPersonData.eyeColor">
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>

          <label>Hair Color:</label>
          <select v-model="newPersonData.hairColor">
            <option :value="null">-</option>
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>

          <label>Birthday:</label>
          <input v-model="newPersonData.birthday" type="datetime-local" />

          <label>Height:</label>
          <input v-model.number="newPersonData.height" type="number" step="0.01" />

          <label>Nationality:</label>
          <select v-model="newPersonData.nationality">
            <option :value="null">-</option>
            <option v-for="nat in nationalityOptions" :key="nat" :value="nat">{{ nat }}</option>
          </select>

          <fieldset class="location-fieldset">
            <legend>Location</legend>
            <label>X:</label>
            <input v-model="newPersonData.location.x" type="number" step="0.01" />
            <label>Y:</label>
            <input v-model="newPersonData.location.y" type="number" step="0.01" />
            <label>Z:</label>
            <input v-model="newPersonData.location.z" type="number" step="0.01" />
          </fieldset>

          <div class="modal-actions">
            <button type="submit" class="primary-btn">Create</button>
            <button type="button" @click="closeCreatePersonForm">Cancel</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Create Killers Team Modal -->
    <div v-if="isKillersFormOpen" class="modal" @click="closeKillersForm">
      <div class="modal-content large" @click.stop>
        <h3>Create Killers Team</h3>
        <div class="team-members">
          <div
            v-for="(member, index) in killersTeamMembers"
            :key="index"
            class="team-member-card"
          >
            <h4>Member {{ index + 1 }}</h4>
            <label>Name:</label>
            <input v-model="member.name" required />

            <label>Eye Color:</label>
            <select v-model="member.eyeColor">
              <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
            </select>

            <label>Hair Color:</label>
            <select v-model="member.hairColor">
              <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
            </select>

            <label>Birthday:</label>
            <input v-model="member.birthday" type="datetime-local" />

            <label>Height:</label>
            <input v-model="member.height" type="number" step="0.01" />

            <label>Nationality:</label>
            <select v-model="member.nationality">
              <option v-for="nat in nationalityOptions" :key="nat" :value="nat">{{ nat }}</option>
            </select>

            <fieldset class="location-fieldset">
              <legend>Location</legend>
              <label>X:</label>
              <input v-model="member.location.x" type="number" step="0.01" />
              <label>Y:</label>
              <input v-model="member.location.y" type="number" step="0.01" />
              <label>Z:</label>
              <input v-model="member.location.z" type="number" step="0.01" />
            </fieldset>

            <button
              type="button"
              class="delete-btn outline"
              @click="removeKillersTeamMember(index)"
              v-if="killersTeamMembers.length > 1"
            >
              Remove Member
            </button>
          </div>
        </div>

        <button type="button" class="secondary-btn" @click="addKillersTeamMember">
          Add Member
        </button>

        <p v-if="killersFormError" class="form-error">{{ killersFormError }}</p>

        <div class="modal-actions">
          <button type="button" @click="submitKillersTeam" class="primary-btn">
            Submit Team
          </button>
          <button type="button" @click="closeKillersForm">
            Cancel
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch, onMounted, onUnmounted } from 'vue'
import { createKillersTeam, fetchPersons, deletePerson as deletePersonApi, updatePerson, createPerson as createPersonApi } from '../services/personWebSocket.js'
import { Person, COLORS, NATIONALITIES } from '../models.js'

const persons = ref([])
const loading = ref(false)
const error = ref('')
const searchQuery = ref('')
const editingPerson = ref(null)
const editingLocationPerson = ref(null)
const editData = ref({})
const editingLocation = ref(false)

const locationData = ref({})
const colorOptions = Object.values(COLORS)
const nationalityOptions = Object.values(NATIONALITIES)
const isCreatePersonFormOpen = ref(false)
const newPersonData = ref(createEmptyPerson())
const isKillersFormOpen = ref(false)
const killersTeamMembers = ref([])
const killersFormError = ref('')
const pageSize = 10
const currentPage = ref(1)
const columnFilters = reactive({
  id: '',
  name: '',
  eyeColor: '',
  hairColor: '',
  birthday: '',
  height: '',
  nationality: ''
})
const sortKey = ref('')
const sortDirection = ref('asc')

function createEmptyPerson() {
  return {
    name: '',
    eyeColor: colorOptions[0] || '',
    hairColor: null,
    birthday: '',
    height: null,
    nationality: null,
    location: {
      x: '',
      y: '',
      z: ''
    }
  }
}

const formatLocation = (location = {}) => {
  if (!location) return null
  const fields = ['x', 'y', 'z']
  const hasValue = fields.some((key) => {
    const value = location[key]
    return value !== '' && value !== null && value !== undefined
  })
  if (!hasValue) return null
  return {
    x: location.x === '' || location.x === null || location.x === undefined ? null : Number(location.x),
    y: location.y === '' || location.y === null || location.y === undefined ? null : Number(location.y),
    z: location.z === '' || location.z === null || location.z === undefined ? null : Number(location.z)
  }
}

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
    console.log('incoming persons:', response)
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
  editData.value = {
    ...person,
    location: person.location
      ? { ...person.location }
      : { x: '', y: '', z: '' }
  }
}

const saveEdit = async () => {
  try {
    const payload = {
      id: editingPerson.value?.id,
      name: editData.value.name?.trim() || '',
      eyeColor: editData.value.eyeColor || null,
      hairColor: editData.value.hairColor || null,
      birthday: editData.value.birthday || null,
      height: editData.value.height ?? null,
      nationality: editData.value.nationality || null,
      location: formatLocation(editData.value.location)
    }
    await updatePerson(payload)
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
  if (!location) return '—'

  if( location.x === null && location.y === null && location.z === null ) return '-'

  const x = location.x ?? '—'
  const y = location.y ?? '—'
  const z = location.z ?? '—'

  return `X:${x}, Y:${y}, Z:${z}`
}

const editLocation = (person) => {
  if(!person || !person.location) return

  editingLocation.value = true
  editingLocationPerson.value = person
  locationData.value = person.location
    ? { ...person.location }
    : { x: '', y: '', z: '' }
}

const saveLocationEdit = async () => {
  if (!editingLocationPerson.value) return

  const updated = {
    ...editingLocationPerson.value,
    location: formatLocation(locationData.value)
  }
  
  try{
    await updatePerson(updated)
    closeEditLocation()
    await loadPersons()
  } catch (err) {
    alert('Failed to update location')
    console.error(err)
  }
}

const closeEditLocation = () => {
  editingLocation.value = false
  locationData.value = {}
  editingLocationPerson.value = null
}

const openCreatePersonForm = () => {
  newPersonData.value = createEmptyPerson()
  isCreatePersonFormOpen.value = true
}

const closeCreatePersonForm = () => {
  isCreatePersonFormOpen.value = false
}

const submitCreatePerson = async () => {
  if (!newPersonData.value.name.trim()) {
    alert('Name is required')
    return
  }

  const rawLocation = newPersonData.value.location || {}

  const payload = {
    name: newPersonData.value.name.trim(),
    eyeColor: newPersonData.value.eyeColor || null,
    hairColor: newPersonData.value.hairColor || null,
    birthday: newPersonData.value.birthday || null,
    height: newPersonData.value.height ?? null,
    nationality: newPersonData.value.nationality || null,
    location: formatLocation(rawLocation)
  }

  try {
    await createPersonApi(payload)
    closeCreatePersonForm()
    await loadPersons()
  } catch (err) {
    alert('Failed to create person')
    console.error(err)
  }
}

const filteredPersons = computed(() => {
  const query = searchQuery.value.trim().toLowerCase()
  return persons.value.filter((person) => {
    if (query && !(person.name || '').toLowerCase().includes(query)) return false

    if (columnFilters.id && !String(person.id ?? '').includes(columnFilters.id.trim())) return false

    if (columnFilters.name && !(person.name || '').toLowerCase().includes(columnFilters.name.trim().toLowerCase())) return false

    if (columnFilters.eyeColor && person.eyeColor !== columnFilters.eyeColor) return false

    if (columnFilters.hairColor && person.hairColor !== columnFilters.hairColor) return false

    if (columnFilters.birthday && !(person.birthday || '').includes(columnFilters.birthday.trim())) return false

    if (columnFilters.height && !String(person.height ?? '').includes(columnFilters.height.trim())) return false

    if (columnFilters.nationality && person.nationality !== columnFilters.nationality) return false

    return true
  })
})

const sortedPersons = computed(() => {
  const data = [...filteredPersons.value]
  if (!sortKey.value) return data

  const multiplier = sortDirection.value === 'asc' ? 1 : -1
  const key = sortKey.value

  return data.sort((a, b) => {
    const aVal = getPersonSortValue(a, key)
    const bVal = getPersonSortValue(b, key)

    if (aVal === bVal) return 0
    if (aVal === undefined || aVal === null) return -1 * multiplier
    if (bVal === undefined || bVal === null) return 1 * multiplier

    if (typeof aVal === 'number' && typeof bVal === 'number') {
      return aVal < bVal ? -1 * multiplier : 1 * multiplier
    }

    return String(aVal).localeCompare(String(bVal)) * multiplier
  })
})

const totalPages = computed(() => {
  const total = Math.ceil(filteredPersons.value.length / pageSize)
  return total > 0 ? total : 1
})

const paginatedPersons = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return sortedPersons.value.slice(start, start + pageSize)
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

watch(filteredPersons, () => {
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

const createEmptyKillersMember = () => createEmptyPerson()

const setSort = (key) => {
  if (sortKey.value === key) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortKey.value = key
    sortDirection.value = 'asc'
  }
}

const getPersonSortValue = (person, key) => {
  switch (key) {
    case 'id':
      return person.id ?? 0
    case 'name':
      return (person.name || '').toLowerCase()
    case 'eyeColor':
      return person.eyeColor || ''
    case 'hairColor':
      return person.hairColor || ''
    case 'birthday':
      return person.birthday || ''
    case 'height':
      return person.height ?? 0
    case 'nationality':
      return person.nationality || ''
    default:
      return ''
  }
}

const openKillersForm = () => {
  killersFormError.value = ''
  if (killersTeamMembers.value.length === 0) {
    killersTeamMembers.value = [createEmptyKillersMember()]
  }
  isKillersFormOpen.value = true
}

const closeKillersForm = () => {
  isKillersFormOpen.value = false
  killersTeamMembers.value = []
}

const addKillersTeamMember = () => {
  killersTeamMembers.value.push(createEmptyKillersMember())
}

const removeKillersTeamMember = (index) => {
  killersTeamMembers.value.splice(index, 1)
}

const submitKillersTeam = async () => {
  killersFormError.value = ''
  if (killersTeamMembers.value.length === 0) {
    killersFormError.value = 'Add at least one member to create a team.'
    return
  }

  let payload
  try {
    payload = killersTeamMembers.value.map((member) => {
      if (!member.name.trim()) {
        throw new Error('Each member must have a name.')
      }
      return {
        name: member.name.trim(),
        eyeColor: member.eyeColor || null,
        hairColor: member.hairColor || null,
        birthday: member.birthday || null,
        height: member.height !== null && member.height !== '' ? Number(member.height) : null,
        nationality: member.nationality || null,
        location: {
          x: Number(member.location.x) || 0,
          y: Number(member.location.y) || 0,
          z: Number(member.location.z) || 0
        }
      }
    })
  } catch (err) {
    killersFormError.value = err.message
    return
  }
  console.log("killers team: ", payload)
  try {
    await createKillersTeam(payload)
    closeKillersForm()
    await loadPersons();
  } catch (err) {
    console.error(err)
    killersFormError.value = err.message || 'Failed to create killers team.'
  }
}

addKillersTeamMember()
</script>

<style scoped>
.table-container {
  margin: 1rem 0;
}

.table-actions {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 1rem;
  margin-bottom: 1rem;
}

.search-group {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.actions-group {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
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

.secondary-btn {
  padding: 0.5rem 1rem;
  background-color: #6c757d;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 1rem;
}

.table-actions .secondary-btn {
  margin-top: 0;
}

.secondary-btn:hover {
  background-color: #5a6268;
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

.modal-content.large {
  max-width: 700px;
  max-height: 90vh;
  overflow-y: auto;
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

.team-members {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
  margin-bottom: 1rem;
}

.team-member-card {
  border: 1px solid #dee2e6;
  padding: 1rem;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.team-member-card h4 {
  margin: 0;
}

.location-fieldset {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 6px;
  padding: 0.5rem;
}

.location-fieldset legend {
  padding: 0 0.25rem;
  font-weight: bold;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
}

.delete-btn.outline {
  background-color: transparent;
  color: #dc3545;
  border: 1px solid #dc3545;
}

.form-error {
  color: #dc3545;
  margin-top: 0.5rem;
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

.filters-row input,
.filters-row select {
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
</style>
