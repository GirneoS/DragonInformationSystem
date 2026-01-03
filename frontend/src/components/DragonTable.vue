<template>
  <div class="table-container">
    <div class="table-actions">
      <div class="search-group">
      </div>
      <div class="actions-group">
        <button class="primary-btn" @click="openCreateForm">
          Create
        </button>
        <button class="secondary-btn" @click="openUploadModal">
          Upload Dragons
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
          <th>Coordinates</th>
          <th>Creation Date</th>
          <th>Cave</th>
          <th>Killer</th>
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
          <th>Head</th>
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
          <td>{{ coordinatesSummary(dragon.coordinates) }}</td>
          <td>{{ dragon.creationDate }}</td>
          <td>{{ dragon.cave?.depth || '—' }}</td>
          <td>{{ killerSummary(dragon.killer) }}</td>
          <td>{{ dragon.age }}</td>
          <td>{{ dragon.color }}</td>
          <td>{{ dragon.type }}</td>
          <td>{{ dragon.character }}</td>
          <td>{{ dragonHeadSummary(dragon.head) }}</td>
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
          <input v-model="editData.age" type="number" min="0" required/>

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

          <fieldset class="fieldset-group">
            <legend>Cave</legend>
            <label>Use existing cave:</label>
            <select v-model="editSelectedCaveId" @change="handleEditCaveChange">
              <option value="">Select cave</option>
              <option v-for="cave in availableCaves" :key="cave.id" :value="cave.id">
                {{ cave?.id || '-' }} - depth {{ cave?.depth || '-' }}
              </option>
            </select>
            <label>Depth:</label>
            <input v-model.number="editCaveDepth" type="number" step="0.01" />
          </fieldset>

          <label>Killer:</label>
          <select v-model="editData.killer.id">
            <option value="">Select killer</option>
            <option v-for="killer in availableKillers" :key="killer.id" :value="killer.id">
              {{ killer?.id || '-' }} - name {{ killer?.name || '-' }}
            </option>
          </select>

          <fieldset class="fieldset-group">
            <legend>Coordinates</legend>
            <label>Use existing coordinates:</label>
            <select v-model="selectedEditCoordinates">
              <option :value="null">Keep current / new</option>
              <option
                v-for="coord in availableCoordinates"
                :key="coord.id ?? `coord-${coord.x}-${coord.y}`"
                :value="coord"
              >
                {{ coord.id ? `ID ${coord.id}` : 'No id' }} — {{ coordinatesSummary(coord) }}
              </option>
            </select>
            <label>X Coordinate:</label>
            <input v-model.number="editData.coordinates.x" type="number" step="0.01" />
            <label>Y Coordinate:</label>
            <input v-model.number="editData.coordinates.y" type="number" step="0.01" max="399" />
          </fieldset>

          <fieldset class="fieldset-group">
            <legend>Dragon Head</legend>
            <label>Use existing head:</label>
            <select v-model="selectedEditHead">
              <option :value="null">Keep current / new</option>
              <option
                v-for="head in availableHeads"
                :key="head.id ?? `head-${head.size}-${head.eyesCount}-${head.toothCount}`"
                :value="head"
              >
                {{ head.id ? `ID ${head.id}` : 'No id' }} — {{ dragonHeadSummary(head) }}
              </option>
            </select>
            <label>Head Size:</label>
            <input v-model.number="editData.head.size" type="number" step="0.01" min="0" />
            <label>Eyes Count:</label>
            <input v-model.number="editData.head.eyesCount" type="number" step="0.01" min="0" />
            <label>Tooth Count:</label>
            <input v-model.number="editData.head.toothCount" type="number" step="0.01" min="0" />
          </fieldset>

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
            <input v-model.number="newDragonData.age" required type="number" min="0" />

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

            <fieldset class="fieldset-group">
              <legend>Cave</legend>
              <label>Use existing cave:</label>
              <select v-model="selectedExistingCave">
                <option :value="null">New cave</option>
                <option v-for="cave in availableCaves" :key="cave.id" :value="cave">
                  ID {{ cave.id }} — depth {{ cave.depth }}
                </option>
              </select>

              <label>Depth (for new cave):</label>
              <input
                v-model.number="newCaveData.depth"
                type="number"
                step="0.01"
                :disabled="!!selectedExistingCave"
              />
            </fieldset>

            <label>Killer:</label>
            <select v-model="newDragonData.killer">
              <option value="">Select killer</option>
              <option v-for="killer in availableKillers" :key="killer.id" :value="killer.id">
                {{ killer.id }} - name {{ killer.name }}
              </option>
            </select>

            <fieldset class="fieldset-group">
              <legend>Coordinates</legend>
              <label>Use existing coordinates:</label>
              <select v-model="selectedExistingCoordinates">
                <option :value="null">New coordinates</option>
                <option
                  v-for="coord in availableCoordinates"
                  :key="coord.id ?? `coord-${coord.x}-${coord.y}`"
                  :value="coord"
                >
                  {{ coord.id ? `ID ${coord.id}` : 'No id' }} — {{ coordinatesSummary(coord) }}
                </option>
              </select>

              <label>X Coordinate:</label>
              <input
                v-model.number="newDragonData.coordinates.x"
                type="number"
                step="0.01"
                :disabled="!!selectedExistingCoordinates"
              />
              <label>Y Coordinate:</label>
              <input
                v-model.number="newDragonData.coordinates.y"
                type="number"
                step="0.01"
                max="399"
                :disabled="!!selectedExistingCoordinates"
              />
            </fieldset>

            <fieldset class="fieldset-group">
              <legend>Dragon Head</legend>
              <label>Use existing head:</label>
              <select v-model="selectedExistingHead">
                <option :value="null">New head</option>
                <option
                  v-for="head in availableHeads"
                  :key="head.id ?? `head-${head.size}-${head.eyesCount}-${head.toothCount}`"
                  :value="head"
                >
                  {{ head.id ? `ID ${head.id}` : 'No id' }} — {{ dragonHeadSummary(head) }}
                </option>
              </select>

              <label>Head Size:</label>
              <input
                v-model.number="newDragonData.head.size"
                type="number"
                step="0.01"
                min="0"
                :disabled="!!selectedExistingHead"
              />
              <label>Eyes Count:</label>
              <input
                v-model.number="newDragonData.head.eyesCount"
                type="number"
                step="0.01"
                min="0"
                :disabled="!!selectedExistingHead"
              />
              <label>Tooth Count:</label>
              <input
                v-model.number="newDragonData.head.toothCount"
                type="number"
                step="0.01"
                min="0"
                :disabled="!!selectedExistingHead"
              />
            </fieldset>

            <button type="submit" class="primary-btn">Create</button>
            <button type="button" @click="closeCreateForm">Cancel</button>
          </form>
        </div>
      </div>
    </div>

    <!-- Upload Dragons Modal -->
    <div v-if="isUploadModalOpen" class="modal" @click="closeUploadModal">
      <div class="modal-content" @click.stop>
        <h3>Upload Dragons</h3>
        <form @submit.prevent="submitUpload">
          <label>Username:</label>
          <input v-model="uploadUsername" type="text" placeholder="Enter username" />

          <label>JSON File:</label>
          <input type="file" accept=".json,application/json" @change="handleUploadFileChange" />

          <p v-if="uploadError" class="form-error">{{ uploadError }}</p>

          <button type="submit" class="primary-btn">Upload</button>
          <button type="button" @click="closeUploadModal">Cancel</button>
        </form>
      </div>
    </div>

  </div>
</template>

<script setup>
import { 
  computed,
  reactive,
  ref,
  watch,
  onMounted,
  onUnmounted,
  defineEmits
} from 'vue'
import {
  fetchCoordinates,
  fetchHeads,
  fetchCaves,
  fetchDragons,
  deleteDragon as deleteDragonApi,
  updateDragon,
  onWebSocketNotification,
  offWebSocketNotification,
  deleteDragonsByColor as deleteDragonsByColorApi,
  createDragon as createDragonApi,
  uploadDragons as uploadDragonsApi
} from '../services/dragonWebSocket.js'
import { fetchPersons } from "../services/personWebSocket.js"
import { 
  Dragon,
  COLORS,
  DRAGON_TYPES,
  DRAGON_CHARACTERS,
  Coordinates,
  DragonHead,
  DragonCave
} from '../models.js'

const emit = defineEmits(['switchEntity'])

const dragons = ref([])
const availableCaves = ref([])
const availableKillers = ref([])
const availableCoordinates = ref([])
const availableHeads = ref([])
const loading = ref(false)
const error = ref('')
const searchQuery = ref('')
const editingDragon = ref(null)
const editData = ref({})
const isEditDragonOpen = ref(false)
const isCreateFormOpen = ref(false)
const isUploadModalOpen = ref(false)
const uploadError = ref('')
const uploadFile = ref(null)
const uploadUsername = ref('')
const colorOptions = Object.values(COLORS)
const dragonTypeOptions = Object.values(DRAGON_TYPES)
const dragonCharacterOptions = Object.values(DRAGON_CHARACTERS)
const newDragonData = ref(createEmptyDragon())
const pageSize = 5
const currentPage = ref(1)
const selectedExistingCave = ref(null)
const newCaveData = ref({ depth: null })
const selectedEditCoordinates = ref(null)
const selectedEditHead = ref(null)
const editSelectedCaveId = ref('')
const editCaveDepth = ref(null)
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
const selectedExistingCoordinates = ref(null)
const selectedExistingHead = ref(null)

const handleWebSocketNotification = async (notification) => {
  await loadDragons()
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
    dragons.value = response.map(dragon => new Dragon(dragon))
    isEditDragonOpen.value = false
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

async function createEmptyDragon() {
  const defaultType = dragonTypeOptions[0] || ''
  const defaultCharacter = dragonCharacterOptions[0] || ''
  const coordinates = new Coordinates({ x: 0, y: 0 })
  const dragonHead = new DragonHead({ size: 0, eyesCount: 0, toothCount: 0 })
  availableCaves.value = await fetchCaves()
  availableKillers.value = await fetchPersons()
  availableCoordinates.value = await fetchCoordinates()
  availableHeads.value = await fetchHeads()
  selectedExistingCoordinates.value = null
  selectedExistingHead.value = null
  selectedExistingCave.value = null
  newCaveData.value = { depth: null }
  return {
    name: '',
    age: null,
    color: colorOptions[0] || '',
    type: defaultType,
    character: defaultCharacter,
    creationDate: new Date().toISOString().split('T')[0],
    cave: new DragonCave({ depth: null }),
    killer: null,
    coordinates,
    head: dragonHead
  }
}

const loadReferenceData = async () => {
  availableCaves.value = await fetchCaves()
  availableKillers.value = await fetchPersons()
  availableCoordinates.value = await fetchCoordinates()
  availableHeads.value = await fetchHeads()
}

const openCreateForm = async () => {
  await loadReferenceData()
  newDragonData.value = await createEmptyDragon()
  isCreateFormOpen.value = true
}

const closeCreateForm = () => {
  isCreateFormOpen.value = false
}

const openUploadModal = () => {
  uploadError.value = ''
  uploadFile.value = null
  uploadUsername.value = ''
  isUploadModalOpen.value = true
}

const closeUploadModal = () => {
  isUploadModalOpen.value = false
  uploadError.value = ''
  uploadFile.value = null
  uploadUsername.value = ''
}

const handleUploadFileChange = (event) => {
  const [file] = event.target.files || []
  uploadFile.value = file || null
}

const submitUpload = async () => {
  const formData = new FormData();
}

const submitCreateDragon = async () => {
  try {
    const payload = buildDragonPayload(newDragonData.value, { useSelection: true })
    console.log(`Создаваемый дракон: ${payload}`)
    await createDragonApi(payload)
    closeCreateForm()
    await loadDragons()
  } catch (err) {
    alert('Failed to create dragon')
    console.error(err)
  }
}

const editDragon = async (dragon) => {
  if (!dragon) return

  await loadReferenceData()

  editingDragon.value = dragon
  editData.value = {
    id: dragon.id ?? null,
    name: dragon.name ?? '',
    creationDate: dragon.creationDate ?? '',
    age: dragon.age ?? null,
    color: dragon.color ?? null,
    type: dragon.type ?? null,
    character: dragon.character ?? null,
    cave: dragon.cave ? { ...dragon.cave } : { id: null, depth: null },
    killer: dragon.killer ? { ...dragon.killer } : { id: null },
    coordinates: { ...(dragon.coordinates || {}) },
    head: { ...(dragon.head || {}) }
  }
  selectedEditCoordinates.value = dragon.coordinates || null
  selectedEditHead.value = dragon.head || null
  editSelectedCaveId.value = dragon.cave?.id ?? ''
  editCaveDepth.value = dragon.cave?.depth ?? null
  handleEditCaveChange()
  isEditDragonOpen.value = true
}

const saveEdit = async () => {
  try {
    const merged = {
      ...editingDragon.value,
      ...editData.value,
      id: editingDragon.value.id
    }
    const payload = buildDragonPayload(merged, { useEditSelections: true })
    console.log(payload)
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

const killerSummary = (killer) => {
  if (!killer) return "-"
  if (!killer.location){
    return `${killer.name}\nEye color:${killer.eyeColor}`
  }
  return `${killer.name}\nX:${killer.location.x}, Y:${killer.location.y}, Z:${killer.location.z}`
}

const coordinatesSummary = (coordinates = {}) => {
  const x = coordinates.x ?? 0
  const y = coordinates.y ?? 0
  return `X:${x}, Y:${y}`
}

const dragonHeadSummary = (dragonHead) => {
  return `Size:${dragonHead.size}, Eyes:${dragonHead.eyesCount}, Teeth:${dragonHead.toothCount}`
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

watch(selectedExistingCoordinates, (coord) => {
  if (coord) {
    newDragonData.value.coordinates = new Coordinates(coord)
  }
})

watch(selectedExistingHead, (head) => {
  if (head) {
    newDragonData.value.head = new DragonHead(head)
  }
})

watch(selectedExistingCave, (cave) => {
  if (cave) {
    newCaveData.value = { depth: cave.depth ?? null }
  } else {
    newCaveData.value = { depth: null }
  }
})

const handleEditCaveChange = () => {
  const cave = availableCaves.value.find((c) => String(c.id) === String(editSelectedCaveId.value))
  editData.value.cave = cave ? { id: cave.id, depth: cave.depth } : { id: null, depth: null }
  editCaveDepth.value = cave?.depth ?? null
}

const normalizeUploadDragon = (dragon, index) => {
  if (!dragon || typeof dragon !== 'object') {
    throw new Error(`Dragon #${index + 1} is not a valid object.`)
  }

  const normalized = { ...dragon }

  if (normalized.color === '') normalized.color = null
  if (normalized.type === '') normalized.type = null

  if (normalized.coordinates?.id === '') normalized.coordinates.id = null
  if (normalized.head?.id === '') normalized.head.id = null
  if (normalized.cave?.id === '') normalized.cave.id = null
  if (normalized.killer?.id === '') normalized.killer.id = null

  return normalized
}

const validateUploadDragon = (dragon, index) => {
  const errors = []
  const label = `Dragon #${index + 1}`

  if (!dragon.name || String(dragon.name).trim() === '') {
    errors.push(`${label}: name is required`)
  }

  if (!dragon.creationDate) {
    errors.push(`${label}: creationDate is required`)
  }

  if (dragon.age === undefined || dragon.age === null || Number(dragon.age) <= 0) {
    errors.push(`${label}: age must be greater than 0`)
  }

  if (!dragon.character) {
    errors.push(`${label}: character is required`)
  }

  if (!dragon.coordinates) {
    errors.push(`${label}: coordinates are required`)
  } else if (!dragon.coordinates.id) {
    if (dragon.coordinates.x === undefined || dragon.coordinates.x === null) {
      errors.push(`${label}: coordinates.x is required`)
    }
    if (dragon.coordinates.y === undefined || dragon.coordinates.y === null) {
      errors.push(`${label}: coordinates.y is required`)
    }
  }

  if (!dragon.head) {
    errors.push(`${label}: head is required`)
  } else if (!dragon.head.id) {
    if (dragon.head.size === undefined || dragon.head.size === null) {
      errors.push(`${label}: head.size is required`)
    }
    if (dragon.head.eyesCount === undefined || dragon.head.eyesCount === null) {
      errors.push(`${label}: head.eyesCount is required`)
    }
    if (dragon.head.toothCount === undefined || dragon.head.toothCount === null) {
      errors.push(`${label}: head.toothCount is required`)
    }
  }

  if (dragon.cave && !dragon.cave.id && (dragon.cave.depth === undefined || dragon.cave.depth === null)) {
    errors.push(`${label}: cave.depth is required when cave.id is not provided`)
  }

  return errors.length ? errors.join(', ') : ''
}

const getEditCoordinatesPayload = (coordChoice, source) => {
  const base = {
    x: source.coordinates?.x ?? null,
    y: source.coordinates?.y ?? null
  }
  if (coordChoice && coordChoice.id != null) {
    return { id: coordChoice.id, ...base }
  }
  return base
}

const getEditHeadPayload = (headChoice, source) => {
  const base = {
    size: source.head?.size ?? null,
    eyesCount: source.head?.eyesCount ?? null,
    toothCount: source.head?.toothCount ?? null
  }
  if (headChoice && headChoice.id != null) {
    return { id: headChoice.id, ...base }
  }
  return base
}

watch(selectedEditCoordinates, (coord) => {
  if (coord) {
    editData.value.coordinates = new Coordinates(coord)
  }
})

watch(selectedEditHead, (head) => {
  if (head) {
    editData.value.head = new DragonHead(head)
  }
})

const toKillerPayload = (killer) => {
  if (killer === undefined || killer === null) return null
  const id = typeof killer === 'object' ? killer.id : killer
  if (id === undefined || id === null) return null
  return {
    id,
    name: null,
    eyeColor: null,
    hairColor: null,
    location: null,
    birthday: null,
    height: null,
    nationality: null
  }
}

const buildDragonPayload = (source = {}, { useSelection = false, useEditSelections = false } = {}) => {
  const payload = {}

  if (source.id !== undefined) payload.id = source.id
  payload.name = source.name
  payload.creationDate = source.creationDate
  payload.age = source.age
  payload.color = source.color
  payload.type = source.type
  payload.character = source.character

  if (useSelection || useEditSelections) {
    const coordChoice = useEditSelections ? selectedEditCoordinates.value : selectedExistingCoordinates.value
    const headChoice = useEditSelections ? selectedEditHead.value : selectedExistingHead.value
    const caveChoice = useEditSelections
      ? (editSelectedCaveId.value !== '' ? editSelectedCaveId.value : source.cave?.id)
      : selectedExistingCave.value?.id

    if (useEditSelections) {
      payload.coordinates = getEditCoordinatesPayload(coordChoice, source)
      payload.head = getEditHeadPayload(headChoice, source)
    } else {
      payload.coordinates = coordChoice && coordChoice.id != null
        ? { id: coordChoice.id, x: source.coordinates?.x ?? null, y: source.coordinates?.y ?? null }
        : {
            x: source.coordinates?.x ?? null,
            y: source.coordinates?.y ?? null
          }

      payload.head = headChoice && headChoice.id != null
        ? { id: headChoice.id, size: source.head?.size ?? null, eyesCount: source.head?.eyesCount ?? null, toothCount: source.head?.toothCount ?? null }
        : {
            size: source.head?.size ?? null,
            eyesCount: source.head?.eyesCount ?? null,
            toothCount: source.head?.toothCount ?? null
          }
    }

    if (useEditSelections) {
      payload.cave = caveChoice
        ? { id: caveChoice, depth: editCaveDepth.value ?? source.cave?.depth ?? null }
        : { id: null, depth: editCaveDepth.value ?? source.cave?.depth ?? null }
    } else {
      payload.cave = selectedExistingCave.value && selectedExistingCave.value.id != null
        ? { id: selectedExistingCave.value.id }
        : {
            depth: newCaveData.value?.depth ?? source.cave?.depth ?? null
          }
    }

    payload.killer = toKillerPayload(source.killer)
  } else {
    payload.coordinates = source.coordinates
    payload.cave = source.cave
    payload.killer = toKillerPayload(source.killer)
    payload.head = source.head
  }

  return payload
}
</script>

<style src="./DragonTable.css" scoped></style>
