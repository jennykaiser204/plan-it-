<script setup>
import { onMounted, ref } from 'vue'

const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/+$/, '')
const events = ref([])
const loading = ref(true)
const loadFailed = ref(false)

onMounted(async () => {
  try {
    const response = await fetch(`${apiBaseUrl}/api/v1/events`)
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`)
    }

    const data = await response.json()
    if (!Array.isArray(data)) {
      throw new Error('Das Backend hat keine Veranstaltungsliste zurückgegeben.')
    }

    events.value = data
  } catch {
    loadFailed.value = true
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <section>
    <h2>Meine Veranstaltungen</h2>

    <p v-if="loading" role="status">Veranstaltungen werden geladen …</p>
    <p v-else-if="loadFailed" role="alert">Veranstaltungen konnten nicht geladen werden.</p>
    <p v-else-if="events.length === 0">Keine Veranstaltungen vorhanden.</p>
    <ul v-else>
      <li v-for="(event, index) in events" :key="event.id ?? `event-${index}`">
        <h3>{{ event.title }}</h3>
        <p>Modul: {{ event.module }}</p>
        <p v-if="event.room">Raum: {{ event.room }}</p>
      </li>
    </ul>
  </section>
</template>

<style scoped>
ul {
  display: grid;
  gap: 1rem;
  padding: 0;
  list-style: none;
}

li {
  padding: 1rem;
  border: 1px solid #ddd;
  border-radius: 8px;
}
</style>
