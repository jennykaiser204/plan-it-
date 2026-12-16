<script setup>
import { computed } from 'vue'
import { zeitAlsText } from '../utils/kalender.js'

const props = defineProps({
  events: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  loadFailed: { type: Boolean, default: false },
})
const emit = defineEmits(['erneut-laden', 'auswaehlen'])
const sortierteEreignisse = computed(() => [...props.events].sort((a, b) =>
  (a.start || a.deadline || '').localeCompare(b.start || b.deadline || ''),
))
</script>

<template>
  <section>
    <h2>Veranstaltungen</h2>
    <p v-if="loading" role="status">Ereignisse werden geladen …</p>
    <div v-else-if="loadFailed" role="alert">
      <p>Die Veranstaltungsliste konnte nicht geladen werden.</p>
      <button @click="emit('erneut-laden')">Erneut versuchen</button>
    </div>
    <p v-else-if="events.length === 0">Keine Veranstaltungen vorhanden.</p>
    <ul v-else>
      <li v-for="event in sortierteEreignisse" :key="event.id">
        <button class="eintrag" @click="emit('auswaehlen', event)">
          <strong>{{ event.title }}</strong>
          <span>{{ event.module }}</span>
          <span>{{ event.deadline ? 'Abgabe bis ' : '' }}{{ zeitAlsText(event.start || event.deadline) }}</span>
          <span v-if="event.room">Raum {{ event.room }}</span>
        </button>
      </li>
    </ul>
  </section>
</template>

<style scoped>
ul { display: grid; gap: 1rem; padding: 0; list-style: none; }
.eintrag {
  display: grid;
  gap: 0.4rem;
  width: 100%;
  padding: 1rem;
  border: 1px solid #dcb4c2;
  border-radius: 8px;
  background: rgb(255 255 255 / 45%);
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
}
.eintrag:hover { background: white; }
span { font-size: 0.9rem; }
</style>
