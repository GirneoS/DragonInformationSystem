<template>
  <div class="ops-container">
    <section class="ops-section">
      <h3>Delete by Color</h3>
      <div class="inline-group">
        <select v-model="selectedColor">
          <option disabled value="">Select color</option>
          <option v-for="color in colorOptions" :key="color" :value="color">{{ color }}</option>
        </select>
        <button class="danger-btn" :disabled="!selectedColor" @click="handleDeleteByColor">Delete</button>
      </div>
    </section>

    <section class="ops-section">
      <h3>Search by substring in Name</h3>
      <input v-model="searchQuery" type="text" placeholder="Enter name substring" />
      <button class="secondary-btn" @click="openSearchModal">Search</button>
    </section>

    <section class="ops-section">
      <h3>Deepest Cave Dragon</h3>
      <button class="secondary-btn" @click="revealDeepest">Find</button>
      <p class="info-text" v-if="deepestResult">{{ deepestResult }}</p>
    </section>

    <section class="ops-section">
      <h3>Unique Characters</h3>
      <button class="secondary-btn" @click="revealCharacters">Show</button>
      <p class="info-text" v-if="uniqueCharactersDisplay">{{ uniqueCharactersDisplay }}</p>
    </section>

    <section class="ops-section">
      <h3>Create Killers Team</h3>
      <button class="secondary-btn" @click="openKillersForm">Open form</button>
      <p class="error" v-if="killersFormError">{{ killersFormError }}</p>
    </section>

    <!-- Search Results Modal -->
    <div v-if="isSearchModalOpen" class="modal" @click="closeSearchModal">
      <div class="modal-content" @click.stop>
        <h3>Search Results</h3>
        <ul class="result-list">
          <li v-for="dragon in filteredDragons" :key="dragon.id">
            {{ dragon.id }} — {{ dragon.name }}
          </li>
          <li v-if="!filteredDragons.length">No dragons match.</li>
        </ul>
        <div class="inline-group">
          <button type="button" class="primary-btn" @click="closeSearchModal">Close</button>
        </div>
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
            class="team-member"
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

            <label>Existing Location:</label>
            <select v-model="member.selectedLocationId">
              <option value="">- None -</option>
              <option
                v-for="loc in locationOptions"
                :key="loc.id || `${loc.x}-${loc.y}-${loc.z}`"
                :value="loc.id"
              >
                {{ loc.id ? `ID ${loc.id}` : 'No id' }} — ({{ loc.x ?? '-' }}, {{ loc.y ?? '-' }}, {{ loc.z ?? '-' }})
              </option>
            </select>

            <fieldset class="location-fieldset">
              <legend>Location</legend>
              <label>X:</label>
              <input v-model="member.location.x" type="number" step="0.01" :disabled="!!member.selectedLocationId" />
              <label>Y:</label>
              <input v-model="member.location.y" type="number" step="0.01" :disabled="!!member.selectedLocationId" />
              <label>Z:</label>
              <input v-model="member.location.z" type="number" step="0.01" :disabled="!!member.selectedLocationId" />
            </fieldset>

            <button
              type="button"
              class="delete-btn outline"
              @click="removeMember(index)"
              v-if="killersTeamMembers.length > 1"
            >
              Remove Member
            </button>
          </div>
        </div>

        <button type="button" class="secondary-btn" @click="addMember">
          Add Member
        </button>

        <p v-if="killersFormError" class="error">{{ killersFormError }}</p>

        <div class="inline-group">
          <button type="button" @click="submitKillers" class="primary-btn">
            Submit Team
          </button>
          <button type="button" @click="closeKillersForm" class="secondary-btn">
            Cancel
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { 
  computed, 
  onMounted, 
  ref 
} from 'vue'
import { 
  fetchDragons, 
  onWebSocketNotification, 
  offWebSocketNotification, 
  deleteDragonsByColor 
} from '../services/dragonWebSocket.js'
import { 
  createKillersTeam, 
  fetchLocations 
} from '../services/personWebSocket.js'
import { 
  COLORS, 
  NATIONALITIES, 
  locationStore, 
  Location 
} from '../models.js'

const colorOptions = Object.values(COLORS)
const nationalityOptions = Object.values(NATIONALITIES)

function createEmptyMember() {
  return {
    name: '',
    eyeColor: colorOptions[0] || null,
    hairColor: colorOptions[0] || null,
    birthday: '',
    height: null,
    nationality: nationalityOptions[0] || null,
    selectedLocationId: '',
    location: {
      x: '',
      y: '',
      z: ''
    }
  }
}

const locationOptions = computed(() => locationStore)

const dragons = ref([])
const loading = ref(false)
const error = ref('')
const searchQuery = ref('')
const isSearchModalOpen = ref(false)
const selectedColor = ref('')
const deepestResult = ref('')
const charactersList = ref('')
const killersTeamMembers = ref([createEmptyMember()])
const killersFormError = ref('')
const isKillersFormOpen = ref(false)

const filteredDragons = computed(() => {
  const query = searchQuery.value.trim().toLowerCase()
  if (!query) return dragons.value
  return dragons.value.filter((dragon) => (dragon.name || '').toLowerCase().includes(query))
})

const uniqueCharactersDisplay = computed(() => charactersList.value)

const loadDragons = async () => {
  loading.value = true
  error.value = ''
  try {
    const data = await fetchDragons()
    dragons.value = data
  } catch (err) {
    error.value = 'Failed to load dragons'
    console.error(err)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadDragons()
  try {
    const locations = await fetchLocations()
    if (Array.isArray(locations)) {
      locations.forEach((loc) => {
        const normalized = new Location(loc)
        const exists = locationStore.some(
          (stored) =>
            (stored.id && normalized.id && stored.id === normalized.id) ||
            (!stored.id && !normalized.id && stored.x === normalized.x && stored.y === normalized.y && stored.z === normalized.z)
        )
        if (!exists) {
          locationStore.push(normalized)
        }
      })
    }
  } catch (err) {
    console.error('Failed to load locations', err)
  }
})

const handleNotification = async () => {
  await loadDragons();
}

const handleDeleteByColor = async () => {
  if (!selectedColor.value) return
  if (!confirm(`Delete all dragons with color ${selectedColor.value}?`)) return
  try {
    await deleteDragonsByColor(selectedColor.value)
    await loadDragons()
  } catch (err) {
    alert('Failed to delete dragons')
    console.error(err)
  }
}

const revealDeepest = () => {
  let deepest = null
  dragons.value.forEach((dragon) => {
    const depth = dragon.cave?.depth ?? dragon.cave_depth
    if (typeof depth === 'number') {
      if (!deepest || depth > deepest.depth) deepest = { dragon, depth }
    }
  })
  deepestResult.value = deepest
    ? `${deepest.dragon.name || `ID ${deepest.dragon.id}`} (depth: ${deepest.depth})`
    : 'No depth data available'
}

const revealCharacters = () => {
  const set = new Set()
  dragons.value.forEach((d) => d.character && set.add(d.character))
  charactersList.value = set.size ? Array.from(set).join(', ') : 'No character data available'
}

const openKillersForm = () => {
  killersFormError.value = ''
  if (!killersTeamMembers.value.length) {
    killersTeamMembers.value = [createEmptyMember()]
  }
  isKillersFormOpen.value = true
}

const closeKillersForm = () => {
  isKillersFormOpen.value = false
  killersTeamMembers.value = [createEmptyMember()]
}

const openSearchModal = () => {
  isSearchModalOpen.value = true
}

const closeSearchModal = () => {
  isSearchModalOpen.value = false
}

const addMember = () => {
  killersTeamMembers.value.push(createEmptyMember())
}

const removeMember = (index) => {
  killersTeamMembers.value.splice(index, 1)
}

const formatLocation = (location = {}) => {
  const hasValue = ['x', 'y', 'z'].some((key) => {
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

const submitKillers = async () => {
  killersFormError.value = ''
  try {
    const payload = killersTeamMembers.value.map((member) => {
      if (!member.name.trim()) {
        throw new Error('У каждого члена команды должно быть введено имя!')
      }
      if (member.eyeColor === null || member.eyeColor === undefined || member.eyeColor === '') {
        throw new Error('Eye color не может быть пустым для члена команды.')
      }

      let locationPayload = null
      if (member.selectedLocationId) {
        locationPayload = { id: member.selectedLocationId }
      } else {
        locationPayload = formatLocation(member.location)
      }

      return {
        name: member.name.trim(),
        eyeColor: member.eyeColor || null,
        hairColor: member.hairColor || null,
        birthday: member.birthday || null,
        height: member.height !== null && member.height !== '' ? Number(member.height) : null,
        nationality: member.nationality || null,
        location: locationPayload
      }
    })

    await createKillersTeam(payload)
    alert('Killers team created successfully')
    closeKillersForm()
  } catch (err) {
    killersFormError.value = err.message || 'Failed to create killers team.'
    console.error(err)
  }
}
</script>

<style src="./DragonOperations.css" scoped></style>
