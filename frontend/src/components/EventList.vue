<script setup>
import { computed } from 'vue'
import { zeitAlsText, gleicherTag ,ereignisTyp} from '../utils/kalender.js'

const props = defineProps({
  events: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  loadFailed: { type: Boolean, default: false },
})
const emit = defineEmits(['erneut-laden', 'auswaehlen'])
const sortierteEreignisse = computed(() => [...props.events].sort((a, b) =>
  (a.start || a.deadline || '').localeCompare(b.start || b.deadline || ''),
))
// zeigt die Veranstaltungen an, die heute stattfinden
const heutigeEreignisse = computed(() => {
  const heute = new Date()

  return sortierteEreignisse.value.filter((ereignis) => {
    if (!ereignis.start) return false

    return gleicherTag(new Date(ereignis.start), heute)
  })
})

// zeigt alle noch nicht erledigten Aufgaben an
const offeneAufgaben = computed(() => {
  return sortierteEreignisse.value.filter((ereignis) => {
    return ereignis.deadline && ereignis.status !== 'done'
  })
})
</script>

<template>
  <section>
    <h2>Heute</h2>
    <p v-if="loading" role="status">Ereignisse werden geladen …</p>
    <div v-else-if="loadFailed" role="alert">
      <p>Die Veranstaltungsliste konnte nicht geladen werden.</p>
      <button @click="emit('erneut-laden')">Erneut versuchen</button>
    </div>
    <p v-else-if="heutigeEreignisse.length === 0">
  Heute hast du keine Veranstaltungen.</p>
    <ul v-else>
      <li v-for="event in heutigeEreignisse" :key="event.id">
        <button
  class="eintrag"
  :class="'typ-' + ereignisTyp(event)"
  @click="emit('auswaehlen', event)"
>
          <strong>{{ event.title }}</strong>
          <span>{{ event.module }}</span>
          <span>{{ event.deadline ? 'Abgabe bis ' : '' }}{{ zeitAlsText(event.start || event.deadline) }}</span>
          <span v-if="event.room">Raum {{ event.room }}</span>
        </button>
      </li>
    </ul>
        <!-- offene Aufgaben anzeigen -->
    <div v-if="!loading && !loadFailed">
      <h2>Offene Aufgaben ({{ offeneAufgaben.length }})</h2>

      <p v-if="offeneAufgaben.length === 0">
        Alle Aufgaben erledigt!
      </p>

      <ul v-else>
        <li v-for="event in offeneAufgaben" :key="event.id">
          <button
  class="eintrag"
  :class="'typ-' + ereignisTyp(event)"
  @click="emit('auswaehlen', event)"
>
            <strong>{{ event.title }}</strong>
            <span>{{ event.module }}</span>
            <span>Abgabe bis {{ zeitAlsText(event.deadline) }}</span>
          </button>
        </li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
/* Überschriften der Sidebar */
h2 {
  font-size: 19px;
  font-weight: 600;
  color: #3d3035;
  margin-top: 24px;
  margin-bottom: 14px;
}
section > h2 {
  margin-top: 4px;
}

ul { display: grid; gap: 12px; padding: 0; margin:0;list-style: none; }
/*box shadow für weichen schatten angelegt*/
.eintrag {
  display: grid;
  gap: 6px;
  width: 100%;
  padding: 16px;
  box-sizing: border-box;

  background: #ffffff;
  border: none;
  border-left: 4px solid var(--streifen);
  border-radius: 14px;
  box-shadow: 0 2px 8px rgb(80 40 60 / 6%);

  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;

  transition: transform 0.2s, box-shadow 0.2s;
}
/*karte leicht anheben beim hover*/
.eintrag:hover { transform: translateY(-3px);
  box-shadow: 0 4px 12px rgb(80 40 60 / 12%); 

}
span { font-size: 0.9rem; }
</style>
