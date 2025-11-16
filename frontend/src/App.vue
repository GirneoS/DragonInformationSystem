<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import DragonTable from './components/DragonTable.vue'
import PersonTable from './components/PersonTable.vue'
import CaveTable from './components/CaveTable.vue'
import { connectWebSocket, disconnectWebSocket } from './services/dragonWebSocket.js'
import { connectPersonWebSocket, disconnectPersonWebSocket } from './services/personWebSocket.js'
import { connectCaveWebSocket, disconnectCaveWebSocket } from './services/caveWebSocket.js'

const currentEntity = ref('dragon')
const entities = [
  { value: 'dragon', label: 'Dragons' },
  { value: 'person', label: 'Persons' },
  { value: 'cave', label: 'Dragon Caves' }
]

const switchEntity = (entity) => {
  currentEntity.value = entity
}

onMounted(async () => {
try {
  await Promise.all([
    connectWebSocket(),
    connectPersonWebSocket(),
    connectCaveWebSocket()
  ])

  console.log('All WebSocket connections established')
} catch (error) {
  console.error('Failed to connect to WebSockets:', error)
}
})

onUnmounted(() => {
  disconnectWebSocket()
  disconnectPersonWebSocket()
  disconnectCaveWebSocket()
  console.log('WebSocket connections closed')
})
</script>

<template>
  <div id="app">
    <header>
      <h1>Dragon Information System</h1>
      <div class="entity-selector">
        <label>Select Entity:</label>
        <select v-model="currentEntity" @change="switchEntity(currentEntity)">
          <option v-for="entity in entities" :key="entity.value" :value="entity.value">
            {{ entity.label }}
          </option>
        </select>
      </div>
    </header>
    <main>
      <DragonTable v-if="currentEntity === 'dragon'" @switch-entity="switchEntity" />
      <PersonTable v-else-if="currentEntity === 'person'" />
      <CaveTable v-else-if="currentEntity === 'cave'" />
    </main>
  </div>
</template>

<style scoped>
  #app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  margin: 0;
  padding: 0;
  }

  header {
  background-color: #f8f9fa;
  padding: 1rem;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  }

  h1 {
  margin: 0;
  font-size: 1.5rem;
  }

  .entity-selector {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  }

  select {
  padding: 0.5rem;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
  }

  main {
  padding: 1rem;
  }
</style>
