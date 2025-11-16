<template>
  <div class="table-container">
    <h2>Dragons</h2>

    <div class="table-actions">
      <div class="search-group">
        <label for="dragon-search">Search by name:</label>
        <input
          id="dragon-search"
          v-model="searchQuery"
          type="text"
          placeholder="Enter dragon name"
        />
      </div>
      <div class="actions-group">
        <button class="secondary-btn" @click="openCharactersModal">
          Characters
        </button>
        <button class="secondary-btn" @click="openDeepestModal">
          Deepest cave
        </button>
        <button class="primary-btn" @click="openCreateForm">
          Create
        </button>
        <button class="danger-btn" @click="openDeleteByColorModal">
          Delete by color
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
          <th @click="editCoordinates">Coordinates</th>
          <th>Creation Date</th>
          <th>Cave ID</th>
          <th>Killer ID</th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'age', desc: sortKey === 'age' && sortDirection === 'desc' }"
            @click="setSort('age')"
          >
            Age
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'color', desc: sortKey === 'color' && sortDirection === 'desc' }"
            @click="setSort('color')"
          >
            Color
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'type', desc: sortKey === 'type' && sortDirection === 'desc' }"
            @click="setSort('type')"
          >
            Type
          </th>
          <th
            class="sortable"
            :class="{ sorted: sortKey === 'character', desc: sortKey === 'character' && sortDirection === 'desc' }"
            @click="setSort('character')"
          >
            Character
          </th>
          <th @click="editDragonHead">Head</th>
          <th>Actions</th>
        </tr>
        <tr class="filters-row">
          <th>
            <input v-model.lazy="columnFilters.id" placeholder="ID" />
          </th>
          <th>
            <input v-model.lazy="columnFilters.name" placeholder="Name" />
          </th>
          <th></th>
          <th></th>
          <th></th>
          <th></th>
          <th>
            <input v-model.lazy="columnFilters.age" placeholder="Age" />
          </th>
          <th>
            <select v-model="columnFilters.color">
              <option value="">All</option>
              <option v-for="color in colorOptions" :key="`filter-color-${color}`" :value="color">
                {{ color }}
              </option>
            </select>
          </th>
          <th>
            <select v-model="columnFilters.type">
              <option value="">All</option>
              <option v-for="type in dragonTypeOptions" :key="`filter-type-${type}`" :value="type">
                {{ type }}
              </option>
            </select>
          </th>
          <th>
            <select v-model="columnFilters.character">
              <option value="">All</option>
              <option v-for="char in dragonCharacterOptions" :key="`filter-character-${char}`" :value="char">
                {{ char }}
              </option>
            </select>
          </th>
          <th></th>
          <th></th>
        </tr>
      </thead>
      <tbody v-if="filteredDragons.length > 0">
        <tr v-for="dragon in paginatedDragons" :key="dragon.id">
          <td>{{ dragon.id }}</td>
          <td>{{ dragon.name }}</td>
          <td @click="editCoordinates(dragon)">{{ coordinatesSummary(dragon.coordinates) }}</td>
          <td>{{ dragon.creationDate }}</td>
          <td @click="switchToCave(dragon.cave)" class="clickable-id">{{ dragon.cave?.id || '—' }}</td>
          <td @click="switchToPerson(dragon.killer)" class="clickable-id">{{ dragon.killer?.id || "—" }}</td>
          <td>{{ dragon.age }}</td>
          <td>{{ dragon.color }}</td>
          <td>{{ dragon.type }}</td>
          <td>{{ dragon.character }}</td>
          <td @click="editDragonHead(dragon)">{{ dragonHeadSummary(dragon.head) }}</td>
          <td>
            <button @click="editDragon(dragon)" class="edit-btn">Edit</button>
            <button @click="deleteDragon(dragon.id)" class="delete-btn">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>
    <div
      v-if="!loading && filteredDragons.length > 0 && totalPages > 1"
      class="pagination"
    >
      <button @click="goToPreviousPage" :disabled="currentPage === 1">Prev</button>
      <span>Page {{ currentPage }} of {{ totalPages }}</span>
      <button @click="goToNextPage" :disabled="currentPage === totalPages">Next</button>
    </div>
    <p v-if="loading">Loading...</p>
    <p v-if="error">{{ error }}</p>

    <!-- Edit Dragon Modal -->
    <div v-if="isEditDragonOpen" class="modal" @click="closeEdit">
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
          <select v-model="editData.type">
            <option v-for="type in dragonTypeOptions" :key="type" :value="type">{{ type }}</option>
          </select>

          <label>Dragon Character:</label>
          <select v-model="editData.character">
            <option v-for="char in dragonCharacterOptions" :key="char" :value="char">{{ char }}</option>
          </select>

          <label>Cave ID:</label>
          <select v-model="editData.cave.id">
            <option value="">Select cave</option>
            <option v-for="cave in availableCaves" :key="cave.id" :value="cave.id">
              {{ cave?.id || '-' }} - depth {{ cave?.depth || '-' }}
            </option>
          </select>

          <label>Killer ID:</label>
          <select v-model="editData.killer.id">
            <option value="">Select killer</option>
            <option v-for="killer in availableKillers" :key="killer.id" :value="killer.id">
              {{ killer?.id || '-' }} - name {{ killer?.name || '-' }}
            </option>
          </select>

          <button type="submit">Save</button>
          <button type="button" @click="closeEdit">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Create Dragon Modal -->
    <div v-if="isCreateFormOpen" class="modal" @click="closeCreateForm">
      <div class="modal-content" @click.stop>
        <div class="modal-body">
          <h3>Create Dragon</h3>
          <form @submit.prevent="submitCreateDragon">
            <label>Name:</label>
            <input v-model="newDragonData.name" required />

            <label>Age:</label>
            <input v-model.number="newDragonData.age" type="number" min="0" />

            <label>Color:</label>
            <select v-model="newDragonData.color">
              <option :value="null"></option>
              <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
            </select>

            <label>Dragon Type:</label>
            <select v-model="newDragonData.type">
              <option :value="null"></option>
              <option v-for="type in dragonTypeOptions" :key="type" :value="type">{{ type }}</option>
            </select>

            <label>Dragon Character:</label>
            <select v-model="newDragonData.character">
              <option v-for="char in dragonCharacterOptions" :key="char" :value="char">{{ char }}</option>
            </select>

            <label>Cave ID:</label>
            <select v-model="newDragonData.cave">
              <option value="">Select cave</option>
              <option v-for="cave in availableCaves" :key="cave.id" :value="cave.id">
                {{ cave.id }} - depth {{ cave.depth }}
              </option>
            </select>
            <!-- <input v-model.number="newDragonData.cave" type="number" min="0" /> -->

            <label>Killer ID:</label>
            <select v-model="newDragonData.killer">
              <option value="">Select killer</option>
              <option v-for="killer in availableKillers" :key="killer.id" :value="killer.id">
                {{ killer.id }} - name {{ killer.name }}
              </option>
            </select>
            <!-- <input v-model.number="newDragonData.killer" type="number" min="0" /> -->

            <fieldset class="fieldset-group">
              <legend>Coordinates</legend>
              <label>X Coordinate:</label>
              <input v-model.number="newDragonData.coordinates.x" type="number" step="0.01" />
              <label>Y Coordinate:</label>
              <input v-model.number="newDragonData.coordinates.y" type="number" step="0.01" max="399" />
            </fieldset>

            <fieldset class="fieldset-group">
              <legend>Dragon Head</legend>
              <label>Head Size:</label>
              <input v-model.number="newDragonData.head.size" type="number" step="0.01" />
              <label>Eyes Count:</label>
              <input v-model.number="newDragonData.head.eyesCount" type="number" step="0.01" />
              <label>Tooth Count:</label>
              <input v-model.number="newDragonData.head.toothCount" type="number" step="0.01" />
            </fieldset>

            <button type="submit" class="primary-btn">Create</button>
            <button type="button" @click="closeCreateForm">Cancel</button>
          </form>
        </div>
      </div>
    </div>

    <!-- Unique Characters Modal -->
    <div v-if="isCharactersModalOpen" class="modal" @click="closeCharactersModal">
      <div class="modal-content" @click.stop>
        <h3>Unique Characters</h3>
        <p>{{ charactersList }}</p>
        <div class="modal-actions">
          <button type="button" class="primary-btn" @click="closeCharactersModal">Close</button>
        </div>
      </div>
    </div>

    <!-- Deepest Cave Modal -->
    <div v-if="isDeepestModalOpen" class="modal" @click="closeDeepestModal">
      <div class="modal-content" @click.stop>
        <h3>Deepest Cave Dragon</h3>
        <p>{{ deepestCaveSummary }}</p>
        <div class="modal-actions">
          <button type="button" class="primary-btn" @click="closeDeepestModal">Close</button>
        </div>
      </div>
    </div>

    <!-- Delete By Color Modal -->
    <div v-if="isDeleteByColorModalOpen" class="modal" @click="closeDeleteByColorModal">
      <div class="modal-content" @click.stop>
        <h3>Delete Dragons By Color</h3>
        <form @submit.prevent="confirmDeleteByColor">
          <label for="delete-color-select">Color:</label>
          <select id="delete-color-select" v-model="selectedDeleteColor" required>
            <option disabled value="">Select color</option>
            <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
          </select>
          <div class="modal-actions">
            <button type="submit" class="danger-btn">Confirm delete</button>
            <button type="button" @click="closeDeleteByColorModal">Cancel</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Edit Coordinates Modal -->
    <div v-if="isEditCoordinatesOpen" class="modal" @click="closeEditCoordinates">
      <div class="modal-content" @click.stop>
        <h3>Edit Coordinates</h3>
        <form @submit.prevent="saveCoordinatesEdit">
          <label>X Coordinate:</label>
          <input v-model.number="coordinatesData.x" type="number" required />

          <label>Y Coordinate:</label>
          <input v-model.number="coordinatesData.y" type="number" required max="399"/>

          <button type="submit">Save</button>
          <button type="button" @click="closeEditCoordinates">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Edit Dragon Head Modal -->
    <div v-if="isEditDragonHeadOpen" class="modal" @click="closeEditDragonHead">
      <div class="modal-content" @click.stop>
        <h3>Edit Dragon Head</h3>
        <form @submit.prevent="saveDragonHeadEdit">
          <label>Head Size:</label>
          <input v-model="dragonHeadData.size" type="number" step="0.01" required />

          <label>Eyes Count:</label>
          <input v-model="dragonHeadData.eyesCount" type="number" step="0.01" required />

          <label>Tooth Count:</label>
          <input v-model="dragonHeadData.toothCount" type="number" step="0.01" required />

          <button type="submit">Save</button>
          <button type="button" @click="closeEditDragonHead">Cancel</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch, onMounted, onUnmounted, defineEmits } from 'vue'
import { fetchDragons, deleteDragon as deleteDragonApi, updateDragon, onWebSocketNotification, offWebSocketNotification, deleteDragonsByColor as deleteDragonsByColorApi, createDragon as createDragonApi } from '../services/dragonWebSocket.js'
import { fetchPersons } from "../services/personWebSocket.js"
import { fetchCaves } from "../services/caveWebSocket.js"
import { Dragon, COLORS, DRAGON_TYPES, DRAGON_CHARACTERS } from '../models.js'

const emit = defineEmits(['switchEntity'])

const dragons = ref([])
const availableCaves = ref([])
const availableKillers = ref([])
const loading = ref(false)
const error = ref('')
const searchQuery = ref('')
const charactersList = ref('')
const deepestCaveSummary = ref('')
const editingDragon = ref(null)
const editData = ref({})
const isEditDragonOpen = ref(false)
const coordinatesData = ref({})
const coordinatesEditingDragon = ref(null)
const isEditCoordinatesOpen = ref(false)
const dragonHeadData = ref({})
const headEditingDragon = ref(null)
const isCreateFormOpen = ref(false)
const isEditDragonHeadOpen = ref(false)
const isCharactersModalOpen = ref(false)
const isDeepestModalOpen = ref(false)
const isDeleteByColorModalOpen = ref(false)
const selectedDeleteColor = ref('')
const colorOptions = Object.values(COLORS)
const dragonTypeOptions = Object.values(DRAGON_TYPES)
const dragonCharacterOptions = Object.values(DRAGON_CHARACTERS)
const newDragonData = ref(createEmptyDragon())
const pageSize = 10
const currentPage = ref(1)
const columnFilters = reactive({
  id: '',
  name: '',
  age: '',
  color: '',
  type: '',
  character: ''
})
const sortKey = ref('')
const sortDirection = ref('asc')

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
    charactersList.value = ''
    deepestCaveSummary.value = ''
    isCharactersModalOpen.value = false
    isDeepestModalOpen.value = false
    isDeleteByColorModalOpen.value = false
    selectedDeleteColor.value = ''
    isEditDragonOpen.value = false
    isEditCoordinatesOpen.value = false
    isEditDragonHeadOpen.value = false
    coordinatesEditingDragon.value = null
    headEditingDragon.value = null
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

const openDeleteByColorModal = () => {
  selectedDeleteColor.value = colorOptions[0] || ''
  isDeleteByColorModalOpen.value = true
}

const closeDeleteByColorModal = () => {
  isDeleteByColorModalOpen.value = false
  selectedDeleteColor.value = ''
}

const confirmDeleteByColor = async () => {
  if (!selectedDeleteColor.value) return
  if (!confirm(`Delete all dragons with color ${selectedDeleteColor.value}?`)) return
  try {
    await deleteDragonsByColorApi(selectedDeleteColor.value)
    closeDeleteByColorModal()
    await loadDragons()
  } catch (err) {
    alert('Failed to delete dragons by color')
    console.error(err)
  }
}

async function createEmptyDragon() {
  const defaultType = dragonTypeOptions[0] || ''
  const defaultCharacter = dragonCharacterOptions[0] || ''
  const coordinates = {
    x: 0,
    y: 0
  }
  const dragonHead = {
    size: 0,
    eyesCount: 0,
    toothCount: 0
  }
  availableCaves.value = await fetchCaves();
  availableKillers.value = await fetchPersons();
  return {
    name: '',
    age: null,
    color: colorOptions[0] || '',
    type: defaultType,
    character: defaultCharacter,
    creationDate: new Date().toISOString().split('T')[0],
    cave: null,
    killer: null,
    coordinates,
    head: dragonHead
  }
}

const openCreateForm = async () => {
  newDragonData.value = await createEmptyDragon()
  isCreateFormOpen.value = true
}

const closeCreateForm = () => {
  isCreateFormOpen.value = false
}

const submitCreateDragon = async () => {
  try {
    const payload = buildDragonPayload(newDragonData.value)
    console.log('сформированный дракон: ', payload)
    await createDragonApi(payload)
    closeCreateForm()
    await loadDragons()
  } catch (err) {
    alert('Failed to create dragon')
    console.error(err)
  }
}

const editDragon = (dragon) => {
  if (!dragon) return

  editingDragon.value = dragon
  editData.value = {
    id: dragon.id ?? null,
    name: dragon.name ?? '',
    creationDate: dragon.creationDate ?? '',
    age: dragon.age ?? null,
    color: dragon.color ?? null,
    type: dragon.type ?? null,
    character: dragon.character ?? null,
    cave: dragon.cave ? { ...dragon.cave } : {id: null},
    killer: dragon.killer ? { ...dragon.killer } : {id: null},
    coordinates: dragon.coordinates,
    head: dragon.head
  }
  isEditDragonOpen.value = true
}

const saveEdit = async () => {
  try {
    const merged = {
      ...editingDragon.value,
      ...editData.value,
      id: editingDragon.value.id
    }
    const payload = buildDragonPayload(merged)
    await updateDragon(payload)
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
  isEditDragonOpen.value = false
}

const coordinatesSummary = (coordinates = {}) => {
  const x = coordinates.x ?? 0
  const y = coordinates.y ?? 0
  return `X:${x}, Y:${y}`
}

const editCoordinates = (dragon) => {
  if (!dragon || !dragon.coordinates) return

  isEditCoordinatesOpen.value = true
  coordinatesEditingDragon.value = dragon
  coordinatesData.value = dragon.coordinates
}

const saveCoordinatesEdit = async () => {
  if (!coordinatesEditingDragon.value) return

  const updated = {
    ...coordinatesEditingDragon.value
  }
  const payload = buildDragonPayload(updated)

  try {
    closeEditCoordinates()
    await updateDragon(payload)
    await loadDragons()
  } catch (err) {
    alert('Failed to update coordinates')
    console.error(err)
  }
}

const closeEditCoordinates = () => {
  coordinatesData.value = {}
  coordinatesEditingDragon.value = null
  isEditCoordinatesOpen.value = false
}

const dragonHeadSummary = (dragonHead) => {
  return `Size:${dragonHead.size}, Eyes:${dragonHead.eyesCount}, Teeth:${dragonHead.toothCount}`
}

const editDragonHead = (dragon) => {
  if (!dragon || !dragon.head) return

  isEditDragonHeadOpen.value = true
  headEditingDragon.value = dragon
  dragonHeadData.value = dragon.head
}

const saveDragonHeadEdit = async () => {
  if (!headEditingDragon.value) return

  const updated = {
    ...headEditingDragon.value,
    head: {
      ...headEditingDragon.value.head,
      ...dragonHeadData.value
    }
  }
  const payload = buildDragonPayload(updated)

  try {
    closeEditDragonHead()
    await updateDragon(payload)
    await loadDragons()
  } catch (err) {
    alert('Failed to update dragon head')
    console.error(err)
  }
}

const closeEditDragonHead = () => {
  dragonHeadData.value = {}
  headEditingDragon.value = null
  isEditDragonHeadOpen.value = false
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

const filteredDragons = computed(() => {
  const query = searchQuery.value.trim().toLowerCase()
  return dragons.value.filter((dragon) => {
    if (query && !(dragon.name || '').toLowerCase().includes(query)) return false

    if (columnFilters.id && String(dragon.id ?? '') !== columnFilters.id.trim()) return false

    if (columnFilters.name && (dragon.name.toLowerCase() || '') !== columnFilters.name.trim().toLowerCase()) return false

    if (columnFilters.age && String(dragon.age) !== columnFilters.age.trim()) return false

    if (columnFilters.color && dragon.color !== columnFilters.color) return false

    if (columnFilters.type && dragon.type !== columnFilters.type) return false

    if (columnFilters.character && dragon.character !== columnFilters.character) return false

    return true
  })
})

const sortedDragons = computed(() => {
  const data = [...filteredDragons.value]
  if (!sortKey.value) return data

  const multiplier = sortDirection.value === 'asc' ? 1 : -1
  const key = sortKey.value

  return data.sort((a, b) => {
    const aVal = getDragonSortValue(a, key)
    const bVal = getDragonSortValue(b, key)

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
  const total = Math.ceil(filteredDragons.value.length / pageSize)
  return total > 0 ? total : 1
})

const paginatedDragons = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return sortedDragons.value.slice(start, start + pageSize)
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

watch(filteredDragons, () => {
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

const setSort = (key) => {
  if (sortKey.value === key) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortKey.value = key
    sortDirection.value = 'asc'
  }
}

const getDragonSortValue = (dragon, key) => {
  switch (key) {
    case 'id':
      return dragon.id ?? 0
    case 'name':
      return (dragon.name || '').toLowerCase()
    case 'age':
      return dragon.age ?? 0
    case 'color':
      return dragon.color || ''
    case 'type':
      return dragon.type || ''
    case 'character':
      return dragon.character || ''
    default:
      return ''
  }
}

const getDragonCaveDepth = (dragon) => {
  if (!dragon) return null
  if (typeof dragon.caveDepth === 'number') return dragon.caveDepth
  if (dragon.cave && typeof dragon.cave.depth === 'number') return dragon.cave.depth
  if (typeof dragon.cave_depth === 'number') return dragon.cave_depth
  return null
}

const collectUniqueCharacters = () => {
  const characters = new Set()
  dragons.value.forEach((dragon) => {
    const character = dragon.character
    if (character) {
      characters.add(character)
    }
  })
  return Array.from(characters)
}

const openCharactersModal = () => {
  const characters = collectUniqueCharacters()
  charactersList.value = characters.length > 0
    ? characters.join(', ')
    : 'No character data available'
  isCharactersModalOpen.value = true
}

const closeCharactersModal = () => {
  isCharactersModalOpen.value = false
}

const findDeepestCaveDragon = () => {
  let deepest = null
  dragons.value.forEach((dragon) => {
    const depth = getDragonCaveDepth(dragon)
    if (typeof depth === 'number') {
      if (!deepest || depth > deepest.depth) {
        deepest = { dragon, depth }
      }
    }
  })
  return deepest
}

const openDeepestModal = () => {
  const deepest = findDeepestCaveDragon()
  if (!deepest) {
    deepestCaveSummary.value = 'No depth data available'
  } else {
    const { dragon, depth } = deepest
    const name = dragon.name || `ID ${dragon.id}`
    deepestCaveSummary.value = `${name} (depth: ${depth})`
  }
  isDeepestModalOpen.value = true
}

const closeDeepestModal = () => {
  isDeepestModalOpen.value = false
}

const buildDragonPayload = (source = {}) => {
  const payload = {}

  if (source.id !== undefined) payload.id = source.id
  payload.name = source.name
  payload.creationDate = source.creationDate
  payload.coordinates = source.coordinates
  payload.cave = source.cave
  payload.killer = source.killer
  payload.age = source.age
  payload.color = source.color
  payload.type = source.type
  payload.character = source.character
  payload.head = source.head

  return payload
}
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
  justify-content: flex-end;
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
  width: fit-content;
}

.secondary-btn:hover {
  background-color: #5a6268;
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

.filters-row input,
.filters-row select {
  width: 100%;
  box-sizing: border-box;
  padding: 0.25rem;
  font-size: 0.85rem;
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

.danger-btn {
  padding: 5px 10px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  background-color: #dc3545;
  color: white;
}

.fieldset-group {
  border: 1px solid #ccc;
  border-radius: 6px;
  padding: 0.75rem;
  display: grid;
  gap: 0.5rem;
  margin: 0.5rem 0;
}

.fieldset-group legend {
  padding: 0 0.25rem;
  font-weight: bold;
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
  max-height: 90vh;
  overflow-y: auto;
}

.modal-body {
  max-height: calc(90vh - 4rem);
  overflow-y: auto;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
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
