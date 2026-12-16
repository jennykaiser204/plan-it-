<script setup>
import { computed } from 'vue'
import { datumAlsText, zeitAlsText } from '../utils/kalender.js'

const props = defineProps({
  events: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  loadFailed: { type: Boolean, default: false },
})
const emit = defineEmits(['erneut-laden', 'auswaehlen'])
// Zeitpunkt eines Ereignisses: Beginn – bei Deadlines die Fälligkeit
const zeitpunkt = (event) => event.beginn || event.faelligAm || ''

// Nur anstehende Ereignisse (ab heute), nach Datum sortiert
const sortierteEreignisse = computed(() => {
  const heute = datumAlsText(new Date())
  return props.events
    .filter((event) => zeitpunkt(event).slice(0, 10) >= heute)
    .sort((a, b) => zeitpunkt(a).localeCompare(zeitpunkt(b)))
})
</script>

<template>
  <section>
    <h2>Anstehende Ereignisse</h2>
    <p v-if="loading" role="status">Ereignisse werden geladen …</p>
    <div v-else-if="loadFailed" role="alert">
      <p>Die Ereignisse konnten nicht geladen werden.</p>
      <button @click="emit('erneut-laden')">Erneut versuchen</button>
    </div>
    <p v-else-if="sortierteEreignisse.length === 0">Keine anstehenden Ereignisse.</p>
    <ul v-else>
      <li v-for="event in sortierteEreignisse" :key="event.id">
        <button class="eintrag" @click="emit('auswaehlen', event)">
          <strong>{{ event.name }}</strong>
          <span v-if="event.modul">{{ event.modul }}</span>
          <span>{{ event.typ === 'deadline' ? 'Abgabe bis ' : '' }}{{ zeitAlsText(zeitpunkt(event)) }}</span>
          <span v-if="event.raum">Raum {{ event.raum }}</span>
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
